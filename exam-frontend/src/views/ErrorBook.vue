<template>
  <div class="error-book-page">
    <div class="container">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>错题本</span>
            <el-button type="danger" size="small" @click="clearAll" v-if="errorList.length > 0">
              清空错题本
            </el-button>
          </div>
        </template>

        <div v-if="errorList.length === 0" class="empty-state">
          <el-empty description="暂无错题，继续加油！" />
        </div>

        <div v-else class="error-list">
          <el-card v-for="item in errorList" :key="item.id" class="error-item" shadow="hover">
            <div class="item-header">
              <el-tag :type="getTypeTagType(item.question?.type)">{{ getTypeName(item.question?.type) }}</el-tag>
              <span class="error-count">错误 {{ item.errorCount }} 次</span>
              <span class="item-time">最近错误: {{ item.lastErrorTime }}</span>
            </div>
            <div class="item-title">{{ item.question?.title }}</div>
            <div class="item-actions">
              <el-button type="primary" size="small" @click="viewQuestion(item.questionId)">重新练习</el-button>
              <el-button type="success" size="small" @click="removeFromBook(item.questionId)">已掌握</el-button>
            </div>
          </el-card>
        </div>

        <el-pagination
          v-if="total > 0"
          v-model:current-page="current"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchErrorList"
          class="pagination"
        />
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" title="重新练习" width="700px">
      <div class="question-detail" v-if="currentQuestion">
        <div class="detail-header">
          <el-tag :type="getTypeTagType(currentQuestion.type)">{{ getTypeName(currentQuestion.type) }}</el-tag>
          <el-rate v-model="currentQuestion.difficulty" disabled />
        </div>
        <h3 class="detail-title">{{ currentQuestion.title }}</h3>
        <div class="detail-content" v-if="currentQuestion.content">{{ currentQuestion.content }}</div>
        
        <div class="options-list" v-if="needOptions">
          <div 
            v-for="opt in parseOptions(currentQuestion.options)" 
            :key="opt.key"
            class="option-item"
            :class="{ 'selected': selectedOptions.includes(opt.key), 'correct': showAnswer && isCorrectOption(opt.key) }"
            @click="selectOption(opt.key)"
          >
            <span class="option-key">{{ opt.key }}</span>
            <span class="option-value">{{ opt.value }}</span>
          </div>
        </div>

        <div class="action-area" v-if="!showAnswer">
          <el-button type="primary" @click="submitAnswer">提交答案</el-button>
        </div>

        <div class="analysis-area" v-if="showAnswer">
          <el-divider />
          <div class="result-message" :class="{ 'success': isCorrect, 'error': !isCorrect }">
            {{ isCorrect ? '回答正确！' : '回答错误，请继续加油！' }}
          </div>
          <div class="correct-answer">
            <span class="label">正确答案：</span>
            <span class="value">{{ currentQuestion.answer }}</span>
          </div>
          <div class="analysis" v-if="currentQuestion.analysis">
            <span class="label">解析：</span>
            <span class="value">{{ currentQuestion.analysis }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getErrorBookPage, removeFromErrorBook, clearErrorBook } from '../api/errorBook'
import { getQuestionById } from '../api/question'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const errorList = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const currentQuestion = ref(null)
const selectedOptions = ref([])
const showAnswer = ref(false)
const isCorrect = ref(false)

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

const fetchErrorList = async () => {
  try {
    const res = await getErrorBookPage({
      userId: userStore.user.id,
      current: current.value,
      size: size.value
    })
    errorList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取错题列表失败:', error)
  }
}

const viewQuestion = async (questionId) => {
  try {
    const res = await getQuestionById(questionId)
    currentQuestion.value = res.data
    selectedOptions.value = []
    showAnswer.value = false
    isCorrect.value = false
    dialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const removeFromBook = async (questionId) => {
  try {
    await ElMessageBox.confirm('确定将该题目从错题本移除吗？', '提示', { type: 'warning' })
    await removeFromErrorBook(userStore.user.id, questionId)
    ElMessage.success('已从错题本移除')
    fetchErrorList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const clearAll = async () => {
  try {
    await ElMessageBox.confirm('确定清空所有错题吗？', '警告', { type: 'warning' })
    await clearErrorBook(userStore.user.id)
    ElMessage.success('已清空错题本')
    fetchErrorList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const submitAnswer = async () => {
  if (needOptions.value && selectedOptions.value.length === 0) {
    ElMessage.warning('请选择答案')
    return
  }
  
  const answer = selectedOptions.value.sort().join('')
  const correctAnswer = currentQuestion.value.answer.split('').filter(c => /[A-Z]/.test(c)).sort().join('')
  
  isCorrect.value = answer === correctAnswer
  
  if (isCorrect.value) {
    await removeFromErrorBook(userStore.user.id, currentQuestion.value.id)
  }
  
  showAnswer.value = true
}

onMounted(() => {
  fetchErrorList()
})
</script>

<style scoped>
.error-book-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.empty-state {
  padding: 60px 0;
}

.error-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.error-item {
  cursor: pointer;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.error-count {
  color: #F56C6C;
  font-size: 13px;
  font-weight: 500;
}

.item-time {
  color: #909399;
  font-size: 13px;
  margin-left: auto;
}

.item-title {
  font-size: 15px;
  color: #303133;
  margin-bottom: 15px;
}

.item-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  justify-content: center;
}

.question-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.detail-title {
  font-size: 18px;
  margin-bottom: 15px;
}

.detail-content {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 20px;
  line-height: 1.8;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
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
  border-color: #FF6B35;
  background-color: #fff5f0;
}

.option-item.selected {
  border-color: #FF6B35;
  background-color: #fff5f0;
}

.option-item.correct {
  border-color: #67C23A;
  background-color: #f0f9eb;
}

.option-key {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #FF6B35;
  color: #fff;
  margin-right: 10px;
  font-size: 12px;
}

.option-value {
  flex: 1;
}

.result-message {
  font-size: 18px;
  font-weight: bold;
  text-align: center;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.result-message.success {
  background-color: #f0f9eb;
  color: #67C23A;
}

.result-message.error {
  background-color: #fef0f0;
  color: #F56C6C;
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
</style>
