<template>
  <div class="announcements">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            发布公告
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索标题/内容" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="选择类型" clearable style="width: 150px">
            <el-option label="系统公告" :value="1" />
            <el-option label="考试通知" :value="2" />
            <el-option label="更新日志" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="未发布" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="announcementList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isTop === 1" type="danger">置顶</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="creatorName" label="发布人" width="120" />
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 0"
              type="success" 
              link 
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button 
              v-else
              type="info" 
              link 
              @click="handleUnpublish(row)"
            >
              取消发布
            </el-button>
            <el-button 
              :type="row.isTop === 1 ? 'warning' : 'danger'" 
              link 
              @click="handleTop(row)"
            >
              {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close>
      <el-form :model="announcementForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="announcementForm.type" placeholder="选择类型" style="width: 100%" :teleported="false">
            <el-option label="系统公告" :value="1" />
            <el-option label="考试通知" :value="2" />
            <el-option label="更新日志" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="announcementForm.content" type="textarea" :rows="8" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewDialogVisible" title="公告详情" width="700px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="标题">{{ viewAnnouncement.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getTypeName(viewAnnouncement.type) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewAnnouncement.status === 1 ? 'success' : 'info'">
            {{ viewAnnouncement.status === 1 ? '已发布' : '未发布' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布人">{{ viewAnnouncement.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ viewAnnouncement.publishTime }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div style="white-space: pre-wrap;">{{ viewAnnouncement.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { 
  getAnnouncementPage, 
  getAnnouncementById, 
  createAnnouncement, 
  updateAnnouncement, 
  deleteAnnouncement,
  publishAnnouncement,
  unpublishAnnouncement,
  setTopAnnouncement
} from '../api/announcement'

const loading = ref(false)
const announcementList = ref([])
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('发布公告')
const formRef = ref(null)
const isEdit = ref(false)

const searchForm = reactive({
  keyword: '',
  type: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const announcementForm = reactive({
  id: null,
  title: '',
  content: '',
  type: 1
})

const viewAnnouncement = ref({})

const rules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

const fetchAnnouncementList = async () => {
  loading.value = true
  try {
    const res = await getAnnouncementPage({
      current: pagination.current,
      size: pagination.size,
      ...searchForm
    })
    announcementList.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取公告列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchAnnouncementList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', type: null, status: null })
  handleSearch()
}

const handleSizeChange = () => {
  pagination.current = 1
  fetchAnnouncementList()
}

const handleCurrentChange = () => {
  fetchAnnouncementList()
}

const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '发布公告'
  Object.assign(announcementForm, {
    id: null,
    title: '',
    content: '',
    type: 1
  })
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑公告'
  
  const res = await getAnnouncementById(row.id)
  Object.assign(announcementForm, {
    id: res.data.id,
    title: res.data.title,
    content: res.data.content,
    type: res.data.type
  })
  
  dialogVisible.value = true
}

const handleView = async (row) => {
  const res = await getAnnouncementById(row.id)
  viewAnnouncement.value = res.data
  viewDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
    await deleteAnnouncement(row.id)
    ElMessage.success('删除成功')
    fetchAnnouncementList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handlePublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布该公告吗？', '提示', { type: 'info' })
    await publishAnnouncement(row.id)
    ElMessage.success('发布成功')
    fetchAnnouncementList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布失败:', error)
    }
  }
}

const handleUnpublish = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消发布该公告吗？', '提示', { type: 'warning' })
    await unpublishAnnouncement(row.id)
    ElMessage.success('取消发布成功')
    fetchAnnouncementList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleTop = async (row) => {
  const newTop = row.isTop === 1 ? 0 : 1
  const action = newTop === 1 ? '置顶' : '取消置顶'
  
  try {
    await setTopAnnouncement(row.id, newTop)
    ElMessage.success(`${action}成功`)
    fetchAnnouncementList()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    if (isEdit.value) {
      await updateAnnouncement(announcementForm)
      ElMessage.success('更新成功')
    } else {
      await createAnnouncement(announcementForm)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchAnnouncementList()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

const getTypeName = (type) => {
  const map = { 1: '系统公告', 2: '考试通知', 3: '更新日志' }
  return map[type] || '未知'
}

const getTypeTag = (type) => {
  const map = { 1: 'primary', 2: 'warning', 3: 'success' }
  return map[type] || 'info'
}

onMounted(() => {
  fetchAnnouncementList()
})
</script>

<style scoped>
.announcements {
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
</style>
