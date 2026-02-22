<template>
  <div class="study-report">
    <div class="page-header">
      <h2>学习报告</h2>
      <p>全面分析您的学习情况，提供个性化学习建议</p>
    </div>

    <div v-if="!userStore.isLoggedIn" class="not-logged-in">
      <el-empty description="请先登录查看学习报告" :image-size="150">
        <el-button type="primary" @click="$router.push('/login')">去登录</el-button>
      </el-empty>
    </div>

    <div v-else>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
              <el-icon :size="24"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalStudyTime ?? 0 }}</div>
              <div class="stat-label">累计学习(小时)</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalQuestions ?? 0 }}</div>
              <div class="stat-label">累计做题</div>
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
              <div class="stat-value">{{ stats.avgCorrectRate ?? 0 }}%</div>
              <div class="stat-label">平均正确率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
              <el-icon :size="24"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studyDays ?? 0 }}</div>
              <div class="stat-label">学习天数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>学习趋势</span>
              <el-radio-group v-model="trendRange" size="small" @change="fetchTrendData">
                <el-radio-button label="week">近7天</el-radio-button>
                <el-radio-button label="month">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div v-if="trendData.length > 0 && trendData.some(d => d.questionCount > 0)" ref="trendChartRef" style="height: 350px;"></div>
          <el-empty v-else description="暂无学习数据，快去答题吧！" :image-size="100">
            <el-button type="primary" @click="$router.push('/exam')">去考试</el-button>
          </el-empty>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>题型掌握情况</span>
          </template>
          <div v-if="typeData.length > 0 && typeData.some(d => d.total > 0)" ref="typeChartRef" style="height: 350px;"></div>
          <el-empty v-else description="暂无题型数据" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>科目正确率排行</span>
          </template>
          <div v-if="categoryData.length > 0 && categoryData.some(d => d.total > 0)" ref="subjectChartRef" style="height: 300px;"></div>
          <el-empty v-else description="暂无分类数据" :image-size="80" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>每日学习时段分布</span>
          </template>
          <div v-if="timeDistribution.length > 0 && timeDistribution.some(t => t.value > 0)" ref="timeChartRef" style="height: 300px;"></div>
          <el-empty v-else description="暂无学习时段数据" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>薄弱知识点 TOP 5</span>
          </template>
          <div class="weak-points">
            <div v-for="(item, index) in weakPoints" :key="index" class="weak-item">
              <div class="weak-rank">{{ index + 1 }}</div>
              <div class="weak-info">
                <div class="weak-name">{{ item.name }}</div>
                <div class="weak-progress">
                  <el-progress 
                    :percentage="item.correctRate" 
                    :color="getProgressColor(item.correctRate)"
                    :stroke-width="10"
                  />
                </div>
              </div>
              <el-button type="primary" size="small" link @click="practiceWeak(item)">去练习</el-button>
            </div>
            <el-empty v-if="weakPoints.length === 0" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>学习建议</span>
          </template>
          <div class="suggestions">
            <div v-for="(suggestion, index) in suggestions" :key="index" class="suggestion-item">
              <el-icon :size="20" :color="suggestion.color">
                <component :is="suggestion.icon" />
              </el-icon>
              <div class="suggestion-content">
                <div class="suggestion-title">{{ suggestion.title }}</div>
                <div class="suggestion-desc">{{ suggestion.desc }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>学习记录详情</span>
          <el-button type="primary" size="small" @click="exportReport">
            <el-icon><Download /></el-icon>
            导出报告
          </el-button>
        </div>
      </template>
      <el-table :data="studyRecords" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="type" label="学习类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'exam' ? 'danger' : 'primary'" size="small">
              {{ row.type === 'exam' ? '考试' : '练习' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="subject" label="科目" width="120" />
        <el-table-column prop="questionCount" label="做题数" width="80" />
        <el-table-column prop="correctCount" label="正确数" width="80" />
        <el-table-column prop="correctRate" label="正确率" width="100">
          <template #default="{ row }">
            <span :style="{ color: getProgressColor(row.correctRate) }">{{ row.correctRate }}%</span>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="用时" width="80">
          <template #default="{ row }">
            {{ row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
    </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Timer, Document, TrendCharts, Calendar, Download, WarningFilled, SuccessFilled, StarFilled, Clock } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useUserStore } from '../stores/user'
import { getStudyReport, getTimeDistribution } from '../api/studyReport'

const router = useRouter()
const userStore = useUserStore()

const trendChartRef = ref(null)
const typeChartRef = ref(null)
const subjectChartRef = ref(null)
const timeChartRef = ref(null)
let trendChart = null
let typeChart = null
let subjectChart = null
let timeChart = null

const trendRange = ref('week')

const stats = reactive({
  totalStudyTime: 0,
  totalQuestions: 0,
  avgCorrectRate: 0,
  studyDays: 0
})

const weakPoints = ref([])
const suggestions = ref([])
const studyRecords = ref([])
const trendData = ref([])
const typeData = ref([])
const categoryData = ref([])
const timeDistribution = ref([])

const getProgressColor = (rate) => {
  if (rate >= 80) return '#67c23a'
  if (rate >= 60) return '#e6a23c'
  return '#f56c6c'
}

const fetchReportData = async () => {
  try {
    const res = await getStudyReport({ range: trendRange.value })
    const data = res.data
    
    stats.totalStudyTime = data.totalStudyTime ?? 0
    stats.totalQuestions = data.totalQuestions ?? 0
    stats.avgCorrectRate = data.avgCorrectRate ?? 0
    stats.studyDays = data.studyDays ?? 0
    
    trendData.value = data.trendData || []
    typeData.value = data.typeData || []
    categoryData.value = data.categoryData || []
    weakPoints.value = (data.weakPoints || []).map(item => ({
      name: item.categoryName,
      correctRate: Math.round(item.correctRate || 0),
      categoryId: item.categoryId
    }))
    
    initTrendChart()
    initTypeChart()
    initSubjectChart()
    generateSuggestions()
  } catch (error) {
    console.error('获取学习报告失败:', error)
  }
}

const fetchTimeDistribution = async () => {
  try {
    const res = await getTimeDistribution()
    timeDistribution.value = res.data || []
    initTimeChart()
  } catch (error) {
    console.error('获取时间分布失败:', error)
  }
}

const generateSuggestions = () => {
  const list = []
  
  if (weakPoints.value.length > 0 && weakPoints.value[0].correctRate < 60) {
    list.push({
      icon: 'WarningFilled',
      color: '#f56c6c',
      title: `加强${weakPoints.value[0].name}练习`,
      desc: '该模块正确率较低，建议多做基础题目巩固知识点'
    })
  }
  
  list.push({
    icon: 'Clock',
    color: '#e6a23c',
    title: '保持每日学习习惯',
    desc: `您已学习${stats.studyDays}天，继续保持！建议每天学习1-2小时`
  })
  
  list.push({
    icon: 'StarFilled',
    color: '#FF6B35',
    title: '重点复习错题',
    desc: '建议每周回顾一次错题本，巩固薄弱知识点'
  })
  
  if (stats.avgCorrectRate >= 70) {
    list.push({
      icon: 'SuccessFilled',
      color: '#67c23a',
      title: '学习表现优秀',
      desc: `平均正确率${stats.avgCorrectRate}%，继续保持学习状态`
    })
  }
  
  suggestions.value = list
}

const fetchStudyRecords = () => {
  studyRecords.value = []
}

const fetchTrendData = async () => {
  await fetchReportData()
}

const initTrendChart = () => {
  if (trendChartRef.value && trendData.value.length > 0) {
    if (!trendChart) {
      trendChart = echarts.init(trendChartRef.value)
    }
    
    const dates = trendData.value.map(d => d.date)
    const practiceCounts = trendData.value.map(d => d.questionCount || 0)
    const correctRates = trendData.value.map(d => d.correctRate || 0)
    
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['做题数', '正确率'], bottom: 0 },
      grid: { left: '3%', right: '4%', bottom: '12%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: dates, axisLabel: { rotate: 45 } },
      yAxis: [
        { type: 'value', name: '做题数', minInterval: 1 },
        { type: 'value', name: '正确率%', min: 0, max: 100 }
      ],
      series: [
        {
          name: '做题数',
          type: 'bar',
          data: practiceCounts,
          itemStyle: { 
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#FF6B35' },
              { offset: 1, color: '#F7C531' }
            ])
          }
        },
        {
          name: '正确率',
          type: 'line',
          yAxisIndex: 1,
          data: correctRates,
          itemStyle: { color: '#11998e' },
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(17, 153, 142, 0.3)' },
              { offset: 1, color: 'rgba(17, 153, 142, 0.05)' }
            ])
          }
        }
      ]
    })
  }
}

