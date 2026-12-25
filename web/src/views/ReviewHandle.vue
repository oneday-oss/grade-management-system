<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">成绩复核</div>
      <div class="muted">处理学生对本人在教课程成绩提出的复核申请</div>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 课程" clearable @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable>
        <el-option label="待处理" :value="0" /><el-option label="已处理" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>
    <el-table :data="page.records" stripe>
      <el-table-column prop="studentNo" label="学号" width="115" />
      <el-table-column prop="studentName" label="姓名" width="86" />
      <el-table-column prop="className" label="行政班级" min-width="150" />
      <el-table-column prop="courseName" label="课程" min-width="140" />
      <el-table-column prop="tcName" label="教学班" min-width="140" show-overflow-tooltip />
      <el-table-column prop="totalScore" label="总评" width="75" align="center" />
      <el-table-column prop="reason" label="复核理由" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag size="small" :type="row.status === 0 ? 'warning' : 'success'">{{ row.status === 0 ? '待处理' : '已处理' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="reply" label="答复内容" min-width="160" show-overflow-tooltip>
        <template #default="{ row }">{{ row.reply || '-' }}</template>
      </el-table-column>
      <el-table-column label="申请时间" width="150">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="openHandle(row)">处理</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next" @change="load" />
    </div>

    <el-dialog v-model="dialog" title="处理成绩复核申请" width="520px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="学生">{{ current.studentName }}（{{ current.studentNo }}）</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="总评成绩">{{ current.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatTime(current.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="复核理由" :span="2">{{ current.reason }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="答复内容" required>
          <el-input v-model="reply" type="textarea" :rows="4" placeholder="请填写复核结果与说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">提交答复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { applyApi } from '../api'

const query = reactive({ keyword: '', status: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const dialog = ref(false)
const current = ref({})
const reply = ref('')
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')

const load = async () => {
  const data = await applyApi.reviewPage({
    keyword: query.keyword || undefined,
    status: query.status === null || query.status === '' ? undefined : query.status,
    page: query.page,
    size: query.size
  })
  page.records = data.records
  page.total = data.total
}
const search = () => {
  query.page = 1
  load()
}
const openHandle = (row) => {
  current.value = row
  reply.value = ''
  dialog.value = true
}
const submit = async () => {
  if (!reply.value.trim()) return ElMessage.warning('请填写答复内容')
  await applyApi.handleReview(current.value.id, { reply: reply.value })
  ElMessage.success('处理成功')
  dialog.value = false
  load()
}

onMounted(load)
</script>
