<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">教学班管理</div>
      <el-button type="primary" @click="openDialog()">新增教学班</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="教学班 / 课程 / 教师" clearable @keyup.enter="search" />
      <el-select v-model="query.semesterId" placeholder="全部学期" clearable>
        <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
      </el-select>
      <el-select v-model="query.status" placeholder="全部状态" clearable>
        <el-option v-for="(t, i) in statusOptions" :key="i" :label="t.label" :value="i" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <el-table :data="page.records" stripe>
      <el-table-column prop="tcCode" label="教学班编号" width="150" />
      <el-table-column prop="courseName" label="课程" min-width="150" />
      <el-table-column prop="className" label="教学班名称" min-width="170" />
      <el-table-column prop="teacherName" label="授课教师" width="100" />
      <el-table-column prop="semesterName" label="学期" min-width="160" />
      <el-table-column label="上课时间" width="170">
        <template #default="{ row }">周{{ weekdayText[row.weekday] }} 第{{ row.period }}节 · {{ row.classroom }}</template>
      </el-table-column>
      <el-table-column label="成绩占比" width="140">
        <template #default="{ row }">{{ num(row.regularRatio) }}% + {{ num(row.midtermRatio) }}% + {{ num(row.finalRatio) }}%</template>
      </el-table-column>
      <el-table-column label="选课人数" width="140">
        <template #default="{ row }">
          <el-progress :percentage="Math.min(100, Math.round(row.selectedCount * 100 / row.capacity))"
                       :stroke-width="8" :format="() => row.selectedCount + ' / ' + row.capacity" />
        </template>
      </el-table-column>
      <el-table-column label="状态" width="95" align="center">
        <template #default="{ row }"><el-tag size="small" :type="statusTag[row.status]">{{ statusOptions[row.status].label }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-dropdown style="margin: 0 8px" @command="(cmd) => changeStatus(row, cmd)">
            <el-button link type="warning">状态<el-icon><ArrowDown /></el-icon></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="(t, i) in statusOptions" :key="i" :command="i" :disabled="i === row.status || (row.status >= 3 && i < 3)">{{ t.label }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next, sizes" @change="load" />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑教学班' : '新增教学班'" width="640px">
      <el-form :model="form" label-width="95px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="课程" required>
              <el-select v-model="form.courseId" style="width: 100%" filterable>
                <el-option v-for="c in courses" :key="c.id" :label="`${c.courseNo} ${c.courseName}`" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="授课教师" required>
              <el-select v-model="form.teacherId" style="width: 100%" filterable>
                <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.teacherNo}）`" :value="t.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="学期" required>
              <el-select v-model="form.semesterId" style="width: 100%">
                <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教学班名称"><el-input v-model="form.className" placeholder="留空则自动生成" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="上课星期" required>
              <el-select v-model="form.weekday" style="width: 100%">
                <el-option v-for="(t, i) in weekdayOptions" :key="i" :label="t" :value="i" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上课节次" required>
              <el-select v-model="form.period" style="width: 100%">
                <el-option v-for="p in periodOptions" :key="p" :label="p" :value="p" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="上课教室" required><el-input v-model="form.classroom" placeholder="如 教1-302" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="选课容量" required><el-input-number v-model="form.capacity" :min="1" :max="300" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="成绩占比" required>
          <div class="ratio-row">
            <span>平时</span><el-input-number v-model="form.regularRatio" :min="0" :max="100" :step="5" />
            <span>%　期中</span><el-input-number v-model="form.midtermRatio" :min="0" :max="100" :step="5" />
            <span>%　期末</span><el-input-number v-model="form.finalRatio" :min="0" :max="100" :step="5" />
            <span>%</span>
            <el-tag :type="ratioSum === 100 ? 'success' : 'danger'" size="small">合计 {{ ratioSum }}%</el-tag>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { baseApi, courseApi, teacherApi, tcApi } from '../api'

const weekdayText = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六', 7: '日' }
const weekdayOptions = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
const periodOptions = ['1-2节', '3-4节', '5-6节', '7-8节', '9-10节']
const statusOptions = [
  { label: '未开放', tag: 'info' },
  { label: '选课中', tag: 'success' },
  { label: '已截止', tag: 'warning' },
  { label: '已结课', tag: '' },
  { label: '已归档', tag: 'info' }
]
const statusTag = { 0: 'info', 1: 'success', 2: 'warning', 3: 'primary', 4: 'info' }

const query = reactive({ keyword: '', semesterId: null, status: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const semesters = ref([])
const courses = ref([])
const teachers = ref([])
const dialog = ref(false)
const form = reactive({
  id: null, courseId: null, teacherId: null, semesterId: null, className: '',
  weekday: 1, period: '1-2节', classroom: '', capacity: 40,
  regularRatio: 30, midtermRatio: 20, finalRatio: 50
})
const ratioSum = computed(() => Number(form.regularRatio || 0) + Number(form.midtermRatio || 0) + Number(form.finalRatio || 0))

const num = (v) => Number(v || 0)
const load = async () => {
  const data = await tcApi.page({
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
const openDialog = (row) => {
  if (row) {
    Object.assign(form, { ...row })
  } else {
    const current = semesters.value.find((s) => s.isCurrent === 1)
    Object.assign(form, {
      id: null, courseId: null, teacherId: null, semesterId: current ? current.id : null, className: '',
      weekday: 1, period: '1-2节', classroom: '', capacity: 40, regularRatio: 30, midtermRatio: 20, finalRatio: 50
    })
  }
  dialog.value = true
}
const save = async () => {
  if (!form.courseId || !form.teacherId || !form.semesterId || !form.classroom) return ElMessage.warning('请填写完整信息')
  if (ratioSum.value !== 100) return ElMessage.warning('平时、期中、期末成绩占比之和必须等于 100%')
  if (form.id) await tcApi.update(form.id, form)
  else await tcApi.add(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
const changeStatus = async (row, status) => {
  if (status === row.status) return
  await ElMessageBox.confirm(`将教学班“${row.className}”状态改为“${statusOptions[status].label}”？`, '提示', { type: 'warning' })
  await tcApi.updateStatus(row.id, status)
  ElMessage.success('状态已更新')
  load()
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除教学班“${row.className}”吗？`, '提示', { type: 'warning' })
  await tcApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  semesters.value = await baseApi.semesters()
  courses.value = await courseApi.options()
  teachers.value = await teacherApi.options()
  load()
})
</script>

<style scoped>
.ratio-row {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.ratio-row .el-input-number {
  width: 94px;
}
</style>
