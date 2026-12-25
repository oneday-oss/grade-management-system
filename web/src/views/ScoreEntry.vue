<template>
  <div>
    <div class="page-card info-card" v-if="tc.id">
      <div class="info-left">
        <el-button link type="primary" @click="$router.push('/teacher/classes')">
          <el-icon><ArrowLeft /></el-icon> 返回教学班
        </el-button>
        <div class="course-title">{{ tc.courseName }} <span class="tc-name">{{ tc.className }}</span></div>
        <div class="muted info-meta">
          {{ tc.semesterName }} · {{ tc.teacherName }} · 周{{ weekdayText[tc.weekday] }}第{{ tc.period }}节 · {{ tc.classroom }}
          · 成绩占比 平时 {{ num(tc.regularRatio) }}% + 期中 {{ num(tc.midtermRatio) }}% + 期末 {{ num(tc.finalRatio) }}%
        </div>
      </div>
      <div class="info-right">
        <el-tag :type="statusTag[tc.status]" size="large">{{ statusText[tc.status] }}</el-tag>
        <el-tag type="info" size="large">共 {{ rows.length }} 人</el-tag>
      </div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="page-title">成绩录入</div>
        <div class="actions">
          <el-button type="primary" :disabled="!editableRows.length" @click="saveDraft">保存草稿</el-button>
          <el-button type="success" :disabled="!canSubmit" @click="submitClass">提交审核</el-button>
          <el-button @click="exportExcel">导出成绩单</el-button>
        </div>
      </div>

      <el-alert v-if="tc.status !== 3" type="warning" :closable="false" style="margin-bottom: 12px"
                title="教学班尚未结课，管理员需将教学班状态设置为“已结课”后才能录入并提交成绩。" />
      <el-alert v-else-if="lockedCount > 0" type="info" :closable="false" style="margin-bottom: 12px"
                :title="`已有 ${lockedCount} 名学生成绩处于待审核或已通过状态，已锁定不可修改；已通过审核的成绩如需修改，请到“成绩复核”页面提交更正申请。`" />

      <el-table :data="rows" stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentNo" label="学号" width="115" />
        <el-table-column prop="studentName" label="姓名" width="90" />
        <el-table-column prop="className" label="行政班级" min-width="150" />
        <el-table-column label="平时成绩" width="140" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.regularScore" :min="0" :max="100" :precision="1" :controls="false"
                             :disabled="!editable(row)" class="score-input" placeholder="0-100" />
          </template>
        </el-table-column>
        <el-table-column label="期中成绩" width="140" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.midtermScore" :min="0" :max="100" :precision="1" :controls="false"
                             :disabled="!editable(row) || num(tc.midtermRatio) === 0" class="score-input" placeholder="0-100" />
          </template>
        </el-table-column>
        <el-table-column label="期末成绩" width="140" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.finalScore" :min="0" :max="100" :precision="1" :controls="false"
                             :disabled="!editable(row)" class="score-input" placeholder="0-100" />
          </template>
        </el-table-column>
        <el-table-column label="总评成绩" width="95" align="center">
          <template #default="{ row }"><b class="total">{{ displayTotal(row) ?? '-' }}</b></template>
        </el-table-column>
        <el-table-column label="等级" width="88" align="center">
          <template #default="{ row }">
            <el-tag v-if="displayLevel(row)" size="small" :type="levelType(displayLevel(row))">{{ displayLevel(row) }}</el-tag>
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }"><el-tag size="small" :type="scoreStatusTag[row.status]">{{ scoreStatusText[row.status] }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="auditComment" label="审核意见" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ row.auditComment || '-' }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scoreApi, tcApi } from '../api'
import { downloadExcel } from '../utils/download'

const route = useRoute()
const tcId = Number(route.params.tcId)
const weekdayText = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六', 7: '日' }
const statusText = { 0: '未开放', 1: '选课中', 2: '已截止', 3: '已结课', 4: '已归档' }
const statusTag = { 0: 'info', 1: 'success', 2: 'warning', 3: 'primary', 4: 'info' }
const scoreStatusText = { 0: '草稿', 1: '待审核', 2: '已通过', 3: '已退回' }
const scoreStatusTag = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }

const tc = ref({})
const rows = ref([])
const num = (v) => Number(v || 0)

const editable = (row) => tc.value.status === 3 && (row.status === 0 || row.status === 3)
const editableRows = computed(() => rows.value.filter(editable))
const lockedCount = computed(() => rows.value.filter((r) => r.status === 1 || r.status === 2).length)
const canSubmit = computed(() => {
  if (tc.value.status !== 3 || rows.value.length === 0) return false
  if (rows.value.some((r) => r.status === 1 || r.status === 2)) return false
  return rows.value.every((r) => previewTotal(r) !== null)
})

const previewTotal = (row) => {
  const has = (v) => v !== null && v !== undefined && v !== ''
  if (!has(row.regularScore) || !has(row.finalScore)) return null
  if (num(tc.value.midtermRatio) > 0 && !has(row.midtermScore)) return null
  const total = Number(row.regularScore) * num(tc.value.regularRatio) / 100
    + Number(row.midtermScore || 0) * num(tc.value.midtermRatio) / 100
    + Number(row.finalScore) * num(tc.value.finalRatio) / 100
  return Math.round((total + 1e-9) * 10) / 10
}
const levelOf = (total) => {
  if (total === null) return ''
  if (total >= 90) return '优秀'
  if (total >= 80) return '良好'
  if (total >= 70) return '中等'
  if (total >= 60) return '及格'
  return '不及格'
}
const displayTotal = (row) => {
  if (editable(row)) return previewTotal(row)
  return row.totalScore === null || row.totalScore === undefined ? null : Number(row.totalScore)
}
const displayLevel = (row) => (editable(row) ? levelOf(previewTotal(row)) : row.gradeLevel)
const levelType = (level) => {
  const map = { 优秀: 'success', 良好: 'primary', 中等: 'warning', 及格: 'info', 不及格: 'danger' }
  return map[level] || 'info'
}

const load = async () => {
  tc.value = await tcApi.detail(tcId)
  rows.value = await scoreApi.classScores(tcId)
}

const saveDraft = async () => {
  const items = editableRows.value.map((r) => ({
    studentId: r.studentId,
    regularScore: r.regularScore,
    midtermScore: num(tc.value.midtermRatio) > 0 ? r.midtermScore : (r.midtermScore ?? 0),
    finalScore: r.finalScore
  }))
  if (!items.length) return ElMessage.warning('没有可保存的成绩')
  const incomplete = editableRows.value.filter((r) => previewTotal(r) === null).length
  await scoreApi.saveBatch({ teachingClassId: tcId, items })
  ElMessage.success('保存成功' + (incomplete > 0 ? `（其中 ${incomplete} 条成绩尚未填写完整，可稍后继续录入）` : ''))
  load()
}

const submitClass = async () => {
  try {
    await ElMessageBox.confirm('提交后该教学班全部成绩将进入“待审核”状态并锁定，审核通过前不可修改。确定提交吗？', '提交审核', { type: 'warning' })
  } catch (e) {
    return
  }
  await scoreApi.submit(tcId)
  ElMessage.success('已提交管理员审核')
  load()
}

const exportExcel = async () => {
  await downloadExcel(scoreApi.exportClass(tcId), '成绩单.xlsx')
  ElMessage.success('成绩单已导出')
}

onMounted(load)
</script>

<style scoped>
.info-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.course-title {
  font-size: 19px;
  font-weight: 700;
  margin: 6px 0 4px;
}
.tc-name {
  font-size: 14px;
  font-weight: 500;
  color: #2563eb;
  margin-left: 6px;
}
.info-meta {
  font-size: 13px;
}
.info-right {
  display: flex;
  gap: 8px;
}
.actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.score-input {
  width: 108px;
}
.score-input :deep(.el-input__inner) {
  text-align: center;
}
.total {
  color: #2563eb;
  font-size: 15px;
}
</style>