const initTypeChart = () => {
  if (typeChartRef.value && typeData.value.length > 0) {
    if (!typeChart) {
      typeChart = echarts.init(typeChartRef.value)
    }
    
    const colors = ['#FF6B35', '#11998e', '#4facfe', '#fa709a', '#a855f7']
    const data = typeData.value.map((item, index) => ({
      value: Math.round(item.correctRate || 0),
      name: item.typeName,
      itemStyle: { color: colors[index % colors.length] }
    }))
    
    typeChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}%' },
      series: [{
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{c}%' },
        data: data
      }]
    })
  }
}

const initSubjectChart = () => {
  if (subjectChartRef.value && categoryData.value.length > 0) {
    if (!subjectChart) {
      subjectChart = echarts.init(subjectChartRef.value)
    }
    
    const sortedData = [...categoryData.value].sort((a, b) => a.correctRate - b.correctRate)
    const categories = sortedData.map(d => d.categoryName)
    const rates = sortedData.map(d => Math.round(d.correctRate || 0))
    
    subjectChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '10%', bottom: '3%', top: '3%', containLabel: true },
      xAxis: { type: 'value', min: 0, max: 100, axisLabel: { formatter: '{value}%' } },
      yAxis: { type: 'category', data: categories },
      series: [{
        type: 'bar',
        data: rates,
        itemStyle: {
          color: (params) => {
            const rate = params.value
            if (rate >= 80) return '#67c23a'
            if (rate >= 60) return '#e6a23c'
            return '#f56c6c'
          }
        },
        label: { show: true, position: 'right', formatter: '{c}%' }
      }]
    })
  }
}

