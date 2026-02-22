import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/questions',
    name: 'Questions',
    component: () => import('../views/Questions.vue'),
    meta: { title: '题库浏览', requireAuth: true }
  },
  {
    path: '/practice',
    name: 'Practice',
    component: () => import('../views/Practice.vue'),
    meta: { title: '在线练习', requireAuth: true }
  },
  {
    path: '/exam',
    name: 'ExamList',
    component: () => import('../views/ExamList.vue'),
    meta: { title: '模拟考试', requireAuth: true }
  },
  {
    path: '/exam/take/:id',
    name: 'ExamTake',
    component: () => import('../views/ExamTake.vue'),
    meta: { title: '考试中', requireAuth: true }
  },
  {
    path: '/exam/result/:id',
    name: 'ExamResult',
    component: () => import('../views/ExamResult.vue'),
    meta: { title: '考试结果', requireAuth: true }
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/History.vue'),
    meta: { title: '考试记录', requireAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/Favorites.vue'),
    meta: { title: '我的收藏', requireAuth: true }
  },
  {
    path: '/error-book',
    name: 'ErrorBook',
    component: () => import('../views/ErrorBook.vue'),
    meta: { title: '错题本', requireAuth: true }
  },
  {
    path: '/study-plan',
    name: 'StudyPlan',
    component: () => import('../views/StudyPlan.vue'),
    meta: { title: '学习计划', requireAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { title: '个人中心', requireAuth: true }
  },
  {
    path: '/study-report',
    name: 'StudyReport',
    component: () => import('../views/StudyReport.vue'),
    meta: { title: '学习报告', requireAuth: true }
  },
  {
    path: '/ranking',
    name: 'Ranking',
    component: () => import('../views/Ranking.vue'),
    meta: { title: '排行榜' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 智题库` : '智题库'
  
  if (to.meta.requireAuth) {
    const user = localStorage.getItem('user')
    if (!user) {
      next('/login')
      return
    }
  }
  
  next()
})

export default router
