<template>
  <div class="history">
    <div class="page-header">
      <h2>考试记录</h2>
      <p>查看您的历次考试成绩</p>
    </div>

    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);">
              <el-icon :size="24"><Tickets /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalCount ?? 0 }}</div>
              <div class="stat-label">考试次数</div>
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
              <div class="stat-value">{{ stats.avgScore ?? 0 }}</div>
              <div class="stat-label">平均分数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="24"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.avgDuration ?? 0 }}</div>
              <div class="stat-label">平均用时(分钟)</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
              <el-icon :size="24"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.passRate ?? 0 }}%</div>
              <div class="stat-label">通过率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card v-loading="loading">
      <div class="filter-bar">
        <el-select v-model="filter.examType" placeholder="考试类型" clearable style="width: 150px" @change="fetchHistory">
          <el-option label="国考" value="national" />
          <el-option label="省考" value="provincial" />
          <el-option label="事业单位" value="public" />
        </el-select>
        <el-date-picker
          v-model="filter.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 260px"
          @change="fetchHistory"
        />
        <el-button type="primary" @click="fetchHistory">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>

      <el-table :data="historyList" style="width: 100%">
        <el-table-column prop="paper.title" label="试卷名称" min-width="200" />
        <el-table-column prop="paper.examType" label="考试类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getExamTypeTag(row.paper?.examType)" size="small">
              {{ getExamTypeName(row.paper?.examType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="成绩" width="150">
          <template #default="{ row }">
            <span :class="['score', { pass: isPassed(row) }]">
              {{ row.score }} / {{ row.totalScore }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="用时" width="100">
          <template #default="{ row }">
            {{ row.duration }}分钟
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewResult(row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="fetchHistory"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Tickets, CircleCheck, Timer, TrendCharts, Search } from '@element-plus/icons-vue'
import { getExamHistory } from '../api/exam'

const router = useRouter()
const loading = ref(false)
const historyList = ref([])

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const filter = reactive({
  examType: '',
  dateRange: null
})

const stats = computed(() => {
  const list = historyList.value
  if (list.length === 0) {
    return { totalCount: 0, avgScore: 0, avgDuration: 0, passRate: 0 }
  }
  
  const totalCount = list.length
  const avgScore = Math.round(list.reduce((sum, item) => sum + (item.score || 0), 0) / totalCount)
  const avgDuration = Math.round(list.reduce((sum, item) => sum + (item.duration || 0), 0) / totalCount)
  const passCount = list.filter(item => isPassed(item)).length
  const passRate = Math.round((passCount / totalCount) * 100)
  
  return { totalCount, avgScore, avgDuration, passRate }
})

const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await getExamHistory({
      current: pagination.current,
      size: pagination.size
    })
    historyList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取考试记录失败:', error)
  } finally {
    loading.value = false
  }
}

const viewResult = (row) => {
  router.push(`/exam/result/${row.id}`)
}

const isPassed = (row) => {
  return row.score >= row.totalScore * 0.6
}

const getExamTypeName = (type) => {
  const map = { national: '国考', provincial: '省考', public: '事业单位' }
  return map[type] || '其他'
}

const getExamTypeTag = (type) => {
  const map = { national: 'danger', provincial: 'warning', public: 'success' }
  return map[type] || 'info'
}

onMounted(() => {
  fetchHistory()
})
</script>

<style scoped>
.history {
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

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.score {
  font-weight: bold;
  color: #F56C6C;
}

.score.pass {
  color: #67C23A;
}
</style>
