<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">成绩更正审核</div>
      <div class="muted">教师对已发布成绩提交更正申请，管理员审核通过后自动更新成绩</div>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 课程" clearable @keyup.enter="search" />
      <el-select v-model="query.status" placeholder="全部状态" clearable>
        <el-option label="待审核" :value="0" /><el-option label="已通过" :value="1" />
        <el-option label="已驳回" :value="2" /><el-option label="已撤销" :value="3" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>
    <el-table :data="page.records" stripe>
      <el-table-column prop="studentNo" label="学号" width="112" />
      <el-table-column prop="studentName" label="姓名" width="86" />
      <el-table-column prop="courseName" label="课程" min-width="140" />
      <el-table-column prop="tcName" label="教学班" min-width="140" show-overflow-tooltip />
      <el-table-column prop="teacherName" label="申请教师" width="90" />
      <el-table-column label="原总评" width="80" align="center"><template #default="{ row }">{{ row.oldTotal }}</template></el-table-column>
      <el-table-column label="新成绩（平时/期中/期末）" width="190" align="center">
        <template #default="{ row }">{{ row.newRegular }} / {{ row.newMidterm }} / {{ row.newFinal }}</template>
      </el-table-column>
      <el-table-column label="新总评" width="80" align="center"><template #default="{ row }"><b style="color: #2563eb">{{ row.newTotal }}</b></template></el-table-column>
      <el-table-column prop="reason" label="更正原因" min-width="170" show-overflow-tooltip />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }"><el-tag size="small" :type="statusTag[row.status]">{{ statusText[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="申请时间" width="150">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="90" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="primary" @click="openAudit(row)">审核</el-button>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next" @change="load" />
    </div>

    <el-dialog v-model="dialog" title="更正申请审核" width="520px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="学生">{{ current.studentName }}（{{ current.studentNo }}）</el-descriptions-item>
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="原总评">{{ current.oldTotal }}</el-descriptions-item>
        <el-descriptions-item label="新总评">{{ current.newTotal }}</el-descriptions-item>
        <el-descriptions-item label="新成绩明细" :span="2">
          平时 {{ current.newRegular }} / 期中 {{ current.newMidterm }} / 期末 {{ current.newFinal }}
        </el-descriptions-item>
        <el-descriptions-item label="更正原因" :span="2">{{ current.reason }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio :value="true">通过并更新成绩</el-radio>
            <el-radio :value="false">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.comment" type="textarea" :rows="3" :placeholder="auditForm.approved ? '选填' : '驳回时必须填写审核意见'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { applyApi } from '../api'

const statusText = { 0: '待审核', 1: '已通过', 2: '已驳回', 3: '已撤销' }
const statusTag = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
const query = reactive({ keyword: '', status: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const dialog = ref(false)
const current = ref({})
const auditForm = reactive({ approved: true, comment: '' })
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')

const load = async () => {
  const data = await applyApi.changePage({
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
const openAudit = (row) => {
  current.value = row
  auditForm.approved = true
  auditForm.comment = ''
  dialog.value = true
}
const submitAudit = async () => {
  if (!auditForm.approved && !auditForm.comment.trim()) return ElMessage.warning('驳回时必须填写审核意见')
  await applyApi.auditChange(current.value.id, { approved: auditForm.approved, comment: auditForm.comment })
  ElMessage.success('处理成功')
  dialog.value = false
  load()
}

onMounted(load)
</script>
