<template>
  <div class="page-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="选课中心" name="available">
        <div class="filter-bar">
          <el-input v-model="query.keyword" placeholder="课程名称 / 教师 / 教学班" clearable @keyup.enter="searchAvailable" style="width: 260px" />
          <el-button type="primary" @click="searchAvailable">搜索</el-button>
          <span class="muted">当前学期：{{ currentSemesterName }}（仅显示选课中的教学班）</span>
        </div>
        <div v-if="!available.records.length" class="empty">
          <el-empty description="当前没有可选的教学班" />
        </div>
        <el-row :gutter="16">
          <el-col v-for="tc in available.records" :key="tc.id" :xs="24" :sm="12" :lg="8" style="margin-bottom: 16px">
            <div class="course-card">
              <div class="card-top">
                <el-tag size="small" :type="tc.courseType === '必修' ? '' : 'success'">{{ tc.courseType }}</el-tag>
                <span class="credit">{{ tc.credit }} 学分</span>
              </div>
              <div class="course-name">{{ tc.courseName }}</div>
              <div class="course-no">{{ tc.courseNo }} · {{ tc.tcCode }}</div>
              <div class="info-line"><el-icon><User /></el-icon> {{ tc.teacherName }}　<span class="muted">{{ tc.collegeName }}</span></div>
              <div class="info-line"><el-icon><Clock /></el-icon> 周{{ weekdayText[tc.weekday] }} 第{{ tc.period }}节 · {{ tc.classroom }}</div>
              <div class="info-line"><el-icon><OfficeBuilding /></el-icon> {{ tc.className }}</div>
              <div class="capacity">
                <span class="muted">已选 {{ tc.selectedCount }} / {{ tc.capacity }} 人</span>
                <el-progress :percentage="Math.min(100, Math.round(tc.selectedCount * 100 / tc.capacity))" :show-text="false" :stroke-width="6"
                             :color="tc.selectedCount >= tc.capacity ? '#ef4444' : '#2563eb'" style="flex: 1" />
              </div>
              <el-button v-if="tc.selected" type="success" plain disabled style="width: 100%">已选此教学班</el-button>
              <el-button v-else-if="tc.selectedCount >= tc.capacity" type="danger" plain disabled style="width: 100%">名额已满</el-button>
              <el-button v-else type="primary" style="width: 100%" @click="doSelect(tc)">立即选课</el-button>
            </div>
          </el-col>
        </el-row>
        <div class="pagination-bar">
          <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="available.total"
                         layout="total, prev, pager, next" @change="loadAvailable" />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的课表" name="my">
        <div class="filter-bar">
          <el-select v-model="myQuery.semesterId" placeholder="全部学期" clearable style="width: 210px" @change="loadMy">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
          <el-input v-model="myQuery.keyword" placeholder="课程名称 / 教师" clearable style="width: 200px" @keyup.enter="loadMy" />
          <el-button type="primary" @click="loadMy">查询</el-button>
        </div>
        <el-table :data="myList" stripe>
          <el-table-column prop="courseNo" label="课程编号" width="100" />
          <el-table-column prop="courseName" label="课程名称" min-width="150" />
          <el-table-column prop="credit" label="学分" width="75" align="center" />
          <el-table-column prop="courseType" label="性质" width="80" align="center" />
          <el-table-column prop="teacherName" label="授课教师" width="95" />
          <el-table-column prop="semesterName" label="学期" min-width="160" />
          <el-table-column prop="tcName" label="教学班" min-width="150" show-overflow-tooltip />
          <el-table-column label="上课时间" width="170">
            <template #default="{ row }">周{{ weekdayText[row.weekday] }} 第{{ row.period }}节 · {{ row.classroom }}</template>
          </el-table-column>
          <el-table-column label="选课时间" width="150">
            <template #default="{ row }">{{ formatTime(row.selectTime) }}</template>
          </el-table-column>
          <el-table-column label="成绩" width="80" align="center">
            <template #default="{ row }">
              <span v-if="row.scoreStatus === 2"><b>{{ row.totalScore }}</b></span>
              <span v-else class="muted">未出</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90" fixed="right">
            <template #default="{ row }">
              <el-button link type="danger" @click="doDrop(row)">退选</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { baseApi, selectionApi, tcApi } from '../api'

const weekdayText = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六', 7: '日' }
const tab = ref('available')
const semesters = ref([])
const currentSemesterName = ref('未设置')
const query = reactive({ keyword: '', page: 1, size: 9 })
const available = reactive({ records: [], total: 0 })
const myQuery = reactive({ semesterId: null, keyword: '' })
const myList = ref([])
const formatTime = (t) => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')

const loadAvailable = async () => {
  const data = await tcApi.available({ keyword: query.keyword || undefined, page: query.page, size: query.size })
  available.records = data.records
  available.total = data.total
}
const searchAvailable = () => {
  query.page = 1
  loadAvailable()
}
const loadMy = async () => {
  myList.value = await selectionApi.my({
    semesterId: myQuery.semesterId || undefined,
    keyword: myQuery.keyword || undefined
  })
}
const doSelect = async (tc) => {
  try {
    await ElMessageBox.confirm(`确定选修“${tc.courseName}（${tc.className}）”吗？上课时间：周${weekdayText[tc.weekday]} 第${tc.period}节。`, '确认选课', { type: 'info' })
  } catch (e) {
    return
  }
  await selectionApi.select(tc.id)
  ElMessage.success('选课成功')
  loadAvailable()
  loadMy()
}
const doDrop = async (row) => {
  try {
    await ElMessageBox.confirm(`确定退选“${row.courseName}”吗？`, '确认退选', { type: 'warning' })
  } catch (e) {
    return
  }
  await selectionApi.drop(row.id)
  ElMessage.success('退选成功')
  loadAvailable()
  loadMy()
}

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  const current = semesters.value.find((s) => s.isCurrent === 1)
  if (current) {
    currentSemesterName.value = current.semesterName
    myQuery.semesterId = current.id
  }
  loadAvailable()
  loadMy()
})
</script>

<style scoped>
.course-card {
  border: 1px solid #e6edf7;
  border-radius: 12px;
  padding: 16px;
  background: #fff;
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.04);
  display: flex;
  flex-direction: column;
  gap: 8px;
  height: 100%;
  transition: transform 0.2s, box-shadow 0.2s;
}
.course-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.12);
}
.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.credit {
  color: #2563eb;
  font-weight: 600;
  font-size: 13px;
}
.course-name {
  font-size: 17px;
  font-weight: 700;
  color: #0f172a;
}
.course-no {
  font-size: 12px;
  color: #94a3b8;
}
.info-line {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #334155;
}
.capacity {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  margin: 4px 0;
}
.empty {
  padding: 20px 0;
}
</style>
