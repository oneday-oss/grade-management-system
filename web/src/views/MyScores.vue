<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="stat-icon" style="background: #2563eb"><el-icon><Reading /></el-icon></div><div><div class="stat-label">已修读课程</div><div class="stat-value">{{ overview.courseCount ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #0891b2"><el-icon><TrendCharts /></el-icon></div><div><div class="stat-label">加权平均分</div><div class="stat-value">{{ overview.weightedAvg ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #7c3aed"><el-icon><Medal /></el-icon></div><div><div class="stat-label">平均绩点</div><div class="stat-value">{{ overview.gpa ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #16a34a"><el-icon><Collection /></el-icon></div><div><div class="stat-label">已获学分 / 总学分</div><div class="stat-value">{{ overview.earnedCredits ?? '-' }} / {{ overview.totalCredits ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #dc2626"><el-icon><Warning /></el-icon></div><div><div class="stat-label">不及格课程</div><div class="stat-value">{{ overview.failCount ?? '-' }}</div></div></div>
    </div>

    <div class="page-card">
      <el-tabs v-model="tab" @tab-change="onTabChange">
        <el-tab-pane label="成绩查询" name="score">
          <div class="filter-bar">
            <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 210px" @change="loadScores">
              <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
            </el-select>
            <el-button type="primary" @click="exportExcel">导出成绩单</el-button>
            <span class="muted">仅显示审核通过并已发布的成绩</span>
          </div>
          <el-table :data="scores" stripe>
            <el-table-column prop="semesterName" label="学期" min-width="170" />
            <el-table-column prop="courseNo" label="课程编号" width="100" />
            <el-table-column prop="courseName" label="课程名称" min-width="150" />
            <el-table-column prop="credit" label="学分" width="70" align="center" />
            <el-table-column prop="regularScore" label="平时" width="70" align="center" />
            <el-table-column prop="midtermScore" label="期中" width="70" align="center" />
            <el-table-column prop="finalScore" label="期末" width="70" align="center" />
            <el-table-column label="总评" width="80" align="center">
              <template #default="{ row }"><b :style="{ color: row.totalScore >= 60 ? '#0f172a' : '#dc2626' }">{{ row.totalScore }}</b></template>
            </el-table-column>
            <el-table-column label="等级" width="85" align="center">
              <template #default="{ row }"><el-tag size="small" :type="levelType(row.gradeLevel)">{{ row.gradeLevel }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="gradePoint" label="绩点" width="70" align="center" />
            <el-table-column prop="teacherName" label="授课教师" width="90" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openReview(row)">申请复核</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="复核申请记录" name="review">
          <el-table :data="reviews.records" stripe>
            <el-table-column prop="courseName" label="课程" min-width="150" />
            <el-table-column prop="tcName" label="教学班" min-width="150" show-overflow-tooltip />
            <el-table-column prop="teacherName" label="授课教师" width="95" />
            <el-table-column prop="totalScore" label="总评" width="75" align="center" />
            <el-table-column prop="reason" label="复核理由" min-width="180" show-overflow-tooltip />
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }"><el-tag size="small" :type="row.status === 0 ? 'warning' : 'success'">{{ row.status === 0 ? '待处理' : '已处理' }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="reply" label="教师答复" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">{{ row.reply || '-' }}</template>
            </el-table-column>
            <el-table-column label="申请时间" width="150">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>
          <div class="pagination-bar">
            <el-pagination v-model:current-page="reviewQuery.page" v-model:page-size="reviewQuery.size" :total="reviews.total"
                           layout="total, prev, pager, next" @change="loadReviews" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="dialog" title="申请成绩复核" width="480px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="课程">{{ current.courseName }}</el-descriptions-item>
        <el-descriptions-item label="总评">{{ current.totalScore }}（{{ current.gradeLevel }}）</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 16px">
        <el-form-item label="复核理由" required>
          <el-input v-model="reason" type="textarea" :rows="4" placeholder="请说明需要复核的具体内容，如某题得分、成绩登记等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { applyApi, baseApi, scoreApi, statsApi } from '../api'
import { downloadExcel } from '../utils/download'

const tab = ref('score')
const semesters = ref([])
const semesterId = ref(null)
const scores = ref([])
const overview = ref({})
const reviews = reactive({ records: [], total: 0 })
const reviewQuery = reactive({ page: 1, size: 10 })
const dialog = ref(false)
const current = ref({})
const reason = ref('')
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')
const levelType = (level) => {
  const map = { 优秀: 'success', 良好: 'primary', 中等: 'warning', 及格: 'info', 不及格: 'danger' }
  return map[level] || 'info'
}

const loadScores = async () => {
  scores.value = await scoreApi.my({ semesterId: semesterId.value || undefined })
}
const loadReviews = async () => {
  const data = await applyApi.reviewPage({ page: reviewQuery.page, size: reviewQuery.size })
  reviews.records = data.records
  reviews.total = data.total
}
const onTabChange = (name) => {
  if (name === 'review') loadReviews()
}
const openReview = (row) => {
  current.value = row
  reason.value = ''
  dialog.value = true
}
const submitReview = async () => {
  if (!reason.value.trim()) return ElMessage.warning('请填写复核理由')
  await applyApi.applyReview({ scoreId: current.value.id, reason: reason.value })
  ElMessage.success('复核申请已提交，请等待教师处理')
  dialog.value = false
  loadReviews()
}
const exportExcel = async () => {
  await downloadExcel(scoreApi.exportMy(), '成绩单.xlsx')
  ElMessage.success('成绩单已导出')
}

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  const [ov] = await Promise.all([statsApi.studentOverview(), loadScores()])
  overview.value = ov
})
</script>
