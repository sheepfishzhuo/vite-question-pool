<template>
  <div class="exam-take">
    <div class="exam-header">
      <div class="exam-info">
        <h2>{{ paper.title }}</h2>
        <div class="meta">
          <span>共 {{ questions.length }} 题</span>
          <span>总分 {{ paper.totalScore }} 分</span>
        </div>
      </div>
      <div class="timer">
        <el-icon><Timer /></el-icon>
        <span>{{ formatTime(remainingTime) }}</span>
      </div>
    </div>

    <div class="exam-body">
      <div class="question-nav">
        <div class="nav-title">答题卡</div>
        <div class="nav-grid">
          <div 
            v-for="(q, index) in questions" 
            :key="q.id"
            :class="['nav-item', { active: currentIndex === index, answered: isAnswered(q.questionId) }]"
            @click="currentIndex = index"
          >
            {{ index + 1 }}
          </div>
        </div>
        <div class="nav-legend">
          <span><span class="dot answered"></span> 已答</span>
          <span><span class="dot"></span> 未答</span>
        </div>
        <el-button type="primary" class="submit-btn" @click="handleSubmit">
          提交试卷
        </el-button>
      </div>

      <div class="question-area" v-if="currentQuestion && currentQuestion.question">
        <div class="question-header">
          <span class="question-type">{{ getQuestionTypeName(currentQuestion.question.type) }}</span>
          <span class="question-score">（{{ currentQuestion.score }}分）</span>
        </div>
        <div class="question-title">
          <span class="question-index">{{ currentIndex + 1 }}.</span>
          {{ currentQuestion.question.title }}
        </div>
        <div class="question-content" v-if="currentQuestion.question.content">
          {{ currentQuestion.question.content }}
        </div>

        <div class="question-options" v-if="currentQuestion.question.type === 'single_choice'">
          <el-radio-group v-model="answers[currentQuestion.questionId]">
            <el-radio 
              v-for="option in parseOptions(currentQuestion.question.options)" 
              :key="option.key"
              :value="option.key"
              class="option-item"
            >
              <span class="option-key">{{ option.key }}.</span>
              {{ option.value }}
            </el-radio>
          </el-radio-group>
        </div>

        <div class="question-options" v-else-if="currentQuestion.question.type === 'multi_choice'">
          <el-checkbox-group v-model="multiAnswers[currentQuestion.questionId]">
            <el-checkbox 
              v-for="option in parseOptions(currentQuestion.question.options)" 
              :key="option.key"
              :value="option.key"
              class="option-item"
            >
              <span class="option-key">{{ option.key }}.</span>
              {{ option.value }}
            </el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="question-options" v-else-if="currentQuestion.question.type === 'true_false'">
          <el-radio-group v-model="answers[currentQuestion.questionId]">
            <el-radio value="正确" class="option-item">正确</el-radio>
            <el-radio value="错误" class="option-item">错误</el-radio>
          </el-radio-group>
        </div>

        <div class="question-options" v-else>
          <el-input 
            v-model="answers[currentQuestion.questionId]" 
            type="textarea"
            :rows="4"
            placeholder="请输入答案"
          />
        </div>

        <div class="question-actions">
          <el-button 
            :disabled="currentIndex === 0" 
            @click="currentIndex--"
          >
            上一题
          </el-button>
          <el-button 
            :disabled="currentIndex === questions.length - 1" 
            @click="currentIndex++"
          >
            下一题
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'
import { getPaperDetail, getPaperQuestions, submitExam } from '../api/exam'

const route = useRoute()
const router = useRouter()

const paper = ref({})
const questions = ref([])
const currentIndex = ref(0)
const answers = reactive({})
const multiAnswers = reactive({})
const remainingTime = ref(0)
const userPaperId = ref(null)

let timer = null

const currentQuestion = computed(() => questions.value[currentIndex.value])

const isAnswered = (questionId) => {
  if (answers[questionId]) return true
  if (multiAnswers[questionId] && multiAnswers[questionId].length > 0) return true
  return false
}

