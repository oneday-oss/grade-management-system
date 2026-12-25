<template>
  <div class="profile-grid">
    <div class="page-card">
      <div class="page-header"><div class="page-title">个人信息</div></div>
      <div class="profile-head">
        <el-avatar :size="64" class="big-avatar">{{ avatarText }}</el-avatar>
        <div>
          <div class="name">{{ userInfo.realName || userInfo.username }}</div>
          <div class="muted">{{ roleLabel }} · 账号 {{ userInfo.username }}</div>
        </div>
      </div>
      <el-descriptions :column="1" border style="margin-top: 18px">
        <el-descriptions-item label="账号">{{ userInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ userInfo.realName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ userInfo.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card">
      <div class="page-header"><div class="page-title">修改密码</div></div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 460px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password placeholder="6-20 位新密码" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="submit">确认修改</el-button>
        </el-form-item>
      </el-form>
      <el-alert type="info" :closable="false" title="密码修改成功后需要重新登录。" />
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const formRef = ref()
const userInfo = computed(() => userStore.userInfo || {})
const avatarText = computed(() => (userStore.displayName || 'U').slice(0, 1))
const roleLabel = computed(() => ({ ADMIN: '系统管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || '用户'))

const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (value !== form.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}
const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '新密码长度需为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const submit = async () => {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    await authApi.changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.clear()
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
  gap: 16px;
}
.profile-head {
  display: flex;
  align-items: center;
  gap: 16px;
}
.big-avatar {
  background: #2563eb;
  font-size: 26px;
  font-weight: 700;
}
.name {
  font-size: 20px;
  font-weight: 700;
}
</style>
