<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand-badge">江西理工大学 · 软件工程学院</div>
      <h1>大学成绩管理系统</h1>
      <p class="slogan">面向教学管理员、教师与学生的成绩全流程管理平台</p>
      <ul class="feature-list">
        <li><span class="dot"></span>学院、专业、班级、课程与教学班一体化管理</li>
        <li><span class="dot"></span>在线选课与容量、时间冲突自动校验</li>
        <li><span class="dot"></span>平时、期中、期末按比例自动计算总评与绩点</li>
        <li><span class="dot"></span>成绩提交审核、更正申请与复核处理闭环</li>
        <li><span class="dot"></span>多维度成绩统计与 Excel 成绩单导出</li>
      </ul>
      <div class="version">Spring Boot 3 + Vue 3 + MySQL 8 + Redis · Docker 部署</div>
    </div>

    <div class="login-right">
      <div class="login-card">
        <div class="card-title">欢迎登录</div>
        <div class="card-sub">请输入账号、密码与验证码</div>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @keyup.enter="handleLogin">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="请输入账号 / 学号 / 工号" clearable>
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="验证码" prop="captchaCode">
            <div class="captcha-row">
              <el-input v-model="form.captchaCode" placeholder="请输入验证码" clearable>
                <template #prefix><el-icon><Picture /></el-icon></template>
              </el-input>
              <img v-if="captchaImage" :src="captchaImage" alt="验证码" class="captcha-img" @click="loadCaptcha" />
            </div>
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
        </el-form>
        <div class="tips">
          <div class="tips-title">演示账号（初始密码均为 123456）</div>
          <div>管理员：admin　教师：t2001　学生：1120240001</div>
        </div>
      </div>
      <div class="copyright">© 2026 江西理工大学软件工程学院 · Java Web 应用课程设计</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const captchaImage = ref('')

const form = reactive({
  username: '',
  password: '',
  captchaUuid: '',
  captchaCode: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const loadCaptcha = async () => {
  try {
    const data = await authApi.captcha()
    form.captchaUuid = data.uuid
    captchaImage.value = data.image
    form.captchaCode = ''
  } catch (e) {
    // 忽略验证码加载异常提示
  }
}

const handleLogin = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const data = await authApi.login(form)
    userStore.setLogin(data)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(loadCaptcha)
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: #f4f7fd;
}

.login-left {
  flex: 1.15;
  background: linear-gradient(150deg, #0f2a6b 0%, #1d4ed8 55%, #3b82f6 100%);
  color: #fff;
  padding: 72px 64px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-left::after {
  content: '';
  position: absolute;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  right: -120px;
  bottom: -140px;
}

.brand-badge {
  display: inline-block;
  padding: 6px 14px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 999px;
  font-size: 13px;
  width: fit-content;
  margin-bottom: 26px;
  letter-spacing: 1px;
}

.login-left h1 {
  font-size: 44px;
  margin: 0 0 16px;
  letter-spacing: 2px;
}

.slogan {
  font-size: 17px;
  opacity: 0.88;
  margin: 0 0 40px;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin: 0 0 48px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  font-size: 15px;
  opacity: 0.95;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dot {
  width: 8px;
  height: 8px;
  background: #93c5fd;
  border-radius: 50%;
  flex-shrink: 0;
}

.version {
  font-size: 13px;
  opacity: 0.75;
}

.login-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  padding: 36px 34px 26px;
  box-shadow: 0 18px 50px rgba(15, 42, 107, 0.12);
}

.card-title {
  font-size: 24px;
  font-weight: 700;
  color: #0f172a;
}

.card-sub {
  color: #64748b;
  font-size: 13px;
  margin: 6px 0 22px;
}

.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.captcha-img {
  width: 112px;
  height: 40px;
  border-radius: 6px;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  flex-shrink: 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  margin-top: 4px;
  letter-spacing: 4px;
}

.tips {
  margin-top: 20px;
  background: #f8fafc;
  border: 1px dashed #dbe4f0;
  border-radius: 8px;
  padding: 10px 12px;
  font-size: 12px;
  color: #64748b;
  line-height: 1.8;
}

.tips-title {
  color: #334155;
  font-weight: 600;
}

.copyright {
  margin-top: 22px;
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 900px) {
  .login-left {
    display: none;
  }
}
</style>
