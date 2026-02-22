<template>
  <div class="practice-page">
    <el-card v-if="!isPracticing" class="start-card">
      <template #header>
        <span>开始练习</span>
      </template>
      
      <el-form :model="practiceForm" label-width="100px" class="practice-form">
        <el-form-item label="选择分类">
          <el-select v-model="practiceForm.categoryId" placeholder="全部分类" clearable style="width: 200px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型">
          <el-select v-model="practiceForm.type" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="单选题" value="single_choice" />
            <el-option label="多选题" value="multi_choice" />
            <el-option label="判断题" value="true_false" />
            <el-option label="简答题" value="essay" />
            <el-option label="填空题" value="fill_blank" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="practiceForm.difficulty" placeholder="全部难度" clearable style="width: 120px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目数量">
          <el-slider v-model="practiceForm.count" :min="5" :max="50" :step="5" show-stops show-input />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" @click="startPractice" :loading="loading">
            开始练习
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card v-else class="practice-card">
      <template #header>
        <div class="practice-header">
          <div class="progress-info">
            <span>第 {{ currentIndex + 1 }} 题 / 共 {{ questionList.length }} 题</span>
            <el-progress 
              :percentage="((currentIndex + 1) / questionList.length) * 100" 
              :show-text="false"
              style="width: 200px; margin-left: 15px;"
            />
          </div>
          <div class="timer">
            <el-icon><Clock /></el-icon>
            {{ formatTime(elapsedTime) }}
          </div>
        </div>
      </template>

      <div class="question-area" v-if="currentQuestion">
        <div class="question-type">
          <el-tag :type="getTypeTagType(currentQuestion.type)">{{ getTypeName(currentQuestion.type) }}</el-tag>
          <el-rate v-model="currentQuestion.difficulty" disabled style="margin-left: 10px;" />
        </div>
        
        <h3 class="question-title">{{ currentQuestion.title }}</h3>
        <div class="question-content" v-if="currentQuestion.content">{{ currentQuestion.content }}</div>

        <div class="options-area" v-if="needOptions">
          <div 
            v-for="opt in parseOptions(currentQuestion.options)" 
            :key="opt.key"
            class="option-item"
            :class="{ 
              'selected': selectedOptions.includes(opt.key),
              'correct': showAnswer && isCorrectOption(opt.key),
              'wrong': showAnswer && selectedOptions.includes(opt.key) && !isCorrectOption(opt.key)
            }"
            @click="selectOption(opt.key)"
          >
            <span class="option-key">{{ opt.key }}</span>
            <span class="option-value">{{ opt.value }}</span>
          </div>
        </div>

        <div class="answer-area" v-else>
          <el-input 
            v-model="userAnswer" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入您的答案"
            :disabled="showAnswer"
          />
        </div>

        <div class="result-area" v-if="showAnswer">
          <el-divider />
          <div class="result-item">
            <span class="label">正确答案：</span>
            <span class="value correct">{{ currentQuestion.answer }}</span>
          </div>
          <div class="result-item" v-if="currentQuestion.analysis">
            <span class="label">解析：</span>
            <span class="value">{{ currentQuestion.analysis }}</span>
          </div>
        </div>

        <div class="action-area">
          <el-button v-if="!showAnswer" type="primary" size="large" @click="submitAnswer">
            提交答案
          </el-button>
          <template v-else>
            <el-button 
              type="primary" 
              size="large" 
              @click="nextQuestion"
              v-if="currentIndex < questionList.length - 1"
            >
              下一题
            </el-button>
            <el-button type="success" size="large" @click="finishPractice" v-else>
              完成练习
            </el-button>
          </template>
          <el-button size="large" @click="exitPractice">退出练习</el-button>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="resultDialogVisible" title="练习结果" width="450px" :close-on-click-modal="false">
      <div class="result-summary">
        <div class="result-icon" :class="scoreClass">
          <el-icon :size="60"><CircleCheck /></el-icon>
        </div>
        <div class="result-score">{{ Math.round((correctCount / questionList.length) * 100) }}分</div>
        <div class="result-stats">
          <div class="stat-item">
            <span class="stat-value">{{ questionList.length }}</span>
            <span class="stat-label">总题数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value correct">{{ correctCount }}</span>
            <span class="stat-label">正确</span>
          </div>
          <div class="stat-item">
            <span class="stat-value wrong">{{ questionList.length - correctCount }}</span>
            <span class="stat-label">错误</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ formatTime(elapsedTime) }}</span>
            <span class="stat-label">用时</span>
          </div>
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
import { Clock, CircleCheck } from '@element-plus/icons-vue'
import { getQuestionPage } from '../api/question'
import { getCategoryList } from '../api/category'
import { addToErrorBook } from '../api/errorBook'
import { updateProgressByCategory } from '../api/studyPlan'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const loading = ref(false)
const categoryList = ref([])
const isPracticing = ref(false)
const questionList = ref([])
const currentIndex = ref(0)
const selectedOptions = ref([])
const userAnswer = ref('')
const showAnswer = ref(false)
const elapsedTime = ref(0)
const resultDialogVisible = ref(false)
const correctCount = ref(0)
const categoryQuestionCount = ref({})
let timer = null

