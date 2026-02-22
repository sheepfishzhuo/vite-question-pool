<template>
  <div class="practice">
    <el-card v-if="!isPracticing">
      <template #header>
        <span>开始练习</span>
      </template>
      
      <el-form :model="practiceForm" label-width="100px" class="practice-form">
        <el-form-item label="选择分类">
          <el-select v-model="practiceForm.categoryId" placeholder="选择分类" clearable style="width: 200px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型">
          <el-select v-model="practiceForm.type" placeholder="选择类型" clearable style="width: 150px">
            <el-option label="单选题" value="single_choice" />
            <el-option label="多选题" value="multi_choice" />
            <el-option label="判断题" value="true_false" />
            <el-option label="简答题" value="essay" />
            <el-option label="填空题" value="fill_blank" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="practiceForm.difficulty" placeholder="选择难度" clearable style="width: 120px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目数量">
          <el-input-number v-model="practiceForm.count" :min="5" :max="100" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" @click="startPractice" :loading="loading">
            开始练习
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-else>
      <template #header>
        <div class="practice-header">
          <span>练习中 ({{ currentIndex + 1 }}/{{ questionList.length }})</span>
          <div class="timer">
            <el-icon><Clock /></el-icon>
            {{ formatTime(elapsedTime) }}
          </div>
        </div>
      </template>

      <div class="question-container" v-if="currentQuestion">
        <div class="question-title">
          <el-tag :type="getTypeTagType(currentQuestion.type)">{{ getTypeName(currentQuestion.type) }}</el-tag>
          <span class="title-text">{{ currentQuestion.title }}</span>
        </div>
        
        <div class="question-content" v-if="currentQuestion.content">
          {{ currentQuestion.content }}
        </div>

        <div class="options-container" v-if="needOptions">
          <div 
            v-for="opt in parseOptions(currentQuestion.options)" 
            :key="opt.key"
            class="option-item"
            :class="{ 
              'selected': isSelected(opt.key),
              'correct': showAnswer && isCorrectOption(opt.key),
              'wrong': showAnswer && isSelected(opt.key) && !isCorrectOption(opt.key)
            }"
            @click="selectOption(opt.key)"
          >
            <span class="option-key">{{ opt.key }}</span>
            <span class="option-value">{{ opt.value }}</span>
          </div>
        </div>

        <div class="answer-input" v-else>
          <el-input 
            v-model="userAnswer" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入您的答案"
            :disabled="showAnswer"
          />
        </div>

        <div class="analysis-container" v-if="showAnswer">
          <el-divider />
          <div class="correct-answer">
            <span class="label">正确答案：</span>
            <span class="value">{{ currentQuestion.answer }}</span>
          </div>
          <div class="analysis" v-if="currentQuestion.analysis">
            <span class="label">解析：</span>
            <span class="value">{{ currentQuestion.analysis }}</span>
          </div>
        </div>

        <div class="action-buttons">
          <el-button v-if="!showAnswer" type="primary" @click="submitAnswer">提交答案</el-button>
          <el-button v-else type="primary" @click="nextQuestion">
            {{ currentIndex < questionList.length - 1 ? '下一题' : '完成练习' }}
          </el-button>
          <el-button @click="exitPractice">退出练习</el-button>
        </div>
      </div>

      <div class="progress-bar">
        <el-progress 
          :percentage="((currentIndex + 1) / questionList.length) * 100" 
          :format="() => `${currentIndex + 1}/${questionList.length}`"
        />
      </div>
    </el-card>

    <el-dialog v-model="resultDialogVisible" title="练习结果" width="400px" :close-on-click-modal="false">
      <div class="result-container">
        <div class="result-item">
          <span class="label">总题数</span>
          <span class="value">{{ questionList.length }}</span>
        </div>
        <div class="result-item">
          <span class="label">正确</span>
          <span class="value correct">{{ correctCount }}</span>
        </div>
        <div class="result-item">
          <span class="label">错误</span>
          <span class="value wrong">{{ questionList.length - correctCount }}</span>
        </div>
        <div class="result-item">
          <span class="label">正确率</span>
          <span class="value">{{ Math.round((correctCount / questionList.length) * 100) }}%</span>
        </div>
        <div class="result-item">
          <span class="label">用时</span>
          <span class="value">{{ formatTime(elapsedTime) }}</span>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="restartPractice">再练一次</el-button>
        <el-button @click="exitPractice">返回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock } from '@element-plus/icons-vue'
import { getQuestionPage } from '../api/question'
import { getCategoryList } from '../api/category'

const loading = ref(false)
const categoryList = ref([])
const isPracticing = ref(false)
const questionList = ref([])
const currentIndex = ref(0)
const userAnswers = ref({})
const userAnswer = ref('')
const selectedOptions = ref([])
const showAnswer = ref(false)
const elapsedTime = ref(0)
const resultDialogVisible = ref(false)
const correctCount = ref(0)
let timer = null

const practiceForm = reactive({
  categoryId: null,
  type: '',
  difficulty: null,
  count: 20
})

const currentQuestion = computed(() => questionList.value[currentIndex.value])

