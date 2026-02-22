<template>
  <div class="papers">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>试卷管理</span>
          <div class="header-buttons">
            <el-button type="success" @click="handleGenerate">智能组卷</el-button>
            <el-button type="primary" @click="handleCreate">新建试卷</el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索试卷名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="考试类型">
          <el-select v-model="searchForm.examType" placeholder="选择类型" clearable style="width: 150px">
            <el-option label="国考" value="national" />
            <el-option label="省考" value="provincial" />
            <el-option label="事业单位" value="public" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="paperList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="试卷标题" min-width="200" />
        <el-table-column prop="questionCount" label="题目数量" width="100" />
        <el-table-column prop="totalScore" label="总分" width="80" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" />
        <el-table-column prop="examType" label="考试类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getExamTypeTag(row.examType)">
              {{ getExamTypeName(row.examType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">预览</el-button>
            <el-button type="success" link @click="handleCopy(row)">复制</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" destroy-on-close>
      <el-form :model="paperForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="试卷标题" prop="title">
          <el-input v-model="paperForm.title" placeholder="请输入试卷标题" />
        </el-form-item>
        <el-form-item label="试卷描述" prop="description">
          <el-input v-model="paperForm.description" type="textarea" :rows="3" placeholder="请输入试卷描述" />
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="paperForm.duration" :min="10" :max="300" /> 分钟
        </el-form-item>
        <el-form-item label="考试类型" prop="examType">
          <el-select v-model="paperForm.examType" placeholder="选择考试类型" style="width: 100%" :teleported="false">
            <el-option label="国考" value="national" />
            <el-option label="省考" value="provincial" />
            <el-option label="事业单位" value="public" />
          </el-select>
        </el-form-item>
        <el-form-item label="选择题目" prop="questionIds">
          <el-button type="primary" size="small" @click="showQuestionSelector">选择题目 (已选: {{ paperForm.questionIds.length }}题)</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="questionSelectorVisible" title="选择题目" width="900px">
      <el-table 
        ref="questionTableRef"
        :data="questionList" 
        @selection-change="handleSelectionChange"
        v-loading="questionLoading"
        max-height="400"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="题目标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getQuestionTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            <el-tag :type="getDifficultyTag(row.difficulty)" size="small">
              {{ getDifficultyName(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="questionPagination.current"
        v-model:page-size="questionPagination.size"
        :total="questionPagination.total"
        layout="total, prev, pager, next"
        @current-change="loadQuestions"
        style="margin-top: 15px; justify-content: flex-end;"
      />
      <template #footer>
        <el-button @click="questionSelectorVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmQuestionSelection">确定选择</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="试卷预览" width="1000px">
      <div class="paper-preview">
        <div class="paper-header">
          <h2>{{ viewPaper.title }}</h2>
          <div class="paper-info">
            <span>考试类型：{{ getExamTypeName(viewPaper.examType) }}</span>
            <span>题目数量：{{ viewPaper.questionCount }}题</span>
            <span>总分：{{ viewPaper.totalScore }}分</span>
            <span>考试时长：{{ viewPaper.duration }}分钟</span>
          </div>
          <div class="paper-desc" v-if="viewPaper.description">{{ viewPaper.description }}</div>
        </div>
        <el-divider />
        <div class="paper-questions">
          <div v-for="(q, index) in viewQuestions" :key="q.id" class="question-item">
            <div class="question-header">
              <span class="question-index">{{ index + 1 }}.</span>
              <span class="question-title">{{ q.question?.title || q.title }}</span>
              <el-tag size="small" :type="getTypeTag(q.question?.type || q.type)">
                {{ getQuestionTypeName(q.question?.type || q.type) }}
              </el-tag>
              <span class="question-score">({{ q.score }}分)</span>
            </div>
            <div class="question-content" v-if="q.question?.content || q.content">
              {{ q.question?.content || q.content }}
            </div>
            <div class="question-options" v-if="q.question?.options || q.options">
              <div v-for="opt in parseOptions(q.question?.options || q.options)" :key="opt.key" class="option-item">
                {{ opt.key }}. {{ opt.value }}
              </div>
            </div>
            <div class="question-footer">
              <el-button type="primary" link size="small" @click="toggleAnswer(q)">
                {{ q.showAnswer ? '隐藏答案' : '查看答案' }}
              </el-button>
              <div v-if="q.showAnswer" class="answer-section">
                <div class="answer"><strong>答案：</strong>{{ q.question?.answer || q.answer }}</div>
                <div class="analysis" v-if="q.question?.analysis || q.analysis">
                  <strong>解析：</strong>{{ q.question?.analysis || q.analysis }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="generateDialogVisible" title="智能组卷" width="700px" destroy-on-close>
      <el-form :model="generateForm" :rules="generateRules" ref="generateFormRef" label-width="100px">
        <el-form-item label="试卷标题" prop="title">
          <el-input v-model="generateForm.title" placeholder="请输入试卷标题" />
        </el-form-item>
        <el-form-item label="试卷描述">
          <el-input v-model="generateForm.description" type="textarea" :rows="2" placeholder="请输入试卷描述" />
        </el-form-item>
        <el-form-item label="考试时长" prop="duration">
          <el-input-number v-model="generateForm.duration" :min="10" :max="300" /> 分钟
        </el-form-item>
        <el-form-item label="考试类型">
          <el-select v-model="generateForm.examType" placeholder="选择考试类型" clearable style="width: 100%" :teleported="false">
            <el-option label="国考" value="national" />
            <el-option label="省考" value="provincial" />
            <el-option label="事业单位" value="public" />
          </el-select>
        </el-form-item>
        <el-divider content-position="left">组卷条件</el-divider>
        <el-form-item label="题目分类">
          <el-select v-model="generateForm.conditions.categoryId" placeholder="选择分类" clearable style="width: 100%" :teleported="false">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="generateForm.conditions.difficulty" placeholder="选择难度" clearable style="width: 100%" :teleported="false">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="年份">
          <el-input-number v-model="generateForm.conditions.year" :min="2000" :max="2030" placeholder="选择年份" clearable />
        </el-form-item>
        <el-divider content-position="left">题型配置</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单选题">
              <el-input-number v-model="generateForm.conditions.typeConfig.single_choice" :min="0" :max="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="多选题">
              <el-input-number v-model="generateForm.conditions.typeConfig.multi_choice" :min="0" :max="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="判断题">
              <el-input-number v-model="generateForm.conditions.typeConfig.true_false" :min="0" :max="50" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="填空题">
              <el-input-number v-model="generateForm.conditions.typeConfig.fill_blank" :min="0" :max="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="简答题">
              <el-input-number v-model="generateForm.conditions.typeConfig.essay" :min="0" :max="20" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-alert type="info" :closable="false" style="margin-top: 10px;">
          <template #title>
            <div>预计题目总数：{{ totalQuestionCount }} 题</div>
          </template>
        </el-alert>
      </el-form>
      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleGenerateSubmit" :loading="generateLoading">开始组卷</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPaperPage, getPaperDetail, getPaperQuestions, createPaper, updatePaper, deletePaper, generatePaper } from '../api/paper'
import { getQuestionPage } from '../api/question'
import { getCategoryList } from '../api/category'

const loading = ref(false)
const paperList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建试卷')
const formRef = ref(null)
const isEdit = ref(false)
const categoryList = ref([])

const searchForm = reactive({
  keyword: '',
  examType: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const paperForm = reactive({
  id: null,
  title: '',
  description: '',
  duration: 120,
  examType: '',
  questionIds: []
})

const rules = {
  title: [{ required: true, message: '请输入试卷标题', trigger: 'blur' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }],
  examType: [{ required: true, message: '请选择考试类型', trigger: 'change' }]
}

const questionSelectorVisible = ref(false)
const questionLoading = ref(false)
const questionList = ref([])
const questionTableRef = ref(null)
const selectedQuestions = ref([])

const questionPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const viewDialogVisible = ref(false)
const viewPaper = ref({})
const viewQuestions = ref([])

const generateDialogVisible = ref(false)
const generateFormRef = ref(null)
const generateLoading = ref(false)

const generateForm = reactive({
  title: '',
  description: '',
  duration: 120,
  examType: '',
  conditions: {
    categoryId: null,
    difficulty: null,
    year: null,
    typeConfig: {
      single_choice: 20,
      multi_choice: 10,
      true_false: 10,
      fill_blank: 5,
      essay: 2
    }
  }
})

const generateRules = {
  title: [{ required: true, message: '请输入试卷标题', trigger: 'blur' }],
  duration: [{ required: true, message: '请输入考试时长', trigger: 'blur' }]
}

const totalQuestionCount = computed(() => {
  const config = generateForm.conditions.typeConfig
  return (config.single_choice || 0) + (config.multi_choice || 0) + 
         (config.true_false || 0) + (config.fill_blank || 0) + (config.essay || 0)
})

const fetchPaperList = async () => {
  loading.value = true
  try {
    const res = await getPaperPage({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    paperList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchPaperList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', examType: '' })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchPaperList()
}

const handleCurrentChange = () => {
  fetchPaperList()
}

const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新建试卷'
  Object.assign(paperForm, {
    id: null,
    title: '',
    description: '',
    duration: 120,
    examType: '',
    questionIds: []
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑试卷'
  
  const res = await getPaperDetail(row.id)
  Object.assign(paperForm, {
    id: res.data.id,
    title: res.data.title,
    description: res.data.description,
    duration: res.data.duration,
    examType: res.data.examType,
    questionIds: []
  })
  
  const questionsRes = await getPaperQuestions(row.id)
  paperForm.questionIds = questionsRes.data.map(q => q.questionId)
  
  dialogVisible.value = true
}

const handleView = async (row) => {
  const res = await getPaperDetail(row.id)
  viewPaper.value = res.data
  
  const questionsRes = await getPaperQuestions(row.id)
  viewQuestions.value = questionsRes.data
  
  viewDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该试卷吗？', '提示', { type: 'warning' })
    await deletePaper(row.id)
    ElMessage.success('删除成功')
    fetchPaperList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const showQuestionSelector = async () => {
  questionSelectorVisible.value = true
  await loadQuestions()
}

const loadQuestions = async () => {
  questionLoading.value = true
  try {
    const res = await getQuestionPage({
      current: questionPagination.current,
      size: questionPagination.size
    })
    questionList.value = res.data.records || []
    questionPagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取题目列表失败:', error)
  } finally {
    questionLoading.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedQuestions.value = selection
}

const confirmQuestionSelection = () => {
  const newIds = selectedQuestions.value.map(q => q.id)
  const existingIds = paperForm.questionIds.filter(id => !questionList.value.find(q => q.id === id))
  paperForm.questionIds = [...new Set([...existingIds, ...newIds])]
  questionSelectorVisible.value = false
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    if (paperForm.questionIds.length === 0) {
      ElMessage.warning('请选择题目')
      return
    }
    
    if (isEdit.value) {
      await updatePaper(paperForm)
      ElMessage.success('更新成功')
    } else {
      await createPaper(paperForm)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchPaperList()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const getExamTypeName = (type) => {
  const map = { national: '国考', provincial: '省考', public: '事业单位' }
  return map[type] || type
}

const getExamTypeTag = (type) => {
  const map = { national: 'danger', provincial: 'warning', public: 'success' }
  return map[type] || 'info'
}

const getQuestionTypeName = (type) => {
  const map = { 
    single_choice: '单选题', 
    multi_choice: '多选题', 
    true_false: '判断题',
    fill_blank: '填空题',
    essay: '简答题'
  }
  return map[type] || type
}

const getDifficultyName = (level) => {
  const map = { 1: '简单', 2: '中等', 3: '困难' }
  return map[level] || '未知'
}

const getDifficultyTag = (level) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger' }
  return map[level] || 'info'
}

const getTypeTag = (type) => {
  const map = { 
    single_choice: 'primary', 
    multi_choice: 'success', 
    true_false: 'warning',
    fill_blank: 'info',
    essay: 'danger'
  }
  return map[type] || 'info'
}

const parseOptions = (options) => {
  try {
    return JSON.parse(options) || []
  } catch {
    return []
  }
}

const toggleAnswer = (question) => {
  question.showAnswer = !question.showAnswer
}

const handleCopy = async (row) => {
  try {
    const res = await getPaperDetail(row.id)
    const questionsRes = await getPaperQuestions(row.id)
    
    isEdit.value = false
    dialogTitle.value = '复制试卷'
    Object.assign(paperForm, {
      id: null,
      title: res.data.title + ' (副本)',
      description: res.data.description,
      duration: res.data.duration,
      examType: res.data.examType,
      questionIds: questionsRes.data.map(q => q.questionId)
    })
    
    dialogVisible.value = true
  } catch (error) {
    console.error('复制试卷失败:', error)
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

const handleGenerate = () => {
  Object.assign(generateForm, {
    title: '',
    description: '',
    duration: 120,
    examType: '',
    conditions: {
      categoryId: null,
      difficulty: null,
      year: null,
      typeConfig: {
        single_choice: 20,
        multi_choice: 10,
        true_false: 10,
        fill_blank: 5,
        essay: 2
      }
    }
  })
  generateDialogVisible.value = true
}

const handleGenerateSubmit = async () => {
  try {
    await generateFormRef.value.validate()
    
    if (totalQuestionCount.value === 0) {
      ElMessage.warning('请至少选择一种题型')
      return
    }
    
    generateLoading.value = true
    const res = await generatePaper(generateForm)
    ElMessage.success('组卷成功')
    generateDialogVisible.value = false
    fetchPaperList()
  } catch (error) {
    console.error('组卷失败:', error)
  } finally {
    generateLoading.value = false
  }
}

onMounted(() => {
  fetchPaperList()
  fetchCategoryList()
})
</script>

<style scoped>
.papers {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
}

.paper-preview {
  max-height: 70vh;
  overflow-y: auto;
}

.paper-header {
  text-align: center;
  margin-bottom: 20px;
}

.paper-header h2 {
  margin-bottom: 15px;
  color: #303133;
}

.paper-info {
  display: flex;
  justify-content: center;
  gap: 30px;
  color: #606266;
  font-size: 14px;
}

.paper-desc {
  margin-top: 10px;
  color: #909399;
  font-size: 13px;
}

.paper-questions {
  padding: 0 20px;
}

.question-item {
  margin-bottom: 25px;
  padding: 15px;
  background-color: #fafafa;
  border-radius: 8px;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.question-index {
  font-weight: bold;
  color: #409eff;
}

.question-title {
  flex: 1;
  font-weight: 500;
  color: #303133;
}

.question-score {
  color: #909399;
  font-size: 13px;
}

.question-content {
  color: #606266;
  margin-bottom: 10px;
  line-height: 1.6;
}

.question-options {
  margin-left: 20px;
  margin-bottom: 10px;
}

.question-options .option-item {
  padding: 5px 0;
  color: #606266;
}

.question-footer {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #e4e7ed;
}

.answer-section {
  margin-top: 10px;
  padding: 10px;
  background-color: #f0f9eb;
  border-radius: 4px;
}

.answer-section .answer {
  color: #67c23a;
  margin-bottom: 5px;
}

.answer-section .analysis {
  color: #909399;
  font-size: 13px;
}
</style>
