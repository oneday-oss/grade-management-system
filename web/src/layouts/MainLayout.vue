<template>
  <div class="layout">
    <aside class="sidebar" :class="{ open: sidebarOpen }">
      <div class="brand">
        <div class="brand-logo">成</div>
        <div>
          <div class="brand-title">成绩管理系统</div>
          <div class="brand-sub">Grade Management</div>
        </div>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#0f172a" text-color="#cbd5e1"
               active-text-color="#ffffff" class="side-menu">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <div>{{ roleLabel }}</div>
        <div class="sidebar-user">{{ userStore.displayName }}</div>
      </div>
    </aside>

    <div v-if="sidebarOpen" class="mask" @click="sidebarOpen = false"></div>

    <div class="main">
      <header class="topbar">
        <div class="topbar-left">
          <el-button class="menu-btn" text @click="sidebarOpen = !sidebarOpen">
            <el-icon size="20"><Expand /></el-icon>
          </el-button>
          <span class="page-name">{{ route.meta.title || '首页' }}</span>
        </div>
        <div class="topbar-right">
          <el-tag effect="plain" round>{{ roleLabel }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-chip">
              <el-avatar :size="30" class="avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ userStore.displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="content">
        <router-view />
      </main>
      <footer class="footer">江西理工大学软件工程学院 · 大学成绩管理系统</footer>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import { authApi } from '../api'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const sidebarOpen = ref(false)

const activeMenu = computed(() => route.path)

const menus = computed(() => {
  if (userStore.role === 'ADMIN') {
    return [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/admin/base', title: '基础数据', icon: 'School' },
      { path: '/admin/students', title: '学生管理', icon: 'User' },
      { path: '/admin/teachers', title: '教师管理', icon: 'Avatar' },
      { path: '/admin/courses', title: '课程管理', icon: 'Reading' },
      { path: '/admin/classes', title: '教学班管理', icon: 'Calendar' },
      { path: '/admin/score-audit', title: '成绩审核', icon: 'Checked' },
      { path: '/admin/change-audit', title: '更正审核', icon: 'EditPen' },
      { path: '/admin/stats', title: '成绩统计', icon: 'DataAnalysis' },
      { path: '/admin/system', title: '系统管理', icon: 'Setting' }
    ]
  }
  if (userStore.role === 'TEACHER') {
    return [
      { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
      { path: '/teacher/classes', title: '我的教学班', icon: 'Calendar' },
      { path: '/teacher/reviews', title: '成绩复核', icon: 'ChatLineSquare' }
    ]
  }
  return [
    { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
    { path: '/student/selection', title: '选课中心', icon: 'ShoppingCart' },
    { path: '/student/scores', title: '我的成绩', icon: 'Document' }
  ]
})

const roleLabel = computed(() => {
  const map = { ADMIN: '系统管理员', TEACHER: '教师', STUDENT: '学生' }
  return map[userStore.role] || '用户'
})

const avatarText = computed(() => (userStore.displayName || 'U').slice(0, 1))

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    } catch (e) {
      return
    }
    try {
      await authApi.logout()
    } catch (e) {
      // 忽略退出接口异常
    }
    userStore.clear()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 220px;
  background: #0f172a;
  color: #cbd5e1;
  display: flex;
  flex-direction: column;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 30;
  transition: transform 0.25s ease;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 16px 16px;
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: linear-gradient(135deg, #3b82f6, #6366f1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.brand-title {
  font-size: 15px;
  font-weight: 600;
  color: #f8fafc;
}

.brand-sub {
  font-size: 11px;
  color: #64748b;
}

.side-menu {
  border-right: none;
  flex: 1;
  padding: 6px 8px;
  overflow-y: auto;
}

.side-menu :deep(.el-menu-item) {
  height: 44px;
  border-radius: 8px;
  margin-bottom: 4px;
  font-size: 14px;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #2563eb, #3b82f6);
  color: #fff;
}

.sidebar-footer {
  padding: 14px 16px;
  border-top: 1px solid rgba(148, 163, 184, 0.15);
  font-size: 12px;
  color: #64748b;
}

.sidebar-user {
  font-size: 14px;
  color: #e2e8f0;
  margin-top: 4px;
}

.main {
  flex: 1;
  margin-left: 220px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 58px;
  background: #fff;
  border-bottom: 1px solid #e8edf5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.menu-btn {
  display: none;
}

.page-name {
  font-size: 16px;
  font-weight: 600;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #334155;
  outline: none;
}

.avatar {
  background: #2563eb;
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
}

.content {
  padding: 18px 20px;
  flex: 1;
}

.footer {
  text-align: center;
  font-size: 12px;
  color: #94a3b8;
  padding: 12px 0 16px;
}

.mask {
  display: none;
}

@media (max-width: 900px) {
  .sidebar {
    transform: translateX(-100%);
  }
  .sidebar.open {
    transform: translateX(0);
  }
  .main {
    margin-left: 0;
  }
  .menu-btn {
    display: inline-flex;
  }
  .mask {
    display: block;
    position: fixed;
    inset: 0;
    background: rgba(15, 23, 42, 0.45);
    z-index: 20;
  }
  .content {
    padding: 12px;
  }
  .user-name {
    display: none;
  }
  .topbar-right .el-tag {
    display: none;
  }
}
</style>
