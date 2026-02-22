<template>
  <div class="users">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索用户名/昵称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="选择角色" clearable style="width: 150px">
            <el-option label="管理员" value="admin" />
            <el-option label="普通用户" value="user" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="userList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="role" label="角色">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
              {{ row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" />
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewStats(row)">
              学习统计
            </el-button>
            <el-button 
              v-if="row.role !== 'admin'"
              :type="row.status === 1 ? 'warning' : 'success'" 
              link 
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button 
              v-if="row.role !== 'admin'"
              type="danger" 
              link 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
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

    <el-dialog v-model="statsDialogVisible" :title="`${currentUser?.nickname || currentUser?.username} 的学习统计`" width="900px">
      <div v-loading="statsLoading">
        <el-row :gutter="20" style="margin-bottom: 20px;">
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                  <el-icon :size="24"><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ studyStats.practiceCount }}</div>
                  <div class="stat-label">练习次数</div>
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
                  <div class="stat-value">{{ studyStats.correctRate }}%</div>
                  <div class="stat-label">正确率</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                  <el-icon :size="24"><Star /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ studyStats.favoriteCount }}</div>
                  <div class="stat-label">收藏题目</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                  <el-icon :size="24"><Collection /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ studyStats.errorCount }}</div>
                  <div class="stat-label">错题数量</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>学习趋势（近7天）</span>
              </template>
              <div ref="trendChartRef" style="height: 250px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>分类正确率</span>
              </template>
              <div ref="categoryChartRef" style="height: 250px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, CircleCheck, Star, Collection } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getUserList, updateUserStatus, deleteUser, getUserStudyStats, getUserStudyTrend, getUserCategoryStats } from '../api/admin'

const loading = ref(false)
const userList = ref([])
const statsDialogVisible = ref(false)
const statsLoading = ref(false)
const currentUser = ref(null)
const trendChartRef = ref(null)
const categoryChartRef = ref(null)
let trendChart = null
let categoryChart = null

const searchForm = reactive({
  keyword: '',
  role: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const studyStats = ref({
  practiceCount: 0,
  correctRate: 0,
  favoriteCount: 0,
  errorCount: 0
})

const fetchUserList = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    userList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchUserList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', role: '', status: null })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchUserList()
}

const handleCurrentChange = () => {
  fetchUserList()
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'
  
  try {
    await ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', { type: 'warning' })
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(`${action}成功`)
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？此操作不可恢复！', '警告', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUserList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleViewStats = async (row) => {
  currentUser.value = row
  statsDialogVisible.value = true
  statsLoading.value = true
  
  try {
    const [statsRes, trendRes, categoryRes] = await Promise.all([
      getUserStudyStats(row.id),
      getUserStudyTrend(row.id),
      getUserCategoryStats(row.id)
    ])
    
    studyStats.value = {
      practiceCount: statsRes.data.practiceCount || 0,
      correctRate: statsRes.data.correctRate || 0,
      favoriteCount: statsRes.data.favoriteCount || 0,
      errorCount: statsRes.data.errorCount || 0
    }
    
    await nextTick()
    
    initTrendChart(trendRes.data)
    initCategoryChart(categoryRes.data)
  } catch (error) {
    console.error('获取学习统计失败:', error)
    ElMessage.error('获取学习统计失败')
  } finally {
    statsLoading.value = false
  }
}

const initTrendChart = (data) => {
  if (!trendChartRef.value || !data) return
  
  if (trendChart) {
    trendChart.dispose()
  }
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['练习次数', '正确率']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.dates || []
    },
    yAxis: [
      {
        type: 'value',
        name: '练习次数',
        position: 'left'
      },
      {
        type: 'value',
        name: '正确率(%)',
        position: 'right',
        max: 100
      }
    ],
    series: [
      {
        name: '练习次数',
        type: 'bar',
        data: data.practiceCounts || [],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        }
      },
      {
        name: '正确率',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        data: data.correctRates || [],
        lineStyle: {
          color: '#11998e'
        },
        itemStyle: {
          color: '#11998e'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

const initCategoryChart = (data) => {
  if (!categoryChartRef.value || !data) return
  
  if (categoryChart) {
    categoryChart.dispose()
  }
  
  categoryChart = echarts.init(categoryChartRef.value)
  
  const categories = (data.categories || []).slice(0, 8)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories.map(c => c.categoryName),
      axisLabel: {
        interval: 0,
        rotate: 30,
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      max: 100,
      name: '正确率(%)'
    },
    series: [
      {
        name: '正确率',
        type: 'bar',
        data: categories.map(c => c.correctRate),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#11998e' },
            { offset: 1, color: '#38ef7d' }
          ])
        }
      }
    ]
  }
  
  categoryChart.setOption(option)
}

onMounted(() => {
  fetchUserList()
})
</script>

<style scoped>
.users {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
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
</style>