const fetchPaperData = async () => {
  const paperId = route.params.id
  userPaperId.value = route.query.userPaperId
  
  try {
    const paperRes = await getPaperDetail(paperId)
    paper.value = paperRes.data
    remainingTime.value = paper.value.duration * 60
    
    const questionsRes = await getPaperQuestions(paperId)
    questions.value = questionsRes.data || []
    
    questions.value.forEach(q => {
      if (q.question && q.question.type === 'multi_choice') {
        multiAnswers[q.questionId] = []
      }
    })
    
    startTimer()
  } catch (error) {
    console.error('获取试卷数据失败:', error)
    ElMessage.error('获取试卷数据失败')
  }
}

const startTimer = () => {
  timer = setInterval(() => {
    if (remainingTime.value > 0) {
      remainingTime.value--
    } else {
      handleSubmit(true)
    }
  }, 1000)
}

const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  
  if (hours > 0) {
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
  }
  return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const parseOptions = (optionsStr) => {
  try {
    return JSON.parse(optionsStr)
  } catch {
    return []
  }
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

const handleSubmit = async (force = false) => {
  const answeredCount = Object.keys(answers).length + 
    Object.values(multiAnswers).filter(arr => arr.length > 0).length
  
  if (!force && answeredCount < questions.value.length) {
    try {
      await ElMessageBox.confirm(
        `还有 ${questions.value.length - answeredCount} 题未作答，确定要提交吗？`,
        '提示',
        { type: 'warning' }
      )
    } catch {
      return
    }
  }
  
  clearInterval(timer)
  
  const finalAnswers = { ...answers }
  Object.entries(multiAnswers).forEach(([id, arr]) => {
    if (arr.length > 0) {
      finalAnswers[id] = arr.sort().join('')
    }
  })
  
  try {
    const res = await submitExam({
      paperId: route.params.id,
      answers: finalAnswers
    })
    
    ElMessage.success('提交成功')
    router.push(`/exam/result/${res.data.id}`)
  } catch (error) {
    console.error('提交失败:', error)
  }
}

onMounted(() => {
  fetchPaperData()
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped>
.exam-take {
  min-height: 100vh;
  background: #f5f7fa;
}

.exam-header {
  background: #fff;
  padding: 15px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.exam-info h2 {
  margin: 0 0 5px 0;
  font-size: 20px;
}

.exam-info .meta {
  color: #909399;
  font-size: 14px;
}

.exam-info .meta span {
  margin-right: 20px;
}

.timer {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: bold;
  color: #FF6B35;
}

.exam-body {
  display: flex;
  padding: 20px;
  gap: 20px;
}

.question-nav {
  width: 280px;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 80px;
}

.nav-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
}

.nav-item {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.nav-item:hover {
  border-color: #FF6B35;
}

.nav-item.active {
  background: #FF6B35;
  color: #fff;
  border-color: #FF6B35;
}

.nav-item.answered {
  background: #67C23A;
  color: #fff;
  border-color: #67C23A;
}

.nav-legend {
  margin-top: 15px;
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #909399;
}

.dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 2px;
  border: 1px solid #dcdfe6;
  margin-right: 5px;
  vertical-align: middle;
}

.dot.answered {
  background: #67C23A;
  border-color: #67C23A;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
}

.question-area {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 30px;
}

.question-header {
  margin-bottom: 20px;
}

.question-type {
  background: #FF6B35;
  color: #fff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
}

.question-score {
  color: #909399;
  margin-left: 10px;
}

.question-title {
  font-size: 18px;
  line-height: 1.6;
  margin-bottom: 15px;
}

.question-index {
  font-weight: bold;
  margin-right: 5px;
}

.question-content {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 20px;
  line-height: 1.8;
}

.question-options {
  margin-top: 20px;
}

.option-item {
  display: flex;
  margin-bottom: 15px;
  padding: 15px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  transition: all 0.2s;
}

.option-item:hover {
  border-color: #FF6B35;
  background: #fff5f0;
}

.option-key {
  font-weight: bold;
  margin-right: 10px;
}

.question-actions {
  margin-top: 30px;
  display: flex;
  justify-content: center;
  gap: 20px;
}
</style>
