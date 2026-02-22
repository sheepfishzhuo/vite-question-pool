<template>
  <div class="study-plan-page">
    <div class="container">
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
                <el-icon :size="24"><Calendar /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.totalPlans ?? 0 }}</div>
                <div class="stat-label">计划总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
                <el-icon :size="24"><Timer /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.activePlans ?? 0 }}</div>
                <div class="stat-label">进行中</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                <el-icon :size="24"><CircleCheck /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.completedPlans ?? 0 }}</div>
                <div class="stat-label">已完成</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                <el-icon :size="24"><TrendCharts /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.overallProgress ?? 0 }}%</div>
                <div class="stat-label">总进度</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-card v-if="todayPlans.length > 0" class="today-plans-card">
        <template #header>
          <div class="card-header">
            <span>今日学习计划</span>
            <el-tag type="success">{{ todayPlans.length }} 个计划</el-tag>
          </div>
        </template>
        <el-row :gutter="15">
          <el-col :span="8" v-for="plan in todayPlans" :key="plan.id">
            <div class="today-plan-item" @click="viewPlanDetail(plan)">
              <div class="plan-title">{{ plan.title }}</div>
              <div class="plan-progress">
                <el-progress :percentage="plan.progress || 0" :stroke-width="8" />
              </div>
              <div class="plan-meta">
                <span>{{ plan.completedQuestions || 0 }} / {{ plan.targetQuestions || 0 }} 题</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <el-card>
        <template #header>
          <div class="card-header">
            <span>我的学习计划</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新建计划
            </el-button>
          </div>
        </template>

        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="进行中" :value="0" />
              <el-option label="已完成" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>

        <div class="plan-list">
          <el-card v-for="plan in planList" :key="plan.id" class="plan-card" shadow="hover">
            <div class="plan-header">
              <div class="plan-info">
                <h3 class="plan-title">{{ plan.title }}</h3>
                <p class="plan-desc" v-if="plan.description">{{ plan.description }}</p>
              </div>
              <el-tag :type="plan.status === 1 ? 'success' : 'primary'">
                {{ plan.status === 1 ? '已完成' : '进行中' }}
              </el-tag>
            </div>
            
            <div class="plan-progress-section">
              <div class="progress-info">
                <span>学习进度</span>
                <span class="progress-text">{{ plan.completedQuestions || 0 }} / {{ plan.targetQuestions || 0 }} 题</span>
              </div>
              <el-progress 
                :percentage="plan.progress || 0" 
                :stroke-width="12"
                :status="plan.status === 1 ? 'success' : ''"
              />
            </div>

            <div class="plan-meta">
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ plan.startDate }} 至 {{ plan.endDate }}</span>
              </div>
              <div class="meta-item" v-if="plan.reminder">
                <el-icon><Bell /></el-icon>
                <span>每日提醒</span>
              </div>
            </div>

            <div class="plan-actions">
              <el-button type="primary" size="small" @click="viewPlanDetail(plan)">查看详情</el-button>
              <el-button size="small" @click="handleEdit(plan)" v-if="plan.status !== 1">编辑</el-button>
              <el-button type="danger" size="small" @click="handleDelete(plan)">删除</el-button>
            </div>
          </el-card>

          <el-empty v-if="planList.length === 0 && !loading" description="暂无学习计划" />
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
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form :model="planForm" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="计划标题" prop="title">
          <el-input v-model="planForm.title" placeholder="请输入计划标题" />
        </el-form-item>
        <el-form-item label="计划描述">
          <el-input v-model="planForm.description" type="textarea" :rows="2" placeholder="请输入计划描述" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker v-model="planForm.startDate" type="date" placeholder="选择开始日期" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期" prop="endDate">
              <el-date-picker v-model="planForm.endDate" type="date" placeholder="选择结束日期" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="每日提醒">
          <el-switch v-model="planForm.reminder" :active-value="1" :inactive-value="0" />
        </el-form-item>
        
        <el-divider>学习目标</el-divider>
        
        <div class="plan-items">
          <div v-for="(item, index) in planForm.items" :key="index" class="plan-item-row">
            <el-select v-model="item.categoryId" placeholder="选择分类" style="width: 200px" @change="handleItemCategoryChange(item)">
              <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
            <el-input-number v-model="item.targetCount" :min="1" :max="1000" placeholder="题目数量" style="width: 150px; margin-left: 10px;" />
            <el-date-picker v-model="item.dueDate" type="date" placeholder="截止日期" style="width: 150px; margin-left: 10px;" value-format="YYYY-MM-DD" />
            <el-button type="danger" link @click="removePlanItem(index)" style="margin-left: 10px;">删除</el-button>
          </div>
          <el-button type="primary" link @click="addPlanItem">
            <el-icon><Plus /></el-icon>
            添加学习目标
          </el-button>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="计划详情" width="800px">
      <div class="plan-detail" v-if="currentPlan">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="计划标题">{{ currentPlan.title }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentPlan.status === 1 ? 'success' : 'primary'">
              {{ currentPlan.status === 1 ? '已完成' : '进行中' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始日期">{{ currentPlan.startDate }}</el-descriptions-item>
          <el-descriptions-item label="结束日期">{{ currentPlan.endDate }}</el-descriptions-item>
          <el-descriptions-item label="计划描述" :span="2">{{ currentPlan.description || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-progress">
          <div class="progress-header">
            <span>总体进度</span>
            <span class="progress-text">{{ currentPlan.completedQuestions || 0 }} / {{ currentPlan.targetQuestions || 0 }} 题</span>
          </div>
          <el-progress 
            :percentage="currentPlan.progress || 0" 
            :stroke-width="16"
            :status="currentPlan.status === 1 ? 'success' : ''"
          />
        </div>

        <el-divider>学习目标详情</el-divider>

        <el-table :data="planItems" style="width: 100%">
          <el-table-column prop="categoryName" label="分类" width="150" />
          <el-table-column label="进度" width="200">
            <template #default="{ row }">
              <el-progress :percentage="row.progress || 0" :stroke-width="8" />
            </template>
          </el-table-column>
          <el-table-column label="完成情况" width="120">
            <template #default="{ row }">
              {{ row.completedCount || 0 }} / {{ row.targetCount || 0 }} 题
            </template>
          </el-table-column>
          <el-table-column prop="dueDate" label="截止日期" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '已完成' : '进行中' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Timer, CircleCheck, TrendCharts, Plus, Bell } from '@element-plus/icons-vue'
import { 
  getStudyPlans, 
  getStudyPlanDetail, 
  createStudyPlan, 
  updateStudyPlan, 
  deleteStudyPlan, 
  getPlanStats,
  getTodayPlans
} from '../api/studyPlan'
import { getCategoryList } from '../api/category'

const loading = ref(false)
const planList = ref([])
const todayPlans = ref([])
const categoryList = ref([])
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogTitle = ref('新建学习计划')
const currentPlan = ref(null)
const planItems = ref([])
const formRef = ref(null)

const stats = reactive({
  totalPlans: 0,
  activePlans: 0,
  completedPlans: 0,
  overallProgress: 0
})

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const planForm = reactive({
  id: null,
  title: '',
  description: '',
  startDate: '',
  endDate: '',
  reminder: 0,
  items: []
})

const rules = {
  title: [{ required: true, message: '请输入计划标题', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const fetchStats = async () => {
  try {
    const res = await getPlanStats()
    Object.assign(stats, res.data)
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchTodayPlans = async () => {
  try {
    const res = await getTodayPlans()
    todayPlans.value = res.data || []
  } catch (error) {
    console.error('获取今日计划失败:', error)
  }
}

const fetchPlanList = async () => {
  loading.value = true
  try {
    const res = await getStudyPlans({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    planList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取计划列表失败:', error)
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

const handleSearch = () => {
  pagination.current = 1
  fetchPlanList()
}

const handleReset = () => {
  searchForm.status = undefined
  pagination.current = 1
  fetchPlanList()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchPlanList()
}

const handleCurrentChange = () => {
  fetchPlanList()
}

const resetForm = () => {
  Object.assign(planForm, {
    id: null,
    title: '',
    description: '',
    startDate: '',
    endDate: '',
    reminder: 0,
    items: []
  })
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新建学习计划'
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  try {
    const res = await getStudyPlanDetail(row.id)
    Object.assign(planForm, {
      id: res.data.id,
      title: res.data.title,
      description: res.data.description,
      startDate: res.data.startDate,
      endDate: res.data.endDate,
      reminder: res.data.reminder,
      items: (res.data.items || []).map(item => ({
        categoryId: item.categoryId,
        categoryName: item.categoryName,
        targetCount: item.targetCount,
        dueDate: item.dueDate
      }))
    })
    dialogTitle.value = '编辑学习计划'
    dialogVisible.value = true
  } catch (error) {
    console.error('获取计划详情失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该学习计划吗？', '提示', { type: 'warning' })
    await deleteStudyPlan(row.id)
    ElMessage.success('删除成功')
    fetchPlanList()
    fetchStats()
    fetchTodayPlans()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const viewPlanDetail = async (row) => {
  try {
    const res = await getStudyPlanDetail(row.id)
    currentPlan.value = res.data
    planItems.value = res.data.items || []
    
    dialogVisible.value = false
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取计划详情失败:', error)
  }
}

const addPlanItem = () => {
  planForm.items.push({
    categoryId: null,
    categoryName: '',
    targetCount: 10,
    dueDate: ''
  })
}

const removePlanItem = (index) => {
  planForm.items.splice(index, 1)
}

const handleItemCategoryChange = (item) => {
  const category = categoryList.value.find(c => c.id === item.categoryId)
  if (category) {
    item.categoryName = category.name
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (planForm.items.length === 0) {
      ElMessage.warning('请至少添加一个学习目标')
      return
    }
    
    const data = {
      title: planForm.title,
      description: planForm.description,
      startDate: planForm.startDate,
      endDate: planForm.endDate,
      reminder: planForm.reminder,
      items: planForm.items.map(item => ({
        categoryId: item.categoryId,
        categoryName: item.categoryName,
        targetCount: item.targetCount,
        dueDate: item.dueDate
      }))
    }
    
    if (planForm.id) {
      await updateStudyPlan(planForm.id, data)
      ElMessage.success('更新成功')
    } else {
      await createStudyPlan(data)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchPlanList()
    fetchStats()
    fetchTodayPlans()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

onMounted(() => {
  fetchStats()
  fetchTodayPlans()
  fetchPlanList()
  fetchCategoryList()
})
</script>

<style scoped>
.study-plan-page {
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

.today-plans-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.today-plan-item {
  padding: 15px;
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: transform 0.3s;
}

.today-plan-item:hover {
  transform: translateY(-3px);
}

.today-plan-item .plan-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}

.today-plan-item .plan-progress {
  margin-bottom: 8px;
}

.today-plan-item .plan-meta {
  font-size: 13px;
  opacity: 0.9;
}

.search-form {
  margin-bottom: 20px;
}

.plan-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.plan-card {
  transition: all 0.3s;
}

.plan-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.plan-info .plan-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 5px 0;
}

.plan-info .plan-desc {
  color: #909399;
  margin: 0;
  font-size: 14px;
}

.plan-progress-section {
  margin-bottom: 15px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.progress-text {
  color: #409eff;
  font-weight: bold;
}

.plan-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #909399;
  font-size: 14px;
}

.plan-actions {
  display: flex;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.pagination {
  margin-top: 20px;
  justify-content: center;
}

.plan-items {
  margin-top: 10px;
}

.plan-item-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.plan-detail {
  padding: 10px 0;
}

.detail-progress {
  margin-top: 20px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 16px;
  font-weight: bold;
}
</style>
