<template>
  <div class="exam-result">
    <div class="result-header">
      <el-icon class="success-icon" v-if="isPassed"><CircleCheck /></el-icon>
      <el-icon class="fail-icon" v-else><CircleClose /></el-icon>
      <h2>{{ isPassed ? '恭喜通过！' : '继续努力！' }}</h2>
      <div class="score">{{ result.score }}<span class="unit">分</span></div>
    </div>

    <el-card class="result-card">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="试卷名称">{{ result.paper?.title }}</el-descriptions-item>
        <el-descriptions-item label="考试类型">{{ getExamTypeName(result.paper?.examType) }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ result.totalScore }}分</el-descriptions-item>
        <el-descriptions-item label="得分">{{ result.score }}分</el-descriptions-item>
        <el-descriptions-item label="答题时长">{{ result.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ result.submitTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="detail-card" v-if="result.questions && result.questions.length > 0">
      <template #header>
        <div class="card-header">
          <span>答题详情</span>
          <el-tag :type="isPassed ? 'success' : 'danger'">
            正确率: {{ correctCount }}/{{ result.questions.length }}
          </el-tag>
        </div>
      </template>
      
      <div class="question-list">
        <div 
          v-for="(pq, index) in result.questions" 
          :key="pq.id" 
          class="question-item"
          :class="{ correct: isCorrect(pq), wrong: !isCorrect(pq) }"
        >
          <div class="question-header">
            <span class="question-index">{{ index + 1 }}.</span>
            <el-tag size="small" :type="getQuestionTypeTag(pq.question?.type)">
              {{ getQuestionTypeName(pq.question?.type) }}
            </el-tag>
            <span class="question-score">（{{ pq.score }}分）</span>
            <el-tag 
              size="small" 
              :type="isCorrect(pq) ? 'success' : 'danger'"
              class="result-tag"
            >
              {{ isCorrect(pq) ? '正确' : '错误' }}
            </el-tag>
          </div>
          
          <div class="question-title">{{ pq.question?.title }}</div>
          
          <div class="answer-section">
            <div class="answer-row">
              <span class="label">你的答案：</span>
              <span :class="['answer', isCorrect(pq) ? 'correct' : 'wrong']">
                {{ getUserAnswer(pq.questionId) || '未作答' }}
              </span>
            </div>
            <div class="answer-row" v-if="!isCorrect(pq)">
              <span class="label">正确答案：</span>
              <span class="answer correct">{{ pq.question?.answer }}</span>
            </div>
            <div class="answer-row" v-if="pq.question?.analysis">
              <span class="label">答案解析：</span>
              <span class="analysis">{{ pq.question.analysis }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <div class="actions">
      <el-button type="primary" @click="router.push('/exam')">继续考试</el-button>
      <el-button @click="router.push('/history')">查看记录</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { getExamResult } from '../api/exam'

const route = useRoute()
const router = useRouter()

const result = ref({
  paper: {},
  score: 0,
  totalScore: 100,
  questions: [],
  userAnswers: '{}'
})

const userAnswersMap = ref({})

const isPassed = computed(() => {
  return result.value.score >= result.value.totalScore * 0.6
})

const correctCount = computed(() => {
  if (!result.value.questions) return 0
  return result.value.questions.filter(pq => isCorrect(pq)).length
})

const isCorrect = (pq) => {
  const userAnswer = getUserAnswer(pq.questionId)
  if (!userAnswer || !pq.question?.answer) return false
  
  const correctAnswer = pq.question.answer.trim()
  const ua = userAnswer.trim()
  
  if (pq.question.type === 'true_false') {
    return ua === correctAnswer
  }
  
  return ua.toLowerCase() === correctAnswer.toLowerCase()
}

const getUserAnswer = (questionId) => {
  return userAnswersMap.value[questionId] || userAnswersMap.value[String(questionId)] || ''
}

const fetchResult = async () => {
  try {
    const res = await getExamResult(route.params.id)
    result.value = res.data
    
    if (res.data.userAnswers) {
      try {
        userAnswersMap.value = JSON.parse(res.data.userAnswers)
      } catch (e) {
        userAnswersMap.value = {}
      }
    }
  } catch (error) {
    console.error('获取考试结果失败:', error)
  }
}

const getExamTypeName = (type) => {
  const map = { national: '国考', provincial: '省考', public: '事业单位' }
  return map[type] || '其他'
}

const getQuestionTypeName = (type) => {
  const map = { 
    single_choice: '单选题', 
    multi_choice: '多选题', 
    true_false: '判断题',
    fill_blank: '填空题',
    essay: '简答题'
  }
  return map[type] || '未知'
}

const getQuestionTypeTag = (type) => {
  const map = { 
    single_choice: '', 
    multi_choice: 'success', 
    true_false: 'warning',
    fill_blank: 'info',
    essay: 'danger'
  }
  return map[type] || 'info'
}

onMounted(() => {
  fetchResult()
})
</script>

<style scoped>
.exam-result {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 20px;
}

.result-header {
  text-align: center;
  margin-bottom: 30px;
}

.success-icon {
  font-size: 80px;
  color: #67C23A;
}

.fail-icon {
  font-size: 80px;
  color: #F56C6C;
}

.result-header h2 {
  margin: 20px 0;
  color: #303133;
}

.score {
  font-size: 48px;
  font-weight: bold;
  color: #FF6B35;
}

.score .unit {
  font-size: 20px;
  margin-left: 5px;
}

.result-card {
  margin-bottom: 20px;
}

.detail-card {
  margin-bottom: 30px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-item {
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  background: #fafafa;
}

.question-item.correct {
  border-left: 4px solid #67C23A;
}

.question-item.wrong {
  border-left: 4px solid #F56C6C;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.question-index {
  font-weight: bold;
  font-size: 16px;
}

.question-score {
  color: #909399;
  font-size: 14px;
}

.result-tag {
  margin-left: auto;
}

.question-title {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 15px;
  color: #303133;
}

.answer-section {
  background: #fff;
  padding: 15px;
  border-radius: 6px;
}

.answer-row {
  margin-bottom: 10px;
  display: flex;
  align-items: flex-start;
}

.answer-row:last-child {
  margin-bottom: 0;
}

.label {
  color: #909399;
  min-width: 80px;
  flex-shrink: 0;
}

.answer {
  font-weight: 500;
}

.answer.correct {
  color: #67C23A;
}

.answer.wrong {
  color: #F56C6C;
}

.analysis {
  color: #606266;
  line-height: 1.6;
}

.actions {
  text-align: center;
}
</style>
