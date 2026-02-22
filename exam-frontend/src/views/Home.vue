<template>
  <div class="home">
    <div class="hero">
      <div class="hero-content">
        <h1>智题库</h1>
        <p>海量真题，智能练习，助您成功上岸</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="startPractice">
            开始练习
          </el-button>
          <el-button size="large" @click="$router.push('/questions')">
            浏览题库
          </el-button>
        </div>
      </div>
    </div>

    <div class="user-dashboard">
      <div class="container">
        <h2 class="section-title">我的学习概览</h2>
        
        <div class="login-overlay" v-if="!userStore.isLoggedIn">
          <div class="overlay-content">
            <div class="overlay-icon-wrapper">
              <el-icon :size="56"><User /></el-icon>
            </div>
            <h3 class="overlay-title">解锁您的学习数据</h3>
            <p class="overlay-desc">登录后即可查看学习进度、错题记录、考试统计等个性化内容</p>
            <div class="overlay-features">
              <div class="feature-tag"><el-icon><TrendCharts /></el-icon> 学习趋势</div>
              <div class="feature-tag"><el-icon><Document /></el-icon> 练习记录</div>
              <div class="feature-tag"><el-icon><Collection /></el-icon> 错题本</div>
            </div>
            <el-button type="primary" size="large" @click="$router.push('/login')">
              <el-icon style="margin-right: 6px;"><User /></el-icon>
              立即登录
            </el-button>
            <p class="overlay-tip">还没有账号？<router-link to="/register">立即注册</router-link></p>
          </div>
        </div>
        
        <div class="dashboard-content" :class="{ 'blurred': !userStore.isLoggedIn }">
          <el-row :gutter="20" style="margin-bottom: 20px;">
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
                    <el-icon :size="24"><Document /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ userStats.totalQuestions }}</div>
                    <div class="stat-label">已练习题目</div>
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
                    <div class="stat-value">{{ userStats.correctRate }}%</div>
                    <div class="stat-label">正确率</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card" shadow="hover">
                <div class="stat-content">
                  <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #FF8E53 100%);">
                    <el-icon :size="24"><Timer /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ userStats.totalDuration }}</div>
                    <div class="stat-label">学习时长(分钟)</div>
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
                    <div class="stat-value">{{ userStats.examCount }}</div>
                    <div class="stat-label">考试次数</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>学习趋势</span>
                  </div>
                </template>
                <div v-if="trendData && trendData.counts && trendData.counts.some(c => c > 0)" ref="trendChartRef" style="height: 250px;"></div>
                <el-empty v-else description="暂无学习数据" :image-size="60" />
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>分类正确率</span>
                  </div>
                </template>
                <div v-if="categoryData && categoryData.rates && categoryData.rates.some(r => r > 0)" ref="categoryChartRef" style="height: 250px;"></div>
                <el-empty v-else description="暂无分类数据" :image-size="60" />
              </el-card>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="12">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>今日学习计划</span>
                    <el-button type="primary" link @click="$router.push('/study-plan')">查看全部</el-button>
                  </div>
                </template>
                <div v-if="todayPlans.length > 0">
                  <div v-for="plan in todayPlans" :key="plan.id" class="plan-item">
                    <div class="plan-info">
                      <span class="plan-title">{{ plan.title }}</span>
                      <span class="plan-progress-text">{{ plan.completedQuestions || 0 }}/{{ plan.targetQuestions }}题</span>
                    </div>
                    <el-progress :percentage="plan.progress" :stroke-width="8" />
                  </div>
                </div>
                <el-empty v-else description="暂无今日学习计划" :image-size="60" />
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card>
                <template #header>
                  <div class="card-header">
                    <span>最近考试记录</span>
                    <el-button type="primary" link @click="$router.push('/history')">查看全部</el-button>
                  </div>
                </template>
                <div v-if="recentExams.length > 0">
                  <div v-for="exam in recentExams" :key="exam.id" class="exam-item" @click="$router.push(`/exam/result/${exam.id}`)">
                    <div class="exam-info">
                      <span class="exam-title">{{ exam.paper?.title || '模拟考试' }}</span>
                      <span class="exam-time">{{ exam.submitTime }}</span>
                    </div>
                    <div class="exam-score" :class="{ pass: exam.score >= exam.totalScore * 0.6 }">
                      {{ exam.score }}/{{ exam.totalScore }}
                    </div>
                  </div>
                </div>
                <el-empty v-else description="暂无考试记录" :image-size="60" />
              </el-card>
            </el-col>
          </el-row>

          <el-card style="margin-top: 20px;">
            <template #header>
              <div class="card-header">
                <span>快捷入口</span>
              </div>
            </template>
            <el-row :gutter="20">
              <el-col :span="4" v-for="entry in quickEntries" :key="entry.path">
                <div class="quick-entry" @click="$router.push(entry.path)">
                  <div class="entry-icon" :style="{ background: entry.color }">
                    <el-icon :size="28"><component :is="entry.icon" /></el-icon>
                  </div>
                  <span class="entry-name">{{ entry.name }}</span>
                </div>
              </el-col>
            </el-row>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Edit, Collection, CircleCheck, Timer, TrendCharts, Calendar, Star, Notebook, User } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getUserStats, getUserStudyTrend, getUserCategoryStats } from '../api/user'
