<template>
  <div class="layout">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <h1>智题库</h1>
        </div>
        <nav class="nav">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/questions" class="nav-item">题库浏览</router-link>
          <router-link to="/practice" class="nav-item">在线练习</router-link>
          <router-link to="/exam" class="nav-item">模拟考试</router-link>
          <router-link to="/study-plan" class="nav-item">学习计划</router-link>
          <router-link to="/study-report" class="nav-item">学习报告</router-link>
          <router-link to="/ranking" class="nav-item">排行榜</router-link>
          <router-link to="/history" class="nav-item">考试记录</router-link>
          <router-link to="/error-book" class="nav-item">错题本</router-link>
          <router-link to="/favorites" class="nav-item">我的收藏</router-link>
        </nav>
        <div class="user-area">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="announcement-badge">
            <el-button type="primary" text @click="showAnnouncements" style="color: #fff;">
              <el-icon :size="20"><Bell /></el-icon>
            </el-button>
          </el-badge>
          <template v-if="userStore.isLoggedIn">
            <el-dropdown>
              <span class="user-info">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userStore.user?.nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/study-report')">学习报告</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
    <footer class="footer">
      <p>智题库 © 2024</p>
    </footer>

    <el-dialog v-model="announcementDialogVisible" title="系统公告" width="600px">
      <div v-if="announcements.length > 0">
        <el-collapse v-model="activeAnnouncement">
          <el-collapse-item 
            v-for="item in announcements" 
            :key="item.id" 
            :name="item.id"
          >
            <template #title>
              <div class="announcement-title">
                <el-tag 
                  :type="item.type === 1 ? 'primary' : (item.type === 2 ? 'warning' : 'success')" 
                  size="small"
                >
                  {{ getTypeName(item.type) }}
                </el-tag>
                <span class="title-text">{{ item.title }}</span>
                <el-tag v-if="item.isTop === 1" type="danger" size="small">置顶</el-tag>
              </div>
            </template>
            <div class="announcement-content">
              <div class="content-text">{{ item.content }}</div>
              <div class="content-footer">
                <span>发布时间：{{ item.publishTime }}</span>
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
      <el-empty v-else description="暂无公告" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Bell } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useRouter } from 'vue-router'
import { getActiveAnnouncements } from '../api/announcement'

const userStore = useUserStore()
const router = useRouter()

const announcementDialogVisible = ref(false)
const announcements = ref([])
const activeAnnouncement = ref([])
const unreadCount = ref(0)

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}

const showAnnouncements = () => {
  announcementDialogVisible.value = true
  localStorage.setItem('lastAnnouncementViewTime', new Date().toISOString())
  unreadCount.value = 0
}

const getTypeName = (type) => {
  const map = { 1: '系统公告', 2: '考试通知', 3: '更新日志' }
  return map[type] || '公告'
}

const fetchAnnouncements = async () => {
  try {
    const res = await getActiveAnnouncements()
    announcements.value = res.data || []
    
    const lastViewTime = localStorage.getItem('lastAnnouncementViewTime')
    if (lastViewTime && announcements.value.length > 0) {
      unreadCount.value = announcements.value.filter(a => 
        a.publishTime && new Date(a.publishTime) > new Date(lastViewTime)
      ).length
    } else {
      unreadCount.value = announcements.value.length
    }
  } catch (error) {
    console.error('获取公告失败:', error)
  }
}

onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #FF6B35 0%, #F7C531 100%);
  box-shadow: 0 2px 12px rgba(255, 107, 53, 0.3);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  cursor: pointer;
}

.logo h1 {
  color: #fff;
  font-size: 22px;
  margin: 0;
}

.nav {
  display: flex;
  gap: 25px;
}

.nav-item {
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  font-size: 14px;
  padding: 8px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}

.nav-item:hover,
.nav-item.router-link-active {
  color: #fff;
  border-bottom-color: #fff;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.announcement-badge {
  margin-right: 5px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #fff;
}

.username {
  font-size: 14px;
}

.main {
  flex: 1;
  background-color: #f5f7fa;
}

.footer {
  background-color: #fff;
  padding: 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}

.announcement-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-text {
  font-weight: 500;
}

.announcement-content {
  padding: 10px 0;
}

.content-text {
  white-space: pre-wrap;
  line-height: 1.8;
  color: #606266;
}

.content-footer {
  margin-top: 15px;
  padding-top: 10px;
  border-top: 1px dashed #e4e7ed;
  color: #909399;
  font-size: 12px;
}
</style>