const initTimeChart = () => {
  if (timeChartRef.value && timeDistribution.value.length > 0) {
    if (!timeChart) {
      timeChart = echarts.init(timeChartRef.value)
    }
    
    const colors = ['#FF6B35', '#F7C531', '#11998e', '#4facfe', '#fa709a']
    const data = timeDistribution.value.map((item, index) => ({
      ...item,
      itemStyle: { color: colors[index % colors.length] }
    }))
    
    timeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '60%'],
        center: ['50%', '50%'],
        data: data,
        label: { formatter: '{b}\n{d}%' }
      }]
    })
  }
}

const practiceWeak = (item) => {
  router.push({
    path: '/questions',
    query: { categoryId: item.categoryId }
  })
}

const exportReport = () => {
  ElMessage.success('报告导出功能开发中...')
}

const handleResize = () => {
  trendChart?.resize()
  typeChart?.resize()
  subjectChart?.resize()
  timeChart?.resize()
}

onMounted(async () => {
  if (!userStore.isLoggedIn) {
    return
  }
  try {
    await Promise.all([
      fetchReportData(),
      fetchTimeDistribution(),
      fetchStudyRecords()
    ])
  } catch (error) {
    console.error('加载数据失败:', error)
  }
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  typeChart?.dispose()
  subjectChart?.dispose()
  timeChart?.dispose()
})
</script>

<style scoped>
.study-report {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.not-logged-in {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  background: #fff;
  border-radius: 8px;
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
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.weak-points {
  padding: 10px 0;
}

.weak-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.weak-item:last-child {
  border-bottom: none;
}

.weak-rank {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  margin-right: 15px;
}

.weak-info {
  flex: 1;
}

.weak-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 5px;
}

.weak-progress {
  width: 100%;
}

.suggestions {
  padding: 10px 0;
}

.suggestion-item {
  display: flex;
  align-items: flex-start;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-content {
  flex: 1;
  margin-left: 12px;
}

.suggestion-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.suggestion-desc {
  font-size: 13px;
  color: #909399;
}
</style>