import { getTodayPlans } from '../api/studyPlan'
import { getExamHistory } from '../api/exam'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const trendChartRef = ref(null)
const categoryChartRef = ref(null)
let trendChart = null
let categoryChart = null

const trendData = ref(null)
const categoryData = ref(null)

const userStats = ref({
  totalQuestions: 0,
  correctRate: 0,
  totalDuration: 0,
  examCount: 0
})

const todayPlans = ref([])
const recentExams = ref([])

const quickEntries = [
  { name: '题库浏览', path: '/questions', icon: 'Document', color: 'linear-gradient(135deg, #FF6B35 0%, #F7C531 100%)' },
  { name: '在线练习', path: '/practice', icon: 'Edit', color: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)' },
  { name: '模拟考试', path: '/exam', icon: 'Notebook', color: 'linear-gradient(135deg, #FF8E53 0%, #FE6B8B 100%)' },
  { name: '学习计划', path: '/study-plan', icon: 'Calendar', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { name: '错题本', path: '/error-book', icon: 'Collection', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
  { name: '我的收藏', path: '/favorites', icon: 'Star', color: 'linear-gradient(135deg, #F7C531 0%, #FFE066 100%)' }
]

const startPractice = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  router.push('/practice')
}

const initTrendChart = (data) => {
  if (!trendChartRef.value) return
  
  if (trendChart) {
    trendChart.dispose()
  }
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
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
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '练习题数',
        type: 'line',
        smooth: true,
        data: data.counts || [],
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 53, 0.5)' },
            { offset: 1, color: 'rgba(255, 107, 53, 0.1)' }
          ])
        },
        lineStyle: {
          color: '#FF6B35'
        },
        itemStyle: {
          color: '#FF6B35'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

const initCategoryChart = (data) => {
  if (!categoryChartRef.value) return
  
  if (categoryChart) {
    categoryChart.dispose()
  }
  
  categoryChart = echarts.init(categoryChartRef.value)
  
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
      data: data.categories || [],
      axisLabel: {
        interval: 0,
        rotate: 30
      }
    },
    yAxis: {
      type: 'value',
      max: 100
    },
    series: [
      {
        name: '正确率',
        type: 'bar',
        data: data.rates || [],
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

const fetchUserData = async () => {
  if (!userStore.user) return
  
  try {
    const [statsRes, trendRes, categoryRes, plansRes, examsRes] = await Promise.all([
      getUserStats(userStore.user.id),
      getUserStudyTrend(userStore.user.id),
      getUserCategoryStats(userStore.user.id),
      getTodayPlans(),
      getExamHistory({ current: 1, size: 5 })
    ])
    
    userStats.value = {
      totalQuestions: statsRes.data.totalQuestions || 0,
      correctRate: statsRes.data.correctRate || 0,
      totalDuration: statsRes.data.totalDuration || 0,
      examCount: statsRes.data.examCount || 0
    }
    
    todayPlans.value = plansRes.data || []
    recentExams.value = examsRes.data.records || []
    
    trendData.value = trendRes.data
    categoryData.value = categoryRes.data
    
    await nextTick()
    
    if (trendRes.data && trendRes.data.counts && trendRes.data.counts.some(c => c > 0)) {
      initTrendChart(trendRes.data)
    }
    
    if (categoryRes.data && categoryRes.data.rates && categoryRes.data.rates.some(r => r > 0)) {
      initCategoryChart(categoryRes.data)
    }
  } catch (error) {
    console.error('获取用户数据失败:', error)
  }
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    fetchUserData()
  }
})

watch(() => userStore.isLoggedIn, (newVal) => {
  if (newVal) {
    fetchUserData()
  }
})
</script>

<style scoped>
.home {
  min-height: 100%;
}

.hero {
  background: linear-gradient(135deg, rgba(255, 107, 53, 0.85) 0%, rgba(247, 197, 49, 0.85) 100%), 
              url('https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=1920&q=80');
  background-size: cover;
  background-position: center;
  padding: 80px 20px;
  text-align: center;
  color: #fff;
}

.hero-content h1 {
  font-size: 42px;
  margin-bottom: 20px;
}

.hero-content p {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 40px;
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 28px;
  margin-bottom: 40px;
  color: #303133;
}

.user-dashboard {
  position: relative;
  padding: 40px 0;
  background-color: #f5f7fa;
}

.user-dashboard .section-title {
  text-align: left;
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.plan-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
}

.plan-item:last-child {
  border-bottom: none;
}

.plan-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.plan-title {
  font-weight: 500;
  color: #303133;
}

.plan-progress-text {
  color: #909399;
  font-size: 13px;
}

.exam-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}

