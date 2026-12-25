<template>
  <div class="dashboard">
    <!-- 管理员工作台 -->
    <template v-if="role === 'ADMIN'">
      <div class="banner">
        <div>
          <div class="banner-title">教务工作台</div>
          <div class="banner-sub">{{ stats.currentSemesterName || '当前学期' }} · 数据实时汇总</div>
        </div>
        <div class="banner-actions">
          <el-button type="primary" plain @click="$router.push('/admin/score-audit')">成绩审核</el-button>
          <el-button plain @click="$router.push('/admin/stats')">成绩统计</el-button>
        </div>
      </div>
      <div class="stat-grid">
        <div class="stat-card" v-for="card in adminCards" :key="card.label">
          <div class="stat-icon" :style="{ background: card.color }"><el-icon><component :is="card.icon" /></el-icon></div>
          <div>
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
        </div>
      </div>
      <div class="chart-grid">
        <div class="page-card">
          <div class="chart-title">总体成绩等级分布</div>
          <div ref="pieRef" class="chart"></div>
        </div>
        <div class="page-card">
          <div class="chart-title">课程平均分 TOP5</div>
          <div ref="barRef" class="chart"></div>
        </div>
      </div>
    </template>

    <!-- 教师工作台 -->
    <template v-else-if="role === 'TEACHER'">
      <div class="banner">
        <div>
          <div class="banner-title">教师工作台</div>
          <div class="banner-sub">{{ userStore.displayName }} 老师，这里汇总了您的教学班与成绩情况</div>
        </div>
        <el-button type="primary" plain @click="$router.push('/teacher/classes')">进入我的教学班</el-button>
      </div>
      <div class="stat-grid">
        <div class="stat-card" v-for="card in teacherCards" :key="card.label">
          <div class="stat-icon" :style="{ background: card.color }"><el-icon><component :is="card.icon" /></el-icon></div>
          <div>
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
        </div>
      </div>
      <div class="page-card">
        <div class="chart-title">各教学班平均分</div>
        <div ref="barRef" class="chart"></div>
      </div>
    </template>

    <!-- 学生工作台 -->
    <template v-else>
      <div class="banner">
        <div>
          <div class="banner-title">{{ userStore.displayName }}，你好</div>
          <div class="banner-sub">查看学业情况、选课与成绩单</div>
        </div>
        <div class="banner-actions">
          <el-button type="primary" plain @click="$router.push('/student/selection')">去选课</el-button>
          <el-button plain @click="$router.push('/student/scores')">我的成绩</el-button>
        </div>
      </div>
      <div class="stat-grid">
        <div class="stat-card" v-for="card in studentCards" :key="card.label">
          <div class="stat-icon" :style="{ background: card.color }"><el-icon><component :is="card.icon" /></el-icon></div>
          <div>
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
          </div>
        </div>
      </div>
      <div class="page-card">
        <div class="chart-title">最近成绩</div>
        <el-table :data="recentScores" stripe>
          <el-table-column prop="semesterName" label="学期" min-width="170" />
          <el-table-column prop="courseName" label="课程名称" min-width="160" />
          <el-table-column prop="credit" label="学分" width="80" align="center" />
          <el-table-column prop="totalScore" label="总评成绩" width="100" align="center" />
          <el-table-column prop="gradeLevel" label="等级" width="90" align="center">
            <template #default="{ row }"><el-tag size="small" :type="levelType(row.gradeLevel)">{{ row.gradeLevel }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="gradePoint" label="绩点" width="80" align="center" />
          <el-table-column prop="teacherName" label="授课教师" width="110" />
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { statsApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const role = computed(() => userStore.role)
const stats = ref({})
const recentScores = ref([])
const pieRef = ref()
const barRef = ref()
let charts = []

const levelType = (level) => {
  const map = { 优秀: 'success', 良好: '', 中等: 'warning', 及格: 'info', 不及格: 'danger' }
  return map[level] || 'info'
}

const adminCards = computed(() => [
  { label: '学院 / 专业', value: `${stats.value.collegeCount ?? '-'} / ${stats.value.majorCount ?? '-'}`, icon: 'School', color: '#2563eb' },
  { label: '班级 / 学生', value: `${stats.value.classCount ?? '-'} / ${stats.value.studentCount ?? '-'}`, icon: 'User', color: '#0891b2' },
  { label: '教师 / 课程', value: `${stats.value.teacherCount ?? '-'} / ${stats.value.courseCount ?? '-'}`, icon: 'Reading', color: '#7c3aed' },
  { label: '教学班 / 选课人次', value: `${stats.value.teachingClassCount ?? '-'} / ${stats.value.selectionCount ?? '-'}`, icon: 'Calendar', color: '#0d9488' },
  { label: '待审核成绩', value: stats.value.pendingAuditCount ?? '-', icon: 'Checked', color: '#ea580c' },
  { label: '待审核更正 / 复核', value: `${stats.value.pendingChangeCount ?? '-'} / ${stats.value.pendingReviewCount ?? '-'}`, icon: 'Bell', color: '#db2777' },
  { label: '已发布成绩人次', value: stats.value.scoreCount ?? '-', icon: 'Document', color: '#4f46e5' },
  { label: '总体平均分 / 及格率', value: `${stats.value.avgScore ?? '-'} / ${stats.value.passRate ?? '-'}%`, icon: 'TrendCharts', color: '#16a34a' }
])

const teacherCards = computed(() => [
  { label: '授课教学班', value: stats.value.teachingClassCount ?? '-', icon: 'Calendar', color: '#2563eb' },
  { label: '选课学生人次', value: stats.value.studentCount ?? '-', icon: 'User', color: '#0891b2' },
  { label: '已发布成绩平均分', value: stats.value.avgScore ?? '-', icon: 'TrendCharts', color: '#16a34a' },
  { label: '已发布成绩及格率', value: (stats.value.passRate ?? '-') + '%', icon: 'CircleCheck', color: '#ea580c' }
])

const studentCards = computed(() => [
  { label: '已修读课程', value: stats.value.courseCount ?? '-', icon: 'Reading', color: '#2563eb' },
  { label: '加权平均分', value: stats.value.weightedAvg ?? '-', icon: 'TrendCharts', color: '#0891b2' },
  { label: '平均绩点', value: stats.value.gpa ?? '-', icon: 'Medal', color: '#7c3aed' },
  { label: '已获学分', value: stats.value.earnedCredits ?? '-', icon: 'Collection', color: '#16a34a' },
  { label: '不及格课程', value: stats.value.failCount ?? '-', icon: 'Warning', color: '#dc2626' },
  { label: '优秀课程', value: stats.value.excellentCount ?? '-', icon: 'Star', color: '#d97706' }
])

const renderPie = (data) => {
  if (!pieRef.value) return
  const chart = echarts.init(pieRef.value)
  charts.push(chart)
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 人次（{d}%）' },
    legend: { bottom: 0 },
    color: ['#16a34a', '#2563eb', '#0891b2', '#f59e0b', '#ef4444'],
    series: [{
      type: 'pie',
      radius: ['42%', '68%'],
      center: ['50%', '45%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 人次' },
      data: data
    }]
  })
}

