<template>
  <div class="not-found">
    <div class="code">404</div>
    <div class="text">抱歉，您访问的页面不存在</div>
    <el-button type="primary" @click="$router.push('/dashboard')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  background: #f4f6fb;
}
.code {
  font-size: 96px;
  font-weight: 800;
  color: #2563eb;
  line-height: 1;
}
.text {
  color: #64748b;
  margin-bottom: 8px;
}
</style>
