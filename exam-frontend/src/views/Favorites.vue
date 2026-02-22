<template>
  <div class="favorites-page">
    <div class="container">
      <el-card>
        <template #header>
          <span>我的收藏</span>
        </template>

        <div v-if="favoriteList.length === 0" class="empty-state">
          <el-empty description="暂无收藏题目" />
        </div>

        <div v-else class="favorite-list">
          <el-card v-for="item in favoriteList" :key="item.id" class="favorite-item" shadow="hover">
            <div class="item-header">
              <el-tag :type="getTypeTagType(item.question?.type)">{{ getTypeName(item.question?.type) }}</el-tag>
              <span class="item-time">收藏于 {{ item.createTime }}</span>
            </div>
            <div class="item-title">{{ item.question?.title }}</div>
            <div class="item-actions">
              <el-button type="primary" size="small" @click="viewQuestion(item.questionId)">查看</el-button>
              <el-button type="danger" size="small" @click="removeFavorite(item.questionId)">取消收藏</el-button>
            </div>
          </el-card>
        </div>

        <el-pagination
          v-if="total > 0"
          v-model:current-page="current"
          v-model:page-size="size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="fetchFavoriteList"
          class="pagination"
        />
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" title="题目详情" width="700px">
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
import { getFavoritePage, toggleFavorite } from '../api/favorite'
import { getQuestionById } from '../api/question'
import { addToErrorBook } from '../api/errorBook'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const favoriteList = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const currentQuestion = ref(null)
const selectedOptions = ref([])
const showAnswer = ref(false)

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

const fetchFavoriteList = async () => {
  try {
    const res = await getFavoritePage({
      userId: userStore.user.id,
      current: current.value,
      size: size.value
    })
    favoriteList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  }
}

const viewQuestion = async (questionId) => {
  try {
    const res = await getQuestionById(questionId)
    currentQuestion.value = res.data
    selectedOptions.value = []
    showAnswer.value = false
    dialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const removeFavorite = async (questionId) => {
  try {
    await ElMessageBox.confirm('确定取消收藏该题目吗？', '提示', { type: 'warning' })
    await toggleFavorite(userStore.user.id, questionId)
    ElMessage.success('已取消收藏')
    fetchFavoriteList()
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
  
  if (answer !== correctAnswer) {
    await addToErrorBook(userStore.user.id, currentQuestion.value.id)
  }
  
  showAnswer.value = true
}

onMounted(() => {
  fetchFavoriteList()
})
</script>

<style scoped>
.favorites-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.empty-state {
  padding: 60px 0;
}

.favorite-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.favorite-item {
  cursor: pointer;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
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
