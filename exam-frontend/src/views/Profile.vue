<template>
  <div class="profile-page">
    <div class="container">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="profile-card">
            <div class="avatar-section">
              <el-avatar :size="100" icon="UserFilled" />
              <h3 class="nickname">{{ userStore.user?.nickname }}</h3>
              <p class="username">@{{ userStore.user?.username }}</p>
            </div>
            <div class="stats-section">
              <div class="stat-item">
                <span class="stat-value">{{ stats.practiceCount }}</span>
                <span class="stat-label">练习次数</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ stats.correctRate }}%</span>
                <span class="stat-label">正确率</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ stats.favoriteCount }}</span>
                <span class="stat-label">收藏数</span>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="16">
          <el-card>
            <el-tabs v-model="activeTab">
              <el-tab-pane label="个人信息" name="info">
                <el-form :model="userForm" label-width="100px" class="info-form">
                  <el-form-item label="用户名">
                    <el-input v-model="userForm.username" disabled />
                  </el-form-item>
                  <el-form-item label="昵称">
                    <el-input v-model="userForm.nickname" />
                  </el-form-item>
                  <el-form-item label="邮箱">
                    <el-input v-model="userForm.email" />
                  </el-form-item>
                  <el-form-item label="手机号">
                    <el-input v-model="userForm.phone" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="updateUserInfo">保存修改</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
              <el-tab-pane label="修改密码" name="password">
                <el-form :model="passwordForm" label-width="100px" class="password-form">
                  <el-form-item label="当前密码">
                    <el-input v-model="passwordForm.oldPassword" type="password" show-password />
                  </el-form-item>
                  <el-form-item label="新密码">
                    <el-input v-model="passwordForm.newPassword" type="password" show-password />
                  </el-form-item>
                  <el-form-item label="确认密码">
                    <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="updatePassword">修改密码</el-button>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
              <el-tab-pane label="学习统计" name="stats">
                <div class="stats-content">
                  <el-row :gutter="20">
                    <el-col :span="6">
                      <div class="stats-card">
                        <el-icon :size="40" color="#FF6B35"><TrendCharts /></el-icon>
                        <div class="stat-number">{{ stats.practiceCount }}</div>
                        <div class="stat-text">练习次数</div>
                      </div>
                    </el-col>
                    <el-col :span="6">
                      <div class="stats-card">
                        <el-icon :size="40" color="#67c23a"><DataAnalysis /></el-icon>
                        <div class="stat-number">{{ stats.correctRate }}%</div>
                        <div class="stat-text">正确率</div>
                      </div>
                    </el-col>
                    <el-col :span="6">
                      <div class="stats-card">
                        <el-icon :size="40" color="#e6a23c"><StarFilled /></el-icon>
                        <div class="stat-number">{{ stats.favoriteCount }}</div>
                        <div class="stat-text">收藏题目</div>
                      </div>
                    </el-col>
                    <el-col :span="6">
                      <div class="stats-card">
                        <el-icon :size="40" color="#f56c6c"><WarningFilled /></el-icon>
                        <div class="stat-number">{{ stats.errorCount }}</div>
                        <div class="stat-text">错题数量</div>
                      </div>
                    </el-col>
                  </el-row>
                  
                  <el-row :gutter="20" style="margin-top: 20px">
                    <el-col :span="12">
                      <el-card shadow="never">
                        <template #header>
                          <span>近7天学习趋势</span>
                        </template>
                        <div ref="trendChartRef" style="height: 250px;"></div>
                      </el-card>
                    </el-col>
                    <el-col :span="12">
                      <el-card shadow="never">
                        <template #header>
                          <span>分类正确率</span>
                        </template>
                        <div ref="categoryChartRef" style="height: 250px;"></div>
                      </el-card>
                    </el-col>
                  </el-row>
                  
                  <el-row :gutter="20" style="margin-top: 20px">
                    <el-col :span="24">
                      <div class="tips-card">
                        <h4>学习建议</h4>
                        <div class="tips-content">
                          <p v-if="stats.correctRate >= 80">
                            <el-icon color="#67c23a"><SuccessFilled /></el-icon>
                            您的正确率很高，继续保持！建议挑战更多难题提升自己。
                          </p>
                          <p v-else-if="stats.correctRate >= 60">
                            <el-icon color="#e6a23c"><WarningFilled /></el-icon>
                            正确率良好，建议多复习错题本中的题目，巩固薄弱知识点。
                          </p>
                          <p v-else>
                            <el-icon color="#f56c6c"><WarningFilled /></el-icon>
                            正确率有待提高，建议先从基础题目开始练习，逐步提升难度。
                          </p>
                        </div>
                      </div>
                    </el-col>
                  </el-row>
                </div>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { TrendCharts, DataAnalysis, StarFilled, WarningFilled, SuccessFilled } from '@element-plus/icons-vue'
