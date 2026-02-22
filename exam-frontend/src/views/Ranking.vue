<template>
  <div class="ranking-page">
    <div class="container">
      <el-card class="header-card">
        <div class="page-header">
          <h2>学习排行榜</h2>
          <p>看看你的学习成果在众多学员中的排名吧！</p>
        </div>
      </el-card>

      <el-tabs v-model="activeTab" class="rank-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="答题数量榜" name="question-count">
          <div class="rank-content">
            <div class="top-three" v-if="topThree.length > 0">
              <div class="second-place" v-if="topThree[1]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[1].avatar" icon="UserFilled" />
                  <div class="crown silver">🥈</div>
                </div>
                <div class="nickname">{{ topThree[1].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[1].totalQuestions }} 题</div>
                <div class="label">第二名</div>
              </div>
              <div class="first-place" v-if="topThree[0]">
                <div class="avatar-wrapper">
                  <el-avatar :size="80" :src="topThree[0].avatar" icon="UserFilled" />
                  <div class="crown gold">🥇</div>
                </div>
                <div class="nickname">{{ topThree[0].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[0].totalQuestions }} 题</div>
                <div class="label">第一名</div>
              </div>
              <div class="third-place" v-if="topThree[2]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[2].avatar" icon="UserFilled" />
                  <div class="crown bronze">🥉</div>
                </div>
                <div class="nickname">{{ topThree[2].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[2].totalQuestions }} 题</div>
                <div class="label">第三名</div>
              </div>
            </div>

            <el-table :data="rankList" class="rank-table" v-loading="loading">
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ row }">
                  <span class="rank-badge" :class="getRankClass(row.rank)">{{ row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column label="用户" min-width="150">
                <template #default="{ row }">
                  <div class="user-info">
                    <el-avatar :size="36" :src="row.avatar" icon="UserFilled" />
                    <span class="nickname">{{ row.nickname || '匿名用户' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="答题数量" prop="totalQuestions" width="120" align="center">
                <template #default="{ row }">
                  <span class="highlight">{{ row.totalQuestions }}</span> 题
                </template>
              </el-table-column>
              <el-table-column label="考试次数" prop="examCount" width="100" align="center" />
            </el-table>

            <div class="pagination-wrapper" v-if="total > pageSize">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="正确率榜" name="correct-rate">
          <div class="rank-content">
            <div class="top-three" v-if="topThree.length > 0">
              <div class="second-place" v-if="topThree[1]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[1].avatar" icon="UserFilled" />
                  <div class="crown silver">🥈</div>
                </div>
                <div class="nickname">{{ topThree[1].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[1].correctRate }}%</div>
                <div class="label">第二名</div>
              </div>
              <div class="first-place" v-if="topThree[0]">
                <div class="avatar-wrapper">
                  <el-avatar :size="80" :src="topThree[0].avatar" icon="UserFilled" />
                  <div class="crown gold">🥇</div>
                </div>
                <div class="nickname">{{ topThree[0].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[0].correctRate }}%</div>
                <div class="label">第一名</div>
              </div>
              <div class="third-place" v-if="topThree[2]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[2].avatar" icon="UserFilled" />
                  <div class="crown bronze">🥉</div>
                </div>
                <div class="nickname">{{ topThree[2].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[2].correctRate }}%</div>
                <div class="label">第三名</div>
              </div>
            </div>

            <el-table :data="rankList" class="rank-table" v-loading="loading">
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ row }">
                  <span class="rank-badge" :class="getRankClass(row.rank)">{{ row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column label="用户" min-width="150">
                <template #default="{ row }">
                  <div class="user-info">
                    <el-avatar :size="36" :src="row.avatar" icon="UserFilled" />
                    <span class="nickname">{{ row.nickname || '匿名用户' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="正确率" width="120" align="center">
                <template #default="{ row }">
                  <span class="highlight">{{ row.correctRate }}%</span>
                </template>
              </el-table-column>
              <el-table-column label="答题数" prop="totalQuestions" width="100" align="center" />
              <el-table-column label="考试次数" prop="examCount" width="100" align="center" />
            </el-table>

            <div class="pagination-wrapper" v-if="total > pageSize">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="学习时长榜" name="study-time">
          <div class="rank-content">
            <div class="top-three" v-if="topThree.length > 0">
              <div class="second-place" v-if="topThree[1]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[1].avatar" icon="UserFilled" />
                  <div class="crown silver">🥈</div>
                </div>
                <div class="nickname">{{ topThree[1].nickname || '匿名用户' }}</div>
                <div class="score">{{ formatTime(topThree[1].totalStudyTime) }}</div>
                <div class="label">第二名</div>
              </div>
              <div class="first-place" v-if="topThree[0]">
                <div class="avatar-wrapper">
                  <el-avatar :size="80" :src="topThree[0].avatar" icon="UserFilled" />
                  <div class="crown gold">🥇</div>
                </div>
                <div class="nickname">{{ topThree[0].nickname || '匿名用户' }}</div>
                <div class="score">{{ formatTime(topThree[0].totalStudyTime) }}</div>
                <div class="label">第一名</div>
              </div>
              <div class="third-place" v-if="topThree[2]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[2].avatar" icon="UserFilled" />
                  <div class="crown bronze">🥉</div>
                </div>
                <div class="nickname">{{ topThree[2].nickname || '匿名用户' }}</div>
                <div class="score">{{ formatTime(topThree[2].totalStudyTime) }}</div>
                <div class="label">第三名</div>
              </div>
            </div>

            <el-table :data="rankList" class="rank-table" v-loading="loading">
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ row }">
                  <span class="rank-badge" :class="getRankClass(row.rank)">{{ row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column label="用户" min-width="150">
                <template #default="{ row }">
                  <div class="user-info">
                    <el-avatar :size="36" :src="row.avatar" icon="UserFilled" />
                    <span class="nickname">{{ row.nickname || '匿名用户' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="学习时长" width="140" align="center">
                <template #default="{ row }">
                  <span class="highlight">{{ formatTime(row.totalStudyTime) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="考试次数" prop="examCount" width="100" align="center" />
            </el-table>

            <div class="pagination-wrapper" v-if="total > pageSize">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="平均分榜" name="avg-score">
          <div class="rank-content">
            <div class="top-three" v-if="topThree.length > 0">
              <div class="second-place" v-if="topThree[1]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[1].avatar" icon="UserFilled" />
                  <div class="crown silver">🥈</div>
                </div>
                <div class="nickname">{{ topThree[1].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[1].avgScore }} 分</div>
                <div class="label">第二名</div>
              </div>
              <div class="first-place" v-if="topThree[0]">
                <div class="avatar-wrapper">
                  <el-avatar :size="80" :src="topThree[0].avatar" icon="UserFilled" />
                  <div class="crown gold">🥇</div>
                </div>
                <div class="nickname">{{ topThree[0].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[0].avgScore }} 分</div>
                <div class="label">第一名</div>
              </div>
              <div class="third-place" v-if="topThree[2]">
                <div class="avatar-wrapper">
                  <el-avatar :size="60" :src="topThree[2].avatar" icon="UserFilled" />
                  <div class="crown bronze">🥉</div>
                </div>
                <div class="nickname">{{ topThree[2].nickname || '匿名用户' }}</div>
                <div class="score">{{ topThree[2].avgScore }} 分</div>
                <div class="label">第三名</div>
              </div>
            </div>

            <el-table :data="rankList" class="rank-table" v-loading="loading">
              <el-table-column label="排名" width="80" align="center">
                <template #default="{ row }">
                  <span class="rank-badge" :class="getRankClass(row.rank)">{{ row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column label="用户" min-width="150">
                <template #default="{ row }">
                  <div class="user-info">
                    <el-avatar :size="36" :src="row.avatar" icon="UserFilled" />
                    <span class="nickname">{{ row.nickname || '匿名用户' }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="平均分" width="120" align="center">
                <template #default="{ row }">
                  <span class="highlight">{{ row.avgScore }}</span> 分
                </template>
              </el-table-column>
              <el-table-column label="考试次数" prop="examCount" width="100" align="center" />
            </el-table>

            <div class="pagination-wrapper" v-if="total > pageSize">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="total"
                layout="prev, pager, next"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getQuestionCountRank, getCorrectRateRank, getStudyTimeRank, getAvgScoreRank } from '../api/rank'

const activeTab = ref('question-count')
const loading = ref(false)
const rankList = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

const topThree = computed(() => rankList.value.slice(0, 3))

const apiMap = {
  'question-count': getQuestionCountRank,
  'correct-rate': getCorrectRateRank,
  'study-time': getStudyTimeRank,
  'avg-score': getAvgScoreRank
}

const fetchRankList = async () => {
  loading.value = true
  try {
    const api = apiMap[activeTab.value]
    const res = await api({ current: currentPage.value, size: pageSize.value })
    rankList.value = res.data || []
    total.value = res.data?.length || 0
  } catch (error) {
    console.error('获取排行榜失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  currentPage.value = 1
  fetchRankList()
}

const handlePageChange = () => {
  fetchRankList()
}

const getRankClass = (rank) => {
  if (rank === 1) return 'gold'
  if (rank === 2) return 'silver'
  if (rank === 3) return 'bronze'
  return ''
}

const formatTime = (minutes) => {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) {
    return `${hours}小时${mins}分钟`
  }
  return `${mins}分钟`
}

onMounted(() => {
  fetchRankList()
})
</script>

<style scoped>
.ranking-page {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.header-card {
  margin-bottom: 20px;
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
}

.page-header {
  text-align: center;
  color: #fff;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 28px;
}

.page-header p {
  margin: 0;
  opacity: 0.9;
}

.rank-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.rank-content {
  min-height: 400px;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  padding: 30px 0 40px;
  gap: 40px;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #fff5eb 0%, #fff9e6 100%);
  border-radius: 12px;
}

.first-place,
.second-place,
.third-place {
  text-align: center;
}

.first-place {
  order: 2;
}

.second-place {
  order: 1;
}

.third-place {
  order: 3;
}

.avatar-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 10px;
}

.crown {
  position: absolute;
  top: -10px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 24px;
}

.crown.gold {
  font-size: 32px;
  top: -15px;
}

.nickname {
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 5px;
}

.score {
  font-size: 20px;
  font-weight: bold;
  color: #FF6B35;
  margin-bottom: 5px;
}

.first-place .score {
  font-size: 24px;
}

.label {
  font-size: 12px;
  color: #909399;
}

.rank-table {
  margin-top: 10px;
}

.rank-badge {
  display: inline-block;
  width: 28px;
  height: 28px;
  line-height: 28px;
  border-radius: 50%;
  text-align: center;
  font-weight: bold;
  font-size: 14px;
}

.rank-badge.gold {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: #fff;
}

.rank-badge.silver {
  background: linear-gradient(135deg, #C0C0C0 0%, #A0A0A0 100%);
  color: #fff;
}

.rank-badge.bronze {
  background: linear-gradient(135deg, #CD7F32 0%, #8B4513 100%);
  color: #fff;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.highlight {
  color: #FF6B35;
  font-weight: bold;
  font-size: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 10px 0;
}

:deep(.el-tabs__item) {
  font-size: 15px;
}

:deep(.el-tabs__item.is-active) {
  color: #FF6B35;
}

:deep(.el-tabs__active-bar) {
  background-color: #FF6B35;
}
</style>
