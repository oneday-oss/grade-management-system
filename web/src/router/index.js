import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } },
      { path: 'admin/base', component: () => import('../views/BasicData.vue'), meta: { title: '基础数据', roles: ['ADMIN'] } },
      { path: 'admin/students', component: () => import('../views/Students.vue'), meta: { title: '学生管理', roles: ['ADMIN'] } },
      { path: 'admin/teachers', component: () => import('../views/Teachers.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'admin/courses', component: () => import('../views/Courses.vue'), meta: { title: '课程管理', roles: ['ADMIN'] } },
      { path: 'admin/classes', component: () => import('../views/TeachingClasses.vue'), meta: { title: '教学班管理', roles: ['ADMIN'] } },
      { path: 'admin/score-audit', component: () => import('../views/ScoreAudit.vue'), meta: { title: '成绩审核', roles: ['ADMIN'] } },
      { path: 'admin/change-audit', component: () => import('../views/ChangeAudit.vue'), meta: { title: '更正审核', roles: ['ADMIN'] } },
      { path: 'admin/stats', component: () => import('../views/Stats.vue'), meta: { title: '成绩统计', roles: ['ADMIN'] } },
      { path: 'admin/system', component: () => import('../views/SystemManage.vue'), meta: { title: '系统管理', roles: ['ADMIN'] } },
      { path: 'teacher/classes', component: () => import('../views/MyClasses.vue'), meta: { title: '我的教学班', roles: ['TEACHER'] } },
      { path: 'teacher/scores/:tcId', component: () => import('../views/ScoreEntry.vue'), meta: { title: '成绩录入', roles: ['TEACHER'] } },
      { path: 'teacher/reviews', component: () => import('../views/ReviewHandle.vue'), meta: { title: '成绩复核', roles: ['TEACHER'] } },
      { path: 'student/selection', component: () => import('../views/Selection.vue'), meta: { title: '选课中心', roles: ['STUDENT'] } },
      { path: 'student/scores', component: () => import('../views/MyScores.vue'), meta: { title: '我的成绩', roles: ['STUDENT'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', component: () => import('../views/NotFound.vue'), meta: { title: '页面不存在' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '大学成绩管理系统'
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  let userInfo = {}
  try {
    userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  } catch (e) {
    userInfo = {}
  }
  if (to.meta.roles && !to.meta.roles.includes(userInfo.roleCode)) {
    next('/dashboard')
    return
  }
  next()
})

export default router
