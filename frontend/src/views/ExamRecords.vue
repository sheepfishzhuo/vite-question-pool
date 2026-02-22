<template>
  <div class="exam-records">
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalRecords }}</div>
              <div class="stat-label">总记录数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="24"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedRecords }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="24"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.avgScore }}</div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="24"><DataAnalysis /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.passRate }}%</div>
              <div class="stat-label">通过率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>考试记录管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="用户">
          <el-input v-model="searchForm.username" placeholder="用户名" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="试卷">
          <el-input v-model="searchForm.paperTitle" placeholder="试卷名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="已完成" :value="1" />
            <el-option label="未完成" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="recordList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120">
          <template #default="{ row }">
            {{ row.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="paperTitle" label="试卷" min-width="180">
          <template #default="{ row }">
            {{ row.paper?.title || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="成绩" width="120">
          <template #default="{ row }">
            <span :class="['score', { pass: isPassed(row) }]">
              {{ row.score }} / {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="用时" width="100">
          <template #default="{ row }">
            {{ row.duration ? row.duration + '分钟' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'">
              {{ row.status === 1 ? '已完成' : '未完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ row.submitTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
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

    <el-dialog v-model="detailDialogVisible" title="考试详情" width="900px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户">{{ currentRecord.username }}</el-descriptions-item>
        <el-descriptions-item label="试卷">{{ currentRecord.paper?.title }}</el-descriptions-item>
        <el-descriptions-item label="成绩">
          <span :class="['score', { pass: isPassed(currentRecord) }]">
            {{ currentRecord.score }} / {{ currentRecord.totalScore }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="用时">{{ currentRecord.duration }}分钟</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentRecord.startTime }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentRecord.submitTime }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider>答题详情</el-divider>
      
      <el-table :data="currentRecord.questions" max-height="400">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="question.title" label="题目" min-width="200" show-overflow-tooltip />
        <el-table-column prop="question.type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeTagType(row.question?.type)">
              {{ getTypeName(row.question?.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column label="用户答案" width="120">
          <template #default="{ row }">
            {{ getUserAnswer(row.questionId) || '未作答' }}
          </template>
        </el-table-column>
        <el-table-column prop="question.answer" label="正确答案" width="120" />
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag :type="isQuestionCorrect(row) ? 'success' : 'danger'" size="small">
              {{ isQuestionCorrect(row) ? '正确' : '错误' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, CircleCheck, TrendCharts, DataAnalysis } from '@element-plus/icons-vue'
import { getAllExamRecords, getExamRecordDetail, deleteExamRecord, getExamRecordsStats } from '../api/admin'

const loading = ref(false)
const recordList = ref([])
const detailDialogVisible = ref(false)
const currentRecord = ref({})
const userAnswersMap = ref({})

const stats = reactive({
  totalRecords: 0,
  completedRecords: 0,
  avgScore: 0,
  avgDuration: 0,
  passRate: 0
})

const searchForm = reactive({
  username: '',
  paperTitle: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const fetchStats = async () => {
  try {
    const res = await getExamRecordsStats()
    Object.assign(stats, res.data)
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchRecordList = async () => {
  loading.value = true
  try {
    const res = await getAllExamRecords({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    recordList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取考试记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchRecordList()
}

const handleReset = () => {
  Object.assign(searchForm, { username: '', paperTitle: '', status: null })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchRecordList()
}

const handleCurrentChange = () => {
  fetchRecordList()
}

const handleView = async (row) => {
  try {
    const res = await getExamRecordDetail(row.id)
    currentRecord.value = res.data
    
    if (res.data.userAnswers) {
      try {
        userAnswersMap.value = JSON.parse(res.data.userAnswers)
      } catch (e) {
        userAnswersMap.value = {}
      }
    }
    
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该考试记录吗？', '提示', { type: 'warning' })
    await deleteExamRecord(row.id)
    ElMessage.success('删除成功')
    fetchRecordList()
    fetchStats()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const isPassed = (row) => {
  if (!row || !row.totalScore) return false
  return row.score >= row.totalScore * 0.6
}

const getUserAnswer = (questionId) => {
  return userAnswersMap.value[questionId] || userAnswersMap.value[String(questionId)] || ''
}

const isQuestionCorrect = (row) => {
  const userAnswer = getUserAnswer(row.questionId)
  if (!userAnswer || !row.question?.answer) return false
  
  const correctAnswer = row.question.answer.trim()
  const ua = userAnswer.trim()
  
  if (row.question.type === 'true_false') {
    return ua === correctAnswer
  }
  
  return ua.toLowerCase() === correctAnswer.toLowerCase()
}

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

onMounted(() => {
  fetchStats()
  fetchRecordList()
})
</script>

<style scoped>
.exam-records {
  padding: 0;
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.score {
  font-weight: bold;
  color: #F56C6C;
}

.score.pass {
  color: #67C23A;
}
</style>
