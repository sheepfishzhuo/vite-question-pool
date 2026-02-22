<template>
  <div class="questions-page">
    <div class="container">
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
                <el-icon :size="24"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.total }}</div>
                <div class="stat-label">题目总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
                <el-icon :size="24"><Select /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.typeStats?.single_choice || 0 }}</div>
                <div class="stat-label">单选题</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                <el-icon :size="24"><Finished /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.typeStats?.multi_choice || 0 }}</div>
                <div class="stat-label">多选题</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                <el-icon :size="24"><Edit /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ (stats.typeStats?.true_false || 0) + (stats.typeStats?.essay || 0) + (stats.typeStats?.fill_blank || 0) }}</div>
                <div class="stat-label">其他题型</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card class="filter-card">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="搜索题目" clearable style="width: 150px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="分类">
            <el-cascader
              v-model="searchForm.categoryIds"
              :options="categoryTree"
              :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: true, emitPath: false }"
              placeholder="选择分类"
              clearable
              style="width: 180px"
              @change="handleCategoryChange"
            />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.type" placeholder="选择类型" clearable style="width: 120px">
              <el-option label="单选题" value="single_choice" />
              <el-option label="多选题" value="multi_choice" />
              <el-option label="判断题" value="true_false" />
              <el-option label="简答题" value="essay" />
              <el-option label="填空题" value="fill_blank" />
            </el-select>
          </el-form-item>
          <el-form-item label="难度">
            <el-select v-model="searchForm.difficulty" placeholder="选择难度" clearable style="width: 100px">
              <el-option label="简单" :value="1" />
              <el-option label="中等" :value="2" />
              <el-option label="困难" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item label="考试类型">
            <el-select v-model="searchForm.examType" placeholder="选择考试类型" clearable style="width: 120px">
              <el-option label="国考" value="national" />
              <el-option label="省考" value="provincial" />
              <el-option label="事业单位" value="public" />
            </el-select>
          </el-form-item>
          <el-form-item label="年份">
            <el-select v-model="searchForm.year" placeholder="选择年份" clearable style="width: 100px">
              <el-option v-for="y in yearOptions" :key="y" :label="y + '年'" :value="y" />
            </el-select>
          </el-form-item>
          <el-form-item label="排序">
            <el-select v-model="searchForm.sortBy" placeholder="排序方式" clearable style="width: 140px" @change="handleSearch">
              <el-option label="最新发布" value="createTime_desc" />
              <el-option label="最早发布" value="createTime_asc" />
              <el-option label="难度升序" value="difficulty_asc" />
              <el-option label="难度降序" value="difficulty_desc" />
              <el-option label="浏览最多" value="viewCount_desc" />
              <el-option label="正确率最高" value="correctRate_desc" />
              <el-option label="正确率最低" value="correctRate_asc" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="question-list">
        <el-card v-for="question in questionList" :key="question.id" class="question-card">
          <div class="question-header">
            <el-tag :type="getTypeTagType(question.type)">{{ getTypeName(question.type) }}</el-tag>
            <el-rate v-model="question.difficulty" disabled />
            <div class="question-meta">
              <span v-if="question.examType">{{ getExamTypeName(question.examType) }}</span>
              <span v-if="question.year">{{ question.year }}年</span>
            </div>
          </div>
          <div class="question-title">{{ question.title }}</div>
          <div class="question-content" v-if="question.content">{{ question.content }}</div>
          <div class="question-image" v-if="question.images">
            <el-image :src="question.images" :preview-src-list="[question.images]" fit="contain" style="max-height: 150px; max-width: 100%;" />
          </div>
          <div class="question-footer">
            <div class="question-stats">
              <span><el-icon><View /></el-icon> {{ question.viewCount || 0 }}</span>
              <span v-if="question.correctRate !== null">
                <el-icon><TrendCharts /></el-icon> 正确率: {{ question.correctRate }}%
              </span>
            </div>
            <div class="question-actions">
              <el-button type="primary" size="small" @click="viewQuestion(question)">查看详情</el-button>
              <el-button 
                :type="favoriteIds.includes(question.id) ? 'warning' : 'default'" 
                size="small"
                @click="toggleFavorite(question.id)"
              >
                {{ favoriteIds.includes(question.id) ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </div>
        </el-card>
        
        <el-empty v-if="questionList.length === 0 && !loading" description="暂无题目数据" />
      </div>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="题目详情" width="700px">
      <div class="question-detail" v-if="currentQuestion">
        <div class="detail-header">
          <el-tag :type="getTypeTagType(currentQuestion.type)">{{ getTypeName(currentQuestion.type) }}</el-tag>
          <el-rate v-model="currentQuestion.difficulty" disabled />
          <div class="detail-meta">
            <span v-if="currentQuestion.examType">{{ getExamTypeName(currentQuestion.examType) }}</span>
            <span v-if="currentQuestion.year">{{ currentQuestion.year }}年</span>
          </div>
        </div>
        <h3 class="detail-title">{{ currentQuestion.title }}</h3>
        <div class="detail-content" v-if="currentQuestion.content">{{ currentQuestion.content }}</div>
        <div class="detail-image" v-if="currentQuestion.images">
          <el-image :src="currentQuestion.images" :preview-src-list="[currentQuestion.images]" fit="contain" style="max-height: 300px; max-width: 100%;" />
        </div>
        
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

        <div class="answer-input" v-else>
          <el-input v-model="userAnswer" type="textarea" :rows="3" placeholder="请输入您的答案" :disabled="showAnswer" />
        </div>

        <div class="action-area" v-if="!showAnswer">
          <el-button type="primary" @click="submitAnswer">提交答案</el-button>
        </div>

        <div class="analysis-area" v-if="showAnswer">
          <el-divider />
          <div class="result-info" :class="{ 'correct': isAnswerCorrect, 'wrong': !isAnswerCorrect }">
            <el-icon v-if="isAnswerCorrect"><CircleCheck /></el-icon>
            <el-icon v-else><CircleClose /></el-icon>
            <span>{{ isAnswerCorrect ? '回答正确！' : '回答错误' }}</span>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, TrendCharts, Document, Select, Finished, Edit, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { getQuestionPage, getQuestionById, getQuestionStats } from '../api/question'
import { getCategoryList } from '../api/category'
import { getFavoriteIds, toggleFavorite as toggleFavoriteApi } from '../api/favorite'
import { addToErrorBook } from '../api/errorBook'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const questionList = ref([])
const categoryList = ref([])
const categoryTree = ref([])
const favoriteIds = ref([])
const dialogVisible = ref(false)
const currentQuestion = ref(null)
const selectedOptions = ref([])
const userAnswer = ref('')
const showAnswer = ref(false)
const isAnswerCorrect = ref(false)

const stats = reactive({
  total: 0,
  typeStats: {},
  difficultyStats: {},
  examTypeStats: {}
})

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  categoryIds: [],
  type: '',
  difficulty: null,
  examType: '',
  year: null,
  sortBy: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const currentYear = new Date().getFullYear()
const yearOptions = Array.from({ length: 10 }, (_, i) => currentYear - i)

const needOptions = computed(() => {
  return currentQuestion.value && ['single_choice', 'multi_choice', 'true_false'].includes(currentQuestion.value.type)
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

const getExamTypeName = (type) => {
  const typeMap = { 'national': '国考', 'provincial': '省考', 'public': '事业单位' }
  return typeMap[type] || ''
}

const buildCategoryTree = (categories, parentId = null) => {
  return categories
    .filter(cat => cat.parentId === parentId)
    .map(cat => ({
      ...cat,
      children: buildCategoryTree(categories, cat.id)
    }))
}

const handleCategoryChange = (val) => {
  searchForm.categoryId = val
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

const fetchStats = async () => {
  try {
    const res = await getQuestionStats()
    Object.assign(stats, res.data)
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchQuestionList = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      keyword: searchForm.keyword || undefined,
      categoryId: searchForm.categoryId || undefined,
      type: searchForm.type || undefined,
      difficulty: searchForm.difficulty || undefined,
      examType: searchForm.examType || undefined,
      year: searchForm.year || undefined
    }
    
    if (searchForm.sortBy) {
      const [field, order] = searchForm.sortBy.split('_')
      params.sortField = field
      params.sortOrder = order
    }
    
    const res = await getQuestionPage(params)
    questionList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取题目列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchCategoryList = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res.data || []
    categoryTree.value = buildCategoryTree(res.data || [])
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

const fetchFavoriteIds = async () => {
  if (!userStore.user) return
  try {
    const res = await getFavoriteIds(userStore.user.id)
    favoriteIds.value = res.data || []
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchQuestionList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', categoryId: null, categoryIds: [], type: '', difficulty: null, examType: '', year: null })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchQuestionList()
}

const handleCurrentChange = () => {
  fetchQuestionList()
}

const viewQuestion = async (question) => {
  try {
    const res = await getQuestionById(question.id)
    currentQuestion.value = res.data
    selectedOptions.value = []
    userAnswer.value = ''
    showAnswer.value = false
    isAnswerCorrect.value = false
    dialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const toggleFavorite = async (questionId) => {
  if (!userStore.user) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await toggleFavoriteApi(userStore.user.id, questionId)
    await fetchFavoriteIds()
  } catch (error) {
    console.error('操作失败:', error)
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
  
  isAnswerCorrect.value = answer.toLowerCase() === correctAnswer.toLowerCase()
  
  if (!isAnswerCorrect.value && userStore.user) {
    await addToErrorBook(userStore.user.id, currentQuestion.value.id)
  }
  
  showAnswer.value = true
}

onMounted(() => {
  if (route.query.categoryId) {
    searchForm.categoryId = Number(route.query.categoryId)
    searchForm.categoryIds = [Number(route.query.categoryId)]
  }
  fetchStats()
  fetchQuestionList()
  fetchCategoryList()
  fetchFavoriteIds()
})
</script>

<style scoped>
.questions-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.stat-card {
  cursor: default;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.filter-card {
  margin-bottom: 20px;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.question-card {
  cursor: pointer;
  transition: all 0.3s;
}

.question-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 10px;
}

.question-meta {
  margin-left: auto;
  display: flex;
  gap: 10px;
  color: #909399;
  font-size: 14px;
}

.question-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 10px;
}

.question-content {
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
  line-height: 1.6;
}

.question-image {
  margin-bottom: 15px;
}

.question-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.question-stats {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 14px;
}

.question-stats span {
  display: flex;
  align-items: center;
  gap: 5px;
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

.detail-meta {
  margin-left: auto;
  display: flex;
  gap: 10px;
  color: #909399;
  font-size: 14px;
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

.detail-image {
  margin-bottom: 20px;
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

.action-area {
  margin-top: 20px;
}

.result-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
}

.result-info.correct {
  color: #67C23A;
}

.result-info.wrong {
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