.exam-item:last-child {
  border-bottom: none;
}

.exam-item:hover {
  background-color: #f5f7fa;
}

.exam-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.exam-title {
  font-weight: 500;
  color: #303133;
}

.exam-time {
  font-size: 12px;
  color: #909399;
}

.exam-score {
  font-weight: bold;
  color: #F56C6C;
}

.exam-score.pass {
  color: #67C23A;
}

.quick-entry {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.quick-entry:hover {
  background-color: #f5f7fa;
  transform: translateY(-3px);
}

.entry-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 10px;
}

.entry-name {
  font-size: 14px;
  color: #606266;
}

.login-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(12px);
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
}

.overlay-content {
  text-align: center;
  color: #303133;
  padding: 40px;
  max-width: 520px;
}

.overlay-icon-wrapper {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  animation: pulse 2s infinite;
  color: #fff;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(255, 107, 53, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 20px rgba(255, 107, 53, 0);
  }
}

.overlay-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #303133;
}

.overlay-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 24px;
  line-height: 1.6;
}

.overlay-features {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 28px;
}

.feature-tag {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.8);
  padding: 10px 20px;
  border-radius: 24px;
  font-size: 14px;
  color: #FF6B35;
  border: 1px solid rgba(255, 107, 53, 0.3);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.overlay-content .el-button {
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
  color: #fff;
  border: none;
  font-weight: 500;
  padding: 12px 32px;
  height: auto;
}

.overlay-content .el-button:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 107, 53, 0.3);
}

.overlay-tip {
  margin-top: 20px;
  font-size: 13px;
  color: #909399;
}

.overlay-tip a {
  color: #FF6B35;
  text-decoration: underline;
  font-weight: 500;
}

.dashboard-content {
  transition: filter 0.3s ease;
}

.dashboard-content.blurred {
  filter: blur(4px);
  pointer-events: none;
  user-select: none;
}
</style>