import { getUserById, updateUser, changePassword, getUserStats, getUserStudyTrend, getUserCategoryStats } from '../api/user'
import { useUserStore } from '../stores/user'
import * as echarts from 'echarts'

const userStore = useUserStore()
const activeTab = ref('info')
const trendChartRef = ref(null)
const categoryChartRef = ref(null)
let trendChart = null
let categoryChart = null

const stats = reactive({
  practiceCount: 0,
  correctRate: 0,
  favoriteCount: 0,
  errorCount: 0
})

const userForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const fetchUserInfo = async () => {
  try {
    const res = await getUserById(userStore.user.id)
    Object.assign(userForm, res.data)
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const fetchUserStats = async () => {
  try {
    const res = await getUserStats(userStore.user.id)
    Object.assign(stats, res.data)
  } catch (error) {
    console.error('获取用户统计失败:', error)
  }
}

const initTrendChart = async () => {
  try {
    const res = await getUserStudyTrend(userStore.user.id)
    const data = res.data
    
    if (trendChartRef.value) {
      trendChart = echarts.init(trendChartRef.value)
      trendChart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['练习次数', '正确率'], bottom: 0 },
        grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
        xAxis: { type: 'category', data: data.dates },
        yAxis: [
          { type: 'value', name: '次数', minInterval: 1 },
          { type: 'value', name: '正确率%', min: 0, max: 100 }
        ],
        series: [
          {
            name: '练习次数',
            type: 'bar',
            data: data.practiceCounts,
            itemStyle: { color: '#FF6B35' }
          },
          {
            name: '正确率',
            type: 'line',
            yAxisIndex: 1,
            data: data.correctRates,
            itemStyle: { color: '#67c23a' },
            smooth: true
          }
        ]
      })
    }
  } catch (error) {
    console.error('获取学习趋势失败:', error)
  }
}

const initCategoryChart = async () => {
  try {
    const res = await getUserCategoryStats(userStore.user.id)
    const categories = res.data.categories || []
    
    if (categoryChartRef.value) {
      categoryChart = echarts.init(categoryChartRef.value)
      
      if (categories.length === 0) {
        categoryChart.setOption({
          title: { text: '暂无数据', left: 'center', top: 'center', textStyle: { color: '#909399', fontSize: 14 } }
        })
        return
      }
      
      categoryChart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '10%', bottom: '3%', top: '3%', containLabel: true },
        xAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' } },
        yAxis: { type: 'category', data: categories.map(c => c.categoryName).reverse() },
        series: [{
          type: 'bar',
          data: categories.map(c => c.correctRate).reverse(),
          itemStyle: {
            color: (params) => {
              const value = params.value
              if (value >= 80) return '#67c23a'
              if (value >= 60) return '#e6a23c'
              return '#f56c6c'
            }
          },
          label: { show: true, position: 'right', formatter: '{c}%' }
        }]
      })
    }
  } catch (error) {
    console.error('获取分类统计失败:', error)
  }
}

const handleResize = () => {
  trendChart?.resize()
  categoryChart?.resize()
}

const updateUserInfo = async () => {
  try {
    await updateUser({
      id: userStore.user.id,
      nickname: userForm.nickname,
      email: userForm.email,
      phone: userForm.phone
    })
    userStore.setUser({ ...userStore.user, nickname: userForm.nickname })
    ElMessage.success('修改成功')
  } catch (error) {
    console.error('修改失败:', error)
  }
}

const updatePassword = async () => {
  if (!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword) {
    ElMessage.error('请填写完整的密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.error('新密码长度不能少于6位')
    return
  }
  
  try {
    await changePassword({
      userId: userStore.user.id,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '密码修改失败')
  }
}

watch(activeTab, (newVal) => {
  if (newVal === 'stats') {
    setTimeout(() => {
      initTrendChart()
      initCategoryChart()
    }, 100)
  }
})

onMounted(() => {
  fetchUserInfo()
  fetchUserStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style scoped>
.profile-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card {
  text-align: center;
}

.avatar-section {
  padding: 30px 0;
  border-bottom: 1px solid #ebeef5;
}

.nickname {
  font-size: 20px;
  margin: 15px 0 5px;
}

.username {
  color: #909399;
  font-size: 14px;
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.stat-item {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #FF6B35;
}

.stat-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-top: 5px;
}

.info-form,
.password-form {
  max-width: 400px;
  padding: 20px 0;
}

.stats-content {
  padding: 20px 0;
}

.stats-card {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 30px 20px;
  text-align: center;
}

.stats-card .stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin: 15px 0 5px;
}

.stats-card .stat-text {
  font-size: 14px;
  color: #909399;
}

.tips-card {
  background-color: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
}

.tips-card h4 {
  margin-bottom: 15px;
  color: #303133;
}

.tips-content p {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 14px;
  color: #606266;
}
</style>
