import { createRouter, createWebHistory } from 'vue-router'
import { useAdminStore } from '../stores/admin'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'questions',
        name: 'Questions',
        component: () => import('../views/Questions.vue'),
        meta: { title: '题库管理', requiresAuth: true }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('../views/Categories.vue'),
        meta: { title: '分类管理', requiresAuth: true }
      },
      {
        path: 'papers',
        name: 'Papers',
        component: () => import('../views/Papers.vue'),
        meta: { title: '试卷管理', requiresAuth: true }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/Users.vue'),
        meta: { title: '用户管理', requiresAuth: true }
      },
      {
        path: 'exam-records',
        name: 'ExamRecords',
        component: () => import('../views/ExamRecords.vue'),
        meta: { title: '考试记录', requiresAuth: true }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/Announcements.vue'),
        meta: { title: '公告管理', requiresAuth: true }
      },
      {
        path: 'practice',
        name: 'Practice',
        component: () => import('../views/Practice.vue'),
        meta: { title: '在线练习', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 智题库管理后台` : '智题库管理后台'
  
  if (to.meta.requiresAuth) {
    const adminStore = useAdminStore()
    if (!adminStore.isLoggedIn) {
      next('/login')
      return
    }
  }
  
  if (to.path === '/login') {
    const adminStore = useAdminStore()
    if (adminStore.isLoggedIn) {
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
