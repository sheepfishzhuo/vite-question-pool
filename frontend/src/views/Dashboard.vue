<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" @click="$router.push('/questions')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.questionCount }}</div>
              <div class="stat-label">题目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" @click="$router.push('/categories')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="30"><Menu /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.categoryCount }}</div>
              <div class="stat-label">分类数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" @click="$router.push('/users')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" @click="$router.push('/exam-records')">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
              <el-icon :size="30"><Tickets /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ examStats.totalRecords }}</div>
              <div class="stat-label">考试记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>题目类型分布</span>
          </template>
          <div ref="typeChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>难度分布</span>
          </template>
          <div ref="difficultyChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>考试统计</span>
          </template>
          <div ref="examChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>最近添加的题目</span>
          </template>
          <el-table :data="recentQuestions" style="width: 100%">
            <el-table-column prop="title" label="题目" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ getTypeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="difficulty" label="难度" width="80">
              <template #default="{ row }">
                <el-rate v-model="row.difficulty" disabled />
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="添加时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/questions')">
              <el-icon><Plus /></el-icon>
              添加题目
            </el-button>
            <el-button type="success" @click="$router.push('/papers')">
              <el-icon><Notebook /></el-icon>
              创建试卷
            </el-button>
            <el-button type="warning" @click="$router.push('/categories')">
              <el-icon><Menu /></el-icon>
              管理分类
            </el-button>
            <el-button type="info" @click="$router.push('/exam-records')">
              <el-icon><Tickets /></el-icon>
              考试记录
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Document, Menu, User, Tickets, Plus, Notebook } from '@element-plus/icons-vue'
import { getQuestionPage } from '../api/question'
import { getStats, getExamRecordsStats } from '../api/admin'
import * as echarts from 'echarts'

const typeChartRef = ref(null)
const difficultyChartRef = ref(null)
const examChartRef = ref(null)
let typeChart = null
let difficultyChart = null
let examChart = null

const stats = ref({
  questionCount: 0,
  categoryCount: 0,
  userCount: 0,
  examCount: 0
})

const examStats = ref({
  totalRecords: 0,
  completedRecords: 0,
  avgScore: 0,
  avgDuration: 0,
  passRate: 0
})

const recentQuestions = ref([])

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

const initCharts = (typeStats, difficultyStats, examStatsData) => {
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: '5%', left: 'center' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: typeStats
      }]
    })
  }

  if (difficultyChartRef.value) {
    difficultyChart = echarts.init(difficultyChartRef.value)
    difficultyChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['简单', '中等', '困难'] },
      yAxis: { type: 'value' },
      series: [{
        data: difficultyStats,
        type: 'bar',
        barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#FF6B35' },
            { offset: 0.5, color: '#F7C531' },
            { offset: 1, color: '#F7C531' }
          ])
        }
      }]
    })
  }

  if (examChartRef.value) {
    examChart = echarts.init(examChartRef.value)
    examChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: ['考试次数', '平均分', '平均用时', '通过率'] },
      yAxis: { type: 'value' },
      series: [{
        data: [
          examStatsData.totalRecords || 0,
          examStatsData.avgScore || 0,
          examStatsData.avgDuration || 0,
          examStatsData.passRate || 0
        ],
        type: 'bar',
        barWidth: '50%',
        itemStyle: {
          color: (params) => {
            const colors = [
              '#FF6B35',
              '#11998e',
              '#4facfe',
              '#fa709a'
            ]
            return colors[params.dataIndex]
          }
        },
        label: { show: true, position: 'top' }
      }]
    })
  }
}

const handleResize = () => {
  typeChart?.resize()
  difficultyChart?.resize()
  examChart?.resize()
}

onMounted(async () => {
  try {
    const [questionRes, statsRes, examStatsRes] = await Promise.all([
      getQuestionPage({ current: 1, size: 5 }),
      getStats(),
      getExamRecordsStats()
    ])
    recentQuestions.value = questionRes.data.records || []
    stats.value = {
      questionCount: statsRes.data.questionCount || 0,
      categoryCount: statsRes.data.categoryCount || 0,
      userCount: statsRes.data.userCount || 0,
      examCount: statsRes.data.examCount || 0
    }
    
    examStats.value = examStatsRes.data || {}

    const typeStats = [
      { value: statsRes.data.singleChoiceCount || 0, name: '单选题' },
      { value: statsRes.data.multiChoiceCount || 0, name: '多选题' },
      { value: statsRes.data.trueFalseCount || 0, name: '判断题' },
      { value: statsRes.data.essayCount || 0, name: '简答题' },
      { value: statsRes.data.fillBlankCount || 0, name: '填空题' }
    ].filter(item => item.value > 0)

    const difficultyStats = [
      statsRes.data.easyCount || 0,
      statsRes.data.mediumCount || 0,
      statsRes.data.hardCount || 0
    ]

    initCharts(typeStats, difficultyStats, examStats.value)
    window.addEventListener('resize', handleResize)
  } catch (error) {
    console.error('获取数据失败:', error)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  difficultyChart?.dispose()
  examChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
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
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.quick-actions .el-button {
  width: 100%;
  justify-content: flex-start;
}
</style>
