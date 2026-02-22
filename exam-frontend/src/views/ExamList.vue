<template>
  <div class="exam-list">
    <div class="page-header">
      <h2>模拟考试</h2>
      <p>选择试卷开始模拟考试，检验学习成果</p>
    </div>

    <el-row :gutter="20" v-loading="loading">
      <el-col :span="8" v-for="paper in paperList" :key="paper.id">
        <el-card class="paper-card" shadow="hover">
          <div class="paper-header">
            <el-tag :type="getExamTypeTag(paper.examType)" size="small">
              {{ getExamTypeName(paper.examType) }}
            </el-tag>
            <span class="question-count">{{ paper.questionCount }}题</span>
          </div>
          <h3 class="paper-title">{{ paper.title }}</h3>
          <p class="paper-desc">{{ paper.description || '暂无描述' }}</p>
          <div class="paper-info">
            <span><el-icon><Timer /></el-icon> {{ paper.duration }}分钟</span>
            <span><el-icon><Document /></el-icon> {{ paper.totalScore }}分</span>
          </div>
          <el-button type="primary" class="start-btn" @click="startExam(paper)">
            开始考试
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && paperList.length === 0" description="暂无试卷" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, Document } from '@element-plus/icons-vue'
import { getPaperList, startExam as startExamApi } from '../api/exam'

const router = useRouter()
const loading = ref(false)
const paperList = ref([])

const fetchPaperList = async () => {
  loading.value = true
  try {
    const res = await getPaperList()
    paperList.value = res.data || []
  } catch (error) {
    console.error('获取试卷列表失败:', error)
  } finally {
    loading.value = false
  }
}

const startExam = async (paper) => {
  try {
    await ElMessageBox.confirm(
      `确定要开始《${paper.title}》考试吗？考试时长${paper.duration}分钟，开始后请认真作答。`,
      '开始考试',
      { confirmButtonText: '开始', cancelButtonText: '取消', type: 'info' }
    )
    
    const res = await startExamApi(paper.id)
    router.push(`/exam/take/${paper.id}?userPaperId=${res.data.id}`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始考试失败:', error)
    }
  }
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
  fetchPaperList()
})
</script>

<style scoped>
.exam-list {
  padding: 20px;
}

.page-header {
  margin-bottom: 30px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.paper-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s;
}

.paper-card:hover {
  transform: translateY(-5px);
}

.paper-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.question-count {
  color: #909399;
  font-size: 14px;
}

.paper-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.paper-desc {
  color: #909399;
  font-size: 14px;
  margin: 0 0 15px 0;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.paper-info {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
  color: #606266;
  font-size: 14px;
}

.paper-info span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.start-btn {
  width: 100%;
}
</style>
