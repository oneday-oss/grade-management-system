<template>
  <div>
    <div class="stat-grid">
      <div class="stat-card"><div class="stat-icon" style="background: #2563eb"><el-icon><Calendar /></el-icon></div><div><div class="stat-label">授课教学班</div><div class="stat-value">{{ overview.teachingClassCount ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #0891b2"><el-icon><User /></el-icon></div><div><div class="stat-label">选课学生人次</div><div class="stat-value">{{ overview.studentCount ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #16a34a"><el-icon><TrendCharts /></el-icon></div><div><div class="stat-label">已发布成绩平均分</div><div class="stat-value">{{ overview.avgScore ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #d97706"><el-icon><CircleCheck /></el-icon></div><div><div class="stat-label">已发布成绩及格率</div><div class="stat-value">{{ overview.passRate ?? '-' }}%</div></div></div>
    </div>

    <div class="page-card">
      <div class="page-header">
        <div class="page-title">我的教学班</div>
        <div class="filter-bar" style="margin-bottom: 0">
          <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 200px" @change="load">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </div>
      </div>
      <el-table :data="list" stripe>
        <el-table-column prop="tcCode" label="教学班编号" width="150" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="className" label="教学班" min-width="170" />
        <el-table-column prop="semesterName" label="学期" min-width="160" />
        <el-table-column label="上课时间" width="170">
          <template #default="{ row }">周{{ weekdayText[row.weekday] }} 第{{ row.period }}节 · {{ row.classroom }}</template>
        </el-table-column>
        <el-table-column label="成绩占比" width="130">
          <template #default="{ row }">{{ row.regularRatio }}%+{{ row.midtermRatio }}%+{{ row.finalRatio }}%</template>
        </el-table-column>
        <el-table-column label="选课人数" width="110" align="center">
          <template #default="{ row }">{{ row.selectedCount }} / {{ row.capacity }}</template>
        </el-table-column>
        <el-table-column label="状态" width="95" align="center">
          <template #default="{ row }"><el-tag size="small" :type="statusTag[row.status]">{{ statusText[row.status] }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="row.status !== 3" @click="$router.push(`/teacher/scores/${row.id}`)">成绩录入</el-button>
            <el-button link type="success" @click="openStats(row)">统计分析</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="statsDialog" :title="`${stats.courseName || ''} · ${stats.tcName || ''} 成绩统计`" width="760px">
      <div class="stat-grid" style="margin-bottom: 12px">
        <div class="stat-card" style="box-shadow: none; border: 1px solid #eef2f7"><div><div class="stat-label">选课人数 / 已发布</div><div class="stat-value" style="font-size: 20px">{{ stats.enrolled ?? '-' }} / {{ stats.approvedCount ?? '-' }}</div></div></div>
        <div class="stat-card" style="box-shadow: none; border: 1px solid #eef2f7"><div><div class="stat-label">平均分</div><div class="stat-value" style="font-size: 20px">{{ stats.avgScore ?? '-' }}</div></div></div>
        <div class="stat-card" style="box-shadow: none; border: 1px solid #eef2f7"><div><div class="stat-label">及格率</div><div class="stat-value" style="font-size: 20px">{{ stats.passRate ?? '-' }}%</div></div></div>
        <div class="stat-card" style="box-shadow: none; border: 1px solid #eef2f7"><div><div class="stat-label">最高 / 最低</div><div class="stat-value" style="font-size: 20px">{{ stats.maxScore ?? '-' }} / {{ stats.minScore ?? '-' }}</div></div></div>
      </div>
      <div class="muted" style="margin-bottom: 8px" v-if="stats.distribution">
        等级分布：
        <el-tag v-for="d in stats.distribution" :key="d.name" size="small" style="margin-right: 6px">{{ d.name }} {{ d.count }} 人</el-tag>
      </div>
      <el-table :data="ranking" stripe max-height="320">
        <el-table-column prop="rank" label="名次" width="70" align="center" />
        <el-table-column prop="studentNo" label="学号" width="115" />
        <el-table-column prop="studentName" label="姓名" width="90" />
        <el-table-column prop="className" label="行政班级" min-width="150" />
        <el-table-column prop="regularScore" label="平时" width="75" align="center" />
        <el-table-column prop="midtermScore" label="期中" width="75" align="center" />
        <el-table-column prop="finalScore" label="期末" width="75" align="center" />
        <el-table-column prop="totalScore" label="总评" width="75" align="center" />
        <el-table-column prop="gradeLevel" label="等级" width="80" align="center" />
        <el-table-column prop="gradePoint" label="绩点" width="75" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { baseApi, statsApi, tcApi } from '../api'

const weekdayText = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六', 7: '日' }
const statusText = { 0: '未开放', 1: '选课中', 2: '已截止', 3: '已结课', 4: '已归档' }
const statusTag = { 0: 'info', 1: 'success', 2: 'warning', 3: 'primary', 4: 'info' }
const semesters = ref([])
const semesterId = ref(null)
const list = ref([])
const overview = ref({})
const statsDialog = ref(false)
const stats = ref({})
const ranking = ref([])

const load = async () => {
  const [ov, pageData] = await Promise.all([
    statsApi.teacherOverview(),
    tcApi.page({ semesterId: semesterId.value || undefined, page: 1, size: 50 })
  ])
  overview.value = ov
  list.value = pageData.records
}
const openStats = async (row) => {
  stats.value = await statsApi.courseStats(row.id)
  ranking.value = await statsApi.ranking(row.id)
  statsDialog.value = true
}

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  load()
})
</script>