const renderBar = (names, values, color) => {
  if (!barRef.value) return
  const chart = echarts.init(barRef.value)
  charts.push(chart)
  chart.setOption({
    grid: { left: 50, right: 24, top: 24, bottom: 40 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: names, axisLabel: { interval: 0, rotate: names.length > 6 ? 20 : 0, color: '#64748b' } },
    yAxis: { type: 'value', name: '平均分', max: 100, color: '#64748b' },
    series: [{
      type: 'bar',
      barWidth: 32,
      data: values,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: color || '#2563eb' },
      label: { show: true, position: 'top', color: '#334155' }
    }]
  })
}

const resize = () => charts.forEach((c) => c && c.resize())

const loadData = async () => {
  try {
    if (role.value === 'ADMIN') {
      stats.value = await statsApi.overview()
      await nextTick()
      renderPie(stats.value.distribution || [])
      const top = (stats.value.topCourses || []).slice().reverse()
      renderBar(top.map((i) => i.courseName), top.map((i) => i.avgScore))
    } else if (role.value === 'TEACHER') {
      stats.value = await statsApi.teacherOverview()
      await nextTick()
      const classes = stats.value.classes || []
      renderBar(classes.map((i) => i.courseName), classes.map((i) => i.avgScore || 0), '#0d9488')
    } else {
      stats.value = await statsApi.studentOverview()
      const list = await statsApi.transcript()
      recentScores.value = list.slice(0, 5)
    }
  } catch (e) {
    // 错误已由拦截器提示
  }
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  charts.forEach((c) => c && c.dispose())
  charts = []
})
</script>

<style scoped>
.banner {
  background: linear-gradient(120deg, #1d4ed8, #3b82f6 60%, #60a5fa);
  color: #fff;
  border-radius: 14px;
  padding: 22px 26px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.banner-title {
  font-size: 22px;
  font-weight: 700;
}

.banner-sub {
  margin-top: 6px;
  font-size: 13px;
  opacity: 0.88;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 16px;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #0f172a;
}

.chart {
  height: 300px;
  width: 100%;
}
</style>