const needOptions = computed(() => {
  return currentQuestion.value && ['single_choice', 'multi_choice'].includes(currentQuestion.value.type)
})

const getTypeName = (type) => {
  const typeMap = {
    'single_choice': '单选题',
    'multi_choice': '多选题',
    'true_false': '判断题',
    'essay': '简答题',
    'fill_blank': '填空题'
  }
  return typeMap[type] || type
}

const getTypeTagType = (type) => {
  const tagMap = {
    'single_choice': 'primary',
    'multi_choice': 'success',
    'true_false': 'warning',
    'essay': 'danger',
    'fill_blank': 'info'
  }
  return tagMap[type] || ''
}

const parseOptions = (options) => {
  try {
    return JSON.parse(options) || []
  } catch {
    return []
  }
}

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const isSelected = (key) => {
  return selectedOptions.value.includes(key)
}

const isCorrectOption = (key) => {
  if (!currentQuestion.value) return false
  const correctAnswer = currentQuestion.value.answer.split('').filter(c => /[A-Z]/.test(c))
  return correctAnswer.includes(key)
}

const selectOption = (key) => {
  if (showAnswer.value) return
  
  if (currentQuestion.value.type === 'single_choice') {
    selectedOptions.value = [key]
  } else {
    const index = selectedOptions.value.indexOf(key)
    if (index > -1) {
      selectedOptions.value.splice(index, 1)
    } else {
      selectedOptions.value.push(key)
    }
  }
}

const fetchCategoryList = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data || []
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

const startPractice = async () => {
  loading.value = true
  try {
    const res = await getQuestionPage({
      current: 1,
      size: practiceForm.count,
      categoryId: practiceForm.categoryId,
      type: practiceForm.type,
      difficulty: practiceForm.difficulty
    })
    
    if (!res.data.records || res.data.records.length === 0) {
      ElMessage.warning('没有找到符合条件的题目')
      return
    }
    
    questionList.value = res.data.records
    currentIndex.value = 0
    userAnswers.value = {}
    selectedOptions.value = []
    userAnswer.value = ''
    showAnswer.value = false
    elapsedTime.value = 0
    correctCount.value = 0
    isPracticing.value = true
    
    timer = setInterval(() => {
      elapsedTime.value++
    }, 1000)
  } catch (error) {
    console.error('获取题目失败:', error)
  } finally {
    loading.value = false
  }
}

const submitAnswer = () => {
  if (needOptions.value && selectedOptions.value.length === 0) {
    ElMessage.warning('请选择答案')
    return
  }
  
  if (!needOptions.value && !userAnswer.value.trim()) {
    ElMessage.warning('请输入答案')
    return
  }
  
  const answer = needOptions.value ? selectedOptions.value.sort().join('') : userAnswer.value
  userAnswers.value[currentIndex.value] = answer
  
  if (needOptions.value) {
    const correctAnswer = currentQuestion.value.answer.split('').filter(c => /[A-Z]/.test(c)).sort().join('')
    if (answer === correctAnswer) {
      correctCount.value++
    }
  }
  
  showAnswer.value = true
}

const nextQuestion = () => {
  if (currentIndex.value < questionList.value.length - 1) {
    currentIndex.value++
    selectedOptions.value = []
    userAnswer.value = ''
    showAnswer.value = false
  } else {
    clearInterval(timer)
    resultDialogVisible.value = true
  }
}

const restartPractice = () => {
  resultDialogVisible.value = false
  startPractice()
}

const exitPractice = () => {
  clearInterval(timer)
  isPracticing.value = false
  resultDialogVisible.value = false
}

onMounted(() => {
  fetchCategoryList()
})

onUnmounted(() => {
  clearInterval(timer)
})
</script>

<style scoped>
.practice {
  padding: 0;
}

.practice-form {
  max-width: 500px;
}

.practice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timer {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.question-container {
  padding: 20px 0;
}

.question-title {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 20px;
}

.title-text {
  font-size: 18px;
  font-weight: 500;
  line-height: 1.5;
}

.question-content {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
  line-height: 1.8;
}

.options-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.option-item.selected {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.option-item.correct {
  border-color: #67C23A;
  background-color: #f0f9eb;
}

.option-item.wrong {
  border-color: #F56C6C;
  background-color: #fef0f0;
}

.option-key {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background-color: #409EFF;
  color: #fff;
  margin-right: 12px;
  font-weight: bold;
}

.option-value {
  flex: 1;
}

.answer-input {
  margin: 20px 0;
}

.analysis-container {
  margin-top: 20px;
}

.correct-answer,
.analysis {
  margin-bottom: 15px;
  line-height: 1.8;
}

.correct-answer .label,
.analysis .label {
  font-weight: bold;
  color: #303133;
}

.correct-answer .value {
  color: #67C23A;
  font-weight: bold;
}

.action-buttons {
  margin-top: 30px;
  display: flex;
  gap: 10px;
}

.progress-bar {
  margin-top: 20px;
}

.result-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.result-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.result-item .label {
  color: #606266;
}

.result-item .value {
  font-weight: bold;
  font-size: 18px;
}

.result-item .value.correct {
  color: #67C23A;
}

.result-item .value.wrong {
  color: #F56C6C;
}
</style>
