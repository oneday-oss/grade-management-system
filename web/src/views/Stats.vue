<template>
  <div>
    <div class="page-card" style="margin-bottom: 16px">
      <div class="filter-bar" style="margin-bottom: 0">
        <el-select v-model="query.semesterId" placeholder="全部学期" clearable>
          <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
        </el-select>
        <el-select v-model="query.collegeId" placeholder="全部学院" clearable>
          <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
        </el-select>
        <el-select v-model="query.courseId" placeholder="全部课程" clearable filterable>
          <el-option v-for="c in courses" :key="c.id" :label="c.courseName" :value="c.id" />
        </el-select>
        <el-button type="primary" @click="load">统计查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card"><div class="stat-icon" style="background: #2563eb"><el-icon><Document /></el-icon></div><div><div class="stat-label">成绩记录（已发布）</div><div class="stat-value">{{ data.total ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #0891b2"><el-icon><TrendCharts /></el-icon></div><div><div class="stat-label">平均分</div><div class="stat-value">{{ data.avgScore ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #16a34a"><el-icon><CircleCheck /></el-icon></div><div><div class="stat-label">及格率</div><div class="stat-value">{{ data.passRate ?? '-' }}%</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #d97706"><el-icon><Star /></el-icon></div><div><div class="stat-label">优秀率</div><div class="stat-value">{{ data.excellentRate ?? '-' }}%</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #7c3aed"><el-icon><Medal /></el-icon></div><div><div class="stat-label">平均绩点</div><div class="stat-value">{{ data.gpaAvg ?? '-' }}</div></div></div>
      <div class="stat-card"><div class="stat-icon" style="background: #db2777"><el-icon><DataLine /></el-icon></div><div><div class="stat-label">最高分 / 最低分</div><div class="stat-value">{{ data.maxScore ?? '-' }} / {{ data.minScore ?? '-' }}</div></div></div>
    </div>

    <div class="chart-grid">
      <div class="page-card">
        <div class="chart-title">成绩等级分布</div>
        <div ref="pieRef" class="chart"></div>
      </div>
      <div class="page-card">
        <div class="chart-title">课程平均分对比（前 10 门）</div>
        <div ref="barRef" class="chart"></div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <div class="chart-title">课程成绩统计明细</div>
      <el-table :data="data.courses || []" stripe>
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="count" label="参考人次" width="100" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center" />
        <el-table-column prop="maxScore" label="最高分" width="90" align="center" />
        <el-table-column prop="minScore" label="最低分" width="90" align="center" />
        <el-table-column label="及格率" min-width="180">
          <template #default="{ row }">
            <el-progress :percentage="Number(row.passRate || 0)" :stroke-width="10" :color="row.passRate >= 80 ? '#16a34a' : row.passRate >= 60 ? '#f59e0b' : '#ef4444'" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import * as echarts from 'echarts'
import { baseApi, courseApi, statsApi } from '../api'

const query = reactive({ semesterId: null, collegeId: null, courseId: null })
const semesters = ref([])
const colleges = ref([])
const courses = ref([])
const data = ref({})
const pieRef = ref()
const barRef = ref()
let charts = []

const render = async () => {
  await nextTick()
  charts.forEach((c) => c && c.dispose())
  charts = []
  if (pieRef.value) {
    const pie = echarts.init(pieRef.value)
    charts.push(pie)
    pie.setOption({
      tooltip: { trigger: 'item', formatter: '{b}：{c} 人次（{d}%）' },
      legend: { bottom: 0 },
      color: ['#16a34a', '#2563eb', '#0891b2', '#f59e0b', '#ef4444'],
      series: [{
        type: 'pie',
        radius: ['42%', '68%'],
        center: ['50%', '45%'],
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b}\n{c} 人次' },
        data: (data.value.distribution || []).map((i) => ({ name: i.name, value: i.count }))
      }]
    })
  }
  if (barRef.value) {
    const list = (data.value.courses || []).slice(0, 10)
    const bar = echarts.init(barRef.value)
    charts.push(bar)
    bar.setOption({
      grid: { left: 50, right: 24, top: 24, bottom: 64 },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: list.map((i) => i.courseName), axisLabel: { interval: 0, rotate: 28, color: '#64748b' } },
      yAxis: { type: 'value', name: '平均分', max: 100 },
      series: [{ type: 'bar', barWidth: 26, data: list.map((i) => i.avgScore), itemStyle: { color: '#2563eb', borderRadius: [6, 6, 0, 0] }, label: { show: true, position: 'top' } }]
    })
  }
}

const load = async () => {
  data.value = await statsApi.overall({
    semesterId: query.semesterId || undefined,
    collegeId: query.collegeId || undefined,
    courseId: query.courseId || undefined
  })
  render()
}
const reset = () => {
  Object.assign(query, { semesterId: null, collegeId: null, courseId: null })
  load()
}
const resize = () => charts.forEach((c) => c && c.resize())

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  colleges.value = await baseApi.colleges()
  courses.value = await courseApi.options()
  await load()
  window.addEventListener('resize', resize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  charts.forEach((c) => c && c.dispose())
})
</script>

<style scoped>
.chart-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
  gap: 16px;
}
.chart-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 10px;
}
.chart {
  height: 320px;
}
</style>
