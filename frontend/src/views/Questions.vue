<template>
  <div class="questions">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>题库管理</span>
          <div class="header-buttons">
            <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
              <el-icon><Delete /></el-icon>
              批量删除 ({{ selectedIds.length }})
            </el-button>
            <el-button type="warning" :disabled="selectedIds.length === 0" @click="handleBatchCategory">
              <el-icon><Folder /></el-icon>
              批量改分类
            </el-button>
            <el-button type="info" :disabled="selectedIds.length === 0" @click="handleBatchDifficulty">
              <el-icon><Star /></el-icon>
              批量改难度
            </el-button>
            <el-button type="success" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
            <el-button type="warning" @click="handleImport">
              <el-icon><Upload /></el-icon>
              导入
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加题目
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索题目" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="选择分类" clearable style="width: 150px">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="选择类型" clearable style="width: 150px">
            <el-option label="单选题" value="single_choice" />
            <el-option label="多选题" value="multi_choice" />
            <el-option label="判断题" value="true_false" />
            <el-option label="简答题" value="essay" />
            <el-option label="填空题" value="fill_blank" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="searchForm.difficulty" placeholder="选择难度" clearable style="width: 120px">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table 
        :data="questionList" 
        style="width: 100%" 
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="题目" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度" width="120">
          <template #default="{ row }">
            <el-rate v-model="row.difficulty" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="examType" label="考试类型" width="100">
          <template #default="{ row }">
            {{ getExamTypeName(row.examType) }}
          </template>
        </el-table-column>
        <el-table-column prop="year" label="年份" width="80" />
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px" destroy-on-close>
      <el-form :model="questionForm" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="题目标题" prop="title">
          <el-input v-model="questionForm.title" placeholder="请输入题目标题" />
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input v-model="questionForm.content" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </el-form-item>
        <el-form-item label="题目类型" prop="type">
          <el-select v-model="questionForm.type" placeholder="选择题目类型" style="width: 200px" :teleported="false">
            <el-option label="单选题" value="single_choice" />
            <el-option label="多选题" value="multi_choice" />
            <el-option label="判断题" value="true_false" />
            <el-option label="简答题" value="essay" />
            <el-option label="填空题" value="fill_blank" />
          </el-select>
        </el-form-item>
        <el-form-item label="选项" v-if="needOptions">
          <div v-if="questionForm.type === 'true_false'" class="true-false-options">
            <el-radio-group v-model="questionForm.answer">
              <el-radio value="正确">正确</el-radio>
              <el-radio value="错误">错误</el-radio>
            </el-radio-group>
          </div>
          <div v-else>
            <div v-for="(option, index) in questionForm.optionsList" :key="index" class="option-item">
              <el-input v-model="option.key" style="width: 60px;" placeholder="A" />
              <el-input v-model="option.value" style="flex: 1; margin-left: 10px;" placeholder="选项内容" />
              <el-button type="danger" link @click="removeOption(index)" style="margin-left: 10px;">删除</el-button>
            </div>
            <el-button type="primary" link @click="addOption">添加选项</el-button>
          </div>
        </el-form-item>
        <el-form-item label="答案" prop="answer" v-if="questionForm.type !== 'true_false'">
          <el-input v-model="questionForm.answer" type="textarea" :rows="2" placeholder="请输入答案（多选题答案如：ABC）" />
        </el-form-item>
        <el-form-item label="解析">
          <el-input v-model="questionForm.analysis" type="textarea" :rows="3" placeholder="请输入解析" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-rate v-model="questionForm.difficulty" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="questionForm.categoryId" placeholder="选择分类" :teleported="false">
                <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试类型">
              <el-select v-model="questionForm.examType" placeholder="选择考试类型" clearable style="width: 100%" :teleported="false">
                <el-option label="国考" value="national" />
                <el-option label="省考" value="provincial" />
                <el-option label="事业单位" value="public" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年份">
              <el-input v-model.number="questionForm.year" placeholder="如：2023" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="来源">
          <el-input v-model="questionForm.source" placeholder="请输入题目来源" />
        </el-form-item>
        <el-form-item label="题目图片">
          <el-upload
            class="image-uploader"
            :action="uploadAction"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            accept="image/*"
          >
            <img v-if="questionForm.images" :src="questionForm.images" class="uploaded-image" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
          <el-button v-if="questionForm.images" type="danger" link @click="questionForm.images = ''">删除图片</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="题目详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="题目" :span="2">{{ currentQuestion.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">{{ currentQuestion.content }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getTypeName(currentQuestion.type) }}</el-descriptions-item>
        <el-descriptions-item label="难度">
          <el-rate v-model="currentQuestion.difficulty" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="选项" :span="2" v-if="currentQuestion.options">
          <div v-for="opt in parseOptions(currentQuestion.options)" :key="opt.key">
            {{ opt.key }}. {{ opt.value }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="答案" :span="2">{{ currentQuestion.answer }}</el-descriptions-item>
        <el-descriptions-item label="解析" :span="2">{{ currentQuestion.analysis }}</el-descriptions-item>
        <el-descriptions-item label="考试类型">{{ getExamTypeName(currentQuestion.examType) }}</el-descriptions-item>
        <el-descriptions-item label="年份">{{ currentQuestion.year }}</el-descriptions-item>
        <el-descriptions-item label="来源" :span="2">{{ currentQuestion.source }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="importDialogVisible" title="导入题目" width="500px">
      <el-alert type="info" :closable="false" style="margin-bottom: 20px;">
        <template #title>
          <div>请先下载模板，按模板格式填写后上传</div>
        </template>
      </el-alert>
      <el-button type="primary" link @click="downloadTemplate" style="margin-bottom: 20px;">
        <el-icon><Download /></el-icon>
        下载导入模板
      </el-button>
      <el-upload
        ref="uploadRef"
        :action="uploadUrl"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :before-upload="beforeUpload"
        :show-file-list="true"
        :auto-upload="false"
        accept=".xlsx,.xls"
        :limit="1"
      >
        <template #trigger>
          <el-button type="primary">选择文件</el-button>
        </template>
        <el-button type="success" @click="submitUpload" style="margin-left: 10px;">
          开始导入
        </el-button>
      </el-upload>
    </el-dialog>

    <el-dialog v-model="batchCategoryDialogVisible" title="批量修改分类" width="400px">
      <el-form label-width="80px">
        <el-form-item label="选择分类">
          <el-select v-model="batchCategoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchCategoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchCategory">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="batchDifficultyDialogVisible" title="批量修改难度" width="400px">
      <el-form label-width="80px">
        <el-form-item label="选择难度">
          <el-select v-model="batchDifficulty" placeholder="选择难度" style="width: 100%">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDifficultyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBatchDifficulty">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, Upload, Delete, Folder, Star } from '@element-plus/icons-vue'
import { getQuestionPage, getQuestionById, addQuestion, updateQuestion, deleteQuestion, batchDeleteQuestions, batchUpdateCategory, batchUpdateDifficulty } from '../api/question'
import { getCategoryList } from '../api/category'
import { useAdminStore } from '../stores/admin'

const adminStore = useAdminStore()
const loading = ref(false)
const questionList = ref([])
const categoryList = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const importDialogVisible = ref(false)
const batchCategoryDialogVisible = ref(false)
const batchDifficultyDialogVisible = ref(false)
const uploadRef = ref(null)
const selectedIds = ref([])
const batchCategoryId = ref(null)
const batchDifficulty = ref(null)

const uploadUrl = '/api/admin/questions/import'
const uploadHeaders = computed(() => ({
  Authorization: adminStore.token
}))
const dialogTitle = ref('添加题目')
const currentQuestion = ref({})
const formRef = ref(null)

const searchForm = reactive({
  keyword: '',
  categoryId: null,
  type: '',
  difficulty: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const questionForm = reactive({
  id: null,
  title: '',
  content: '',
  type: 'single_choice',
  options: '',
  optionsList: [],
  answer: '',
  analysis: '',
  difficulty: 1,
  categoryId: null,
  examType: '',
  year: null,
  source: '',
  images: ''
})

const uploadAction = '/api/upload/image'

const rules = {
  title: [{ required: true, message: '请输入题目标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择题目类型', trigger: 'change' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }],
  difficulty: [{ required: true, message: '请选择难度', trigger: 'change' }]
}

const needOptions = computed(() => {
  return ['single_choice', 'multi_choice', 'true_false'].includes(questionForm.type)
})

watch(() => questionForm.type, (newType) => {
  if (newType === 'true_false') {
    questionForm.answer = ''
    questionForm.optionsList = []
  } else if (['single_choice', 'multi_choice'].includes(newType)) {
    if (questionForm.optionsList.length === 0) {
      questionForm.optionsList = [
        { key: 'A', value: '' },
        { key: 'B', value: '' },
        { key: 'C', value: '' },
        { key: 'D', value: '' }
      ]
    }
  } else {
    questionForm.optionsList = []
  }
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
  const typeMap = {
    'national': '国考',
    'provincial': '省考',
    'public': '事业单位'
  }
  return typeMap[type] || type || '-'
}

const parseOptions = (options) => {
  try {
    return JSON.parse(options) || []
  } catch {
    return []
  }
}

const fetchQuestionList = async () => {
  loading.value = true
  try {
    const res = await getQuestionPage({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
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
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const handleSearch = () => {
  pagination.current = 1
  fetchQuestionList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    keyword: '',
    categoryId: null,
    type: '',
    difficulty: null
  })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchQuestionList()
}

const handleCurrentChange = () => {
  fetchQuestionList()
}

const resetForm = () => {
  Object.assign(questionForm, {
    id: null,
    title: '',
    content: '',
    type: 'single_choice',
    options: '',
    optionsList: [],
    answer: '',
    analysis: '',
    difficulty: 1,
    categoryId: null,
    examType: '',
    year: null,
    source: '',
    images: ''
  })
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleImageSuccess = (response) => {
  if (response.code === 200) {
    questionForm.images = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '添加题目'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  try {
    const res = await getQuestionById(row.id)
    Object.assign(questionForm, res.data)
    if (questionForm.options) {
      questionForm.optionsList = parseOptions(questionForm.options)
    }
    dialogTitle.value = '编辑题目'
    dialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const handleView = async (row) => {
  try {
    const res = await getQuestionById(row.id)
    currentQuestion.value = res.data
    viewDialogVisible.value = true
  } catch (error) {
    console.error('获取题目详情失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该题目吗？', '提示', {
      type: 'warning'
    })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    fetchQuestionList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的题目')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 道题目吗？`, '提示', {
      type: 'warning'
    })
    await batchDeleteQuestions(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    fetchQuestionList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
    }
  }
}

const handleBatchCategory = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要修改的题目')
    return
  }
  batchCategoryId.value = null
  batchCategoryDialogVisible.value = true
}

const confirmBatchCategory = async () => {
  if (!batchCategoryId.value) {
    ElMessage.warning('请选择分类')
    return
  }
  
  try {
    await batchUpdateCategory(selectedIds.value, batchCategoryId.value)
    ElMessage.success('批量修改分类成功')
    batchCategoryDialogVisible.value = false
    selectedIds.value = []
    fetchQuestionList()
  } catch (error) {
    console.error('批量修改分类失败:', error)
  }
}

const handleBatchDifficulty = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要修改的题目')
    return
  }
  batchDifficulty.value = null
  batchDifficultyDialogVisible.value = true
}

const confirmBatchDifficulty = async () => {
  if (!batchDifficulty.value) {
    ElMessage.warning('请选择难度')
    return
  }
  
  try {
    await batchUpdateDifficulty(selectedIds.value, batchDifficulty.value)
    ElMessage.success('批量修改难度成功')
    batchDifficultyDialogVisible.value = false
    selectedIds.value = []
    fetchQuestionList()
  } catch (error) {
    console.error('批量修改难度失败:', error)
  }
}

const addOption = () => {
  const keys = 'ABCDEFGHIJ'
  const nextKey = keys[questionForm.optionsList.length] || String(questionForm.optionsList.length + 1)
  questionForm.optionsList.push({ key: nextKey, value: '' })
}

const removeOption = (index) => {
  questionForm.optionsList.splice(index, 1)
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    const data = { ...questionForm }
    if (needOptions.value) {
      data.options = JSON.stringify(questionForm.optionsList)
    }
    
    if (data.id) {
      await updateQuestion(data)
      ElMessage.success('更新成功')
    } else {
      await addQuestion(data)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    fetchQuestionList()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const handleExport = () => {
  const params = new URLSearchParams()
  if (searchForm.categoryId) params.append('categoryId', searchForm.categoryId)
  if (searchForm.type) params.append('type', searchForm.type)
  if (searchForm.difficulty) params.append('difficulty', searchForm.difficulty)
  params.append('token', adminStore.token)
  
  const url = '/api/admin/questions/export?' + params.toString()
  window.open(url, '_blank')
}

const handleImport = () => {
  importDialogVisible.value = true
}

const downloadTemplate = () => {
  const url = '/api/admin/questions/template?token=' + adminStore.token
  window.open(url, '_blank')
}

const beforeUpload = (file) => {
  const isExcel = file.name.endsWith('.xlsx') || file.name.endsWith('.xls')
  if (!isExcel) {
    ElMessage.error('只能上传Excel文件')
    return false
  }
  return true
}

const submitUpload = () => {
  uploadRef.value?.submit()
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success(response.message || '导入成功')
    importDialogVisible.value = false
    fetchQuestionList()
  } else {
    ElMessage.error(response.message || '导入失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败，请检查文件格式')
}

onMounted(() => {
  fetchQuestionList()
  fetchCategoryList()
})
</script>

<style scoped>
.questions {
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

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.true-false-options {
  padding: 10px 0;
}

.image-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 178px;
  height: 178px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.image-uploader:hover {
  border-color: #409eff;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.uploaded-image {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: contain;
}
</style>