const practiceForm = reactive({
  categoryId: null,
  type: '',
  difficulty: null,
  count: 20
})

const currentQuestion = computed(() => questionList.value[currentIndex.value])

const needOptions = computed(() => {
  return currentQuestion.value && ['single_choice', 'multi_choice', 'true_false'].includes(currentQuestion.value.type)
})

const scoreClass = computed(() => {
  const score = (correctCount.value / questionList.value.length) * 100
  if (score >= 80) return 'excellent'
  if (score >= 60) return 'good'
  return 'poor'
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
  if (currentQuestion.value?.type === 'true_false') {
    return [
      { key: 'A', value: '正确' },
      { key: 'B', value: '错误' }
    ]
  }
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

const isCorrectOption = (key) => {
  if (!currentQuestion.value) return false
  if (currentQuestion.value.type === 'true_false') {
    const correctAnswer = currentQuestion.value.answer
    return (key === 'A' && correctAnswer === '正确') || (key === 'B' && correctAnswer === '错误')
  }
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
    selectedOptions.value = []
    userAnswer.value = ''
    showAnswer.value = false
    elapsedTime.value = 0
    correctCount.value = 0
    categoryQuestionCount.value = {}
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

const submitAnswer = async () => {
  if (needOptions.value && selectedOptions.value.length === 0) {
    ElMessage.warning('请选择答案')
    return
  }
  
  let answer = ''
  let correctAnswer = ''
  
  if (currentQuestion.value.type === 'true_false') {
    answer = selectedOptions.value.includes('A') ? '正确' : (selectedOptions.value.includes('B') ? '错误' : '')
    correctAnswer = currentQuestion.value.answer
  } else if (needOptions.value) {
    answer = selectedOptions.value.sort().join('')
    correctAnswer = currentQuestion.value.answer.split('').filter(c => /[A-Z]/.test(c)).sort().join('')
  } else {
    answer = userAnswer.value.trim()
    correctAnswer = currentQuestion.value.answer.trim()
  }
  
  const isCorrect = answer.toLowerCase() === correctAnswer.toLowerCase()
  
  if (isCorrect) {
    correctCount.value++
  } else if (userStore.user) {
    await addToErrorBook(userStore.user.id, currentQuestion.value.id)
  }
  
  if (currentQuestion.value.categoryId) {
    categoryQuestionCount.value[currentQuestion.value.categoryId] = 
      (categoryQuestionCount.value[currentQuestion.value.categoryId] || 0) + 1
  }
  
  showAnswer.value = true
}

const nextQuestion = () => {
  currentIndex.value++
  selectedOptions.value = []
  userAnswer.value = ''
  showAnswer.value = false
}

const finishPractice = async () => {
  clearInterval(timer)
  
  if (userStore.user && Object.keys(categoryQuestionCount.value).length > 0) {
    try {
      for (const [categoryId, count] of Object.entries(categoryQuestionCount.value)) {
        await updateProgressByCategory(categoryId, count)
      }
    } catch (error) {
      console.error('更新学习计划进度失败:', error)
    }
  }
  
  resultDialogVisible.value = true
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
.practice-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.start-card {
  width: 100%;
  max-width: 600px;
  margin-top: 50px;
}

.practice-form {
  padding: 20px 0;
}

.practice-card {
  width: 100%;
  max-width: 900px;
}

.practice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.progress-info {
  display: flex;
  align-items: center;
}

.question-counter {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #FF6B35;
}

.question-area {
  padding: 20px 0;
}

.question-type {
  margin-bottom: 15px;
}

.question-title {
  font-size: 18px;
  margin-bottom: 15px;
  line-height: 1.6;
}

.question-content {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
  line-height: 1.8;
}

.options-area {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #FF6B35;
  background-color: #fff5f0;
}

.option-item.selected {
  border-color: #FF6B35;
  background-color: #fff0e8;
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
  background-color: #FF6B35;
  color: #fff;
  margin-right: 15px;
  font-weight: bold;
}

.option-value {
  flex: 1;
  font-size: 15px;
}

.answer-area {
  margin: 20px 0;
}

.result-area {
  margin-top: 20px;
}

.result-item {
  margin-bottom: 15px;
  line-height: 1.8;
}

.result-item .label {
  font-weight: bold;
  color: #303133;
}

.result-item .value.correct {
  color: #67C23A;
  font-weight: bold;
}

.action-area {
  margin-top: 30px;
  display: flex;
  gap: 15px;
  justify-content: center;
}

.result-summary {
  text-align: center;
  padding: 20px 0;
}

.result-icon {
  margin-bottom: 20px;
}

.result-icon.excellent {
  color: #67C23A;
}

.result-icon.good {
  color: #E6A23C;
}

.result-icon.poor {
  color: #F56C6C;
}

.result-score {
  font-size: 48px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 30px;
}

.result-stats {
  display: flex;
  justify-content: center;
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-value.correct {
  color: #67C23A;
}

.stat-value.wrong {
  color: #F56C6C;
}

.stat-label {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
