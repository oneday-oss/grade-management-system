<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">成绩审核</div>
      <div class="muted">审核通过后成绩生效并锁定，退回后教师可修改并重新提交</div>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 课程 / 教学班" clearable @keyup.enter="search" />
      <el-select v-model="query.semesterId" placeholder="全部学期" clearable>
        <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable>
        <el-option label="草稿" :value="0" /><el-option label="待审核" :value="1" />
        <el-option label="已通过" :value="2" /><el-option label="已退回" :value="3" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>
    <el-table :data="page.records" stripe>
      <el-table-column prop="studentNo" label="学号" width="112" />
      <el-table-column prop="studentName" label="姓名" width="86" />
      <el-table-column prop="className" label="行政班级" min-width="140" />
      <el-table-column prop="courseName" label="课程" min-width="140" />
      <el-table-column prop="tcName" label="教学班" min-width="140" show-overflow-tooltip />
      <el-table-column prop="teacherName" label="教师" width="86" />
      <el-table-column prop="regularScore" label="平时" width="70" align="center" />
      <el-table-column prop="midtermScore" label="期中" width="70" align="center" />
      <el-table-column prop="finalScore" label="期末" width="70" align="center" />
      <el-table-column label="总评" width="80" align="center">
        <template #default="{ row }"><b>{{ row.totalScore ?? '-' }}</b></template>
      </el-table-column>
      <el-table-column prop="gradeLevel" label="等级" width="80" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag size="small" :type="statusTag[row.status]">{{ statusText[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="submitTime" label="提交时间" width="165">
        <template #default="{ row }">{{ formatTime(row.submitTime) }}</template>
      </el-table-column>
      <el-table-column prop="auditComment" label="审核意见" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.auditComment || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="primary" @click="openAudit(row)">审核</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next, sizes" @change="load" />
    </div>

    <el-dialog v-model="dialog" title="成绩审核" width="520px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="学生">{{ current.studentName }}（{{ current.studentNo }}）</el-descriptions-item>
        <el-descriptions-item label="班级">{{ current.className }}</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="教学班">{{ current.tcName }}</el-descriptions-item>
        <el-descriptions-item label="平时成绩">{{ current.regularScore }}（{{ num(current.regularRatio) }}%）</el-descriptions-item>
        <el-descriptions-item label="期中成绩">{{ current.midtermScore ?? '-' }}（{{ num(current.midtermRatio) }}%）</el-descriptions-item>
        <el-descriptions-item label="期末成绩">{{ current.finalScore }}（{{ num(current.finalRatio) }}%）</el-descriptions-item>
        <el-descriptions-item label="总评 / 等级"><b>{{ current.totalScore }} / {{ current.gradeLevel }}</b></el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :value="true">通过</el-radio>
            <el-radio :value="false">退回修改</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.comment" type="textarea" :rows="3" :placeholder="auditForm.approved ? '选填' : '退回时必须填写修改意见'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { baseApi, scoreApi } from '../api'

const statusText = { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已退回' }
const statusTag = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }
const query = reactive({ keyword: '', semesterId: null, status: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const semesters = ref([])
const dialog = ref(false)
const current = ref({})
const auditForm = reactive({ approved: true, comment: '' })
const num = (v) => Number(v || 0)
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')

const load = async () => {
  const data = await scoreApi.auditPage({
    keyword: query.keyword || undefined,
    semesterId: query.semesterId || undefined,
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
const openAudit = (row) => {
  current.value = row
  auditForm.approved = true
  auditForm.comment = ''
  dialog.value = true
}
const submitAudit = async () => {
  if (!auditForm.approved && !auditForm.comment.trim()) return ElMessage.warning('退回成绩时必须填写审核意见')
  await scoreApi.audit(current.value.id, { approved: auditForm.approved, comment: auditForm.comment })
  ElMessage.success(auditForm.approved ? '审核通过' : '已退回')
  dialog.value = false
  load()
}

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  load()
})
</script>
