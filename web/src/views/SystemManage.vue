<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">系统管理</div>
    </div>
    <el-tabs v-model="tab" @tab-change="onTabChange">
      <el-tab-pane label="用户管理" name="user">
        <div class="filter-bar">
          <el-input v-model="userQuery.keyword" placeholder="账号 / 姓名" clearable @keyup.enter="searchUser" />
          <el-select v-model="userQuery.roleId" placeholder="全部角色" clearable>
            <el-option label="系统管理员" :value="1" /><el-option label="教师" :value="2" /><el-option label="学生" :value="3" />
          </el-select>
          <el-button type="primary" @click="searchUser">查询</el-button>
        </div>
        <el-table :data="userPage.records" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="username" label="账号" width="130" />
          <el-table-column prop="realName" label="姓名" width="110" />
          <el-table-column prop="roleName" label="角色" width="110" />
          <el-table-column prop="phone" label="联系电话" width="130" />
          <el-table-column prop="email" label="邮箱" min-width="180" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="最后登录" width="160">
            <template #default="{ row }">{{ formatTime(row.lastLoginTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button link :type="row.status === 1 ? 'danger' : 'success'" :disabled="row.id === 1" @click="toggleStatus(row)">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-bar">
          <el-pagination v-model:current-page="userQuery.page" v-model:page-size="userQuery.size" :total="userPage.total"
                         layout="total, prev, pager, next" @change="loadUsers" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="操作日志" name="log">
        <div class="filter-bar">
          <el-input v-model="logQuery.keyword" placeholder="账号 / 模块 / 操作内容" clearable @keyup.enter="searchLog" />
          <el-button type="primary" @click="searchLog">查询</el-button>
        </div>
        <el-table :data="logPage.records" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="username" label="操作人" width="110" />
          <el-table-column prop="module" label="模块" width="110" />
          <el-table-column prop="operation" label="操作内容" min-width="180" show-overflow-tooltip />
          <el-table-column prop="requestMethod" label="方法" width="75" align="center" />
          <el-table-column prop="requestUri" label="请求路径" min-width="190" show-overflow-tooltip />
          <el-table-column prop="ip" label="IP 地址" width="130" />
          <el-table-column label="结果" width="80" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="costMs" label="耗时(ms)" width="90" align="center" />
          <el-table-column label="操作时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
        <div class="pagination-bar">
          <el-pagination v-model:current-page="logQuery.page" v-model:page-size="logQuery.size" :total="logPage.total"
                         layout="total, prev, pager, next" @change="loadLogs" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi } from '../api'

const tab = ref('user')
const userQuery = reactive({ keyword: '', roleId: null, page: 1, size: 10 })
const userPage = reactive({ records: [], total: 0 })
const logQuery = reactive({ keyword: '', page: 1, size: 10 })
const logPage = reactive({ records: [], total: 0 })
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 19) : '-')

const loadUsers = async () => {
  const data = await systemApi.users({
    keyword: userQuery.keyword || undefined,
    roleId: userQuery.roleId || undefined,
    page: userQuery.page,
    size: userQuery.size
  })
  userPage.records = data.records
  userPage.total = data.total
}
const searchUser = () => {
  userQuery.page = 1
  loadUsers()
}
const loadLogs = async () => {
  const data = await systemApi.logs({ keyword: logQuery.keyword || undefined, page: logQuery.page, size: logQuery.size })
  logPage.records = data.records
  logPage.total = data.total
}
const searchLog = () => {
  logQuery.page = 1
  loadLogs()
}
const onTabChange = (name) => {
  if (name === 'log') loadLogs()
  else loadUsers()
}
const toggleStatus = async (row) => {
  const target = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确定${target === 1 ? '启用' : '禁用'}账号“${row.username}”吗？`, '提示', { type: 'warning' })
  await systemApi.toggleStatus(row.id, target)
  ElMessage.success('操作成功')
  loadUsers()
}
const resetPassword = async (row) => {
  await ElMessageBox.confirm(`将账号“${row.username}”的密码重置为 123456？`, '提示', { type: 'warning' })
  await systemApi.resetPassword(row.id)
  ElMessage.success('密码已重置')
}

onMounted(loadUsers)
</script>
