<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">课程管理</div>
      <el-button type="primary" @click="openDialog()">新增课程</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="课程编号 / 课程名称" clearable @keyup.enter="search" />
      <el-select v-model="query.collegeId" placeholder="开课学院" clearable>
        <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
      </el-select>
      <el-select v-model="query.courseType" placeholder="课程性质" clearable>
        <el-option label="必修" value="必修" /><el-option label="选修" value="选修" /><el-option label="限选" value="限选" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>
    <el-table :data="page.records" stripe>
      <el-table-column prop="courseNo" label="课程编号" width="100" />
      <el-table-column prop="courseName" label="课程名称" min-width="160" />
      <el-table-column prop="collegeName" label="开课学院" min-width="140" />
      <el-table-column prop="credit" label="学分" width="80" align="center" />
      <el-table-column prop="hours" label="学时" width="80" align="center" />
      <el-table-column prop="courseType" label="性质" width="80" align="center">
        <template #default="{ row }"><el-tag size="small" :type="row.courseType === '必修' ? '' : 'success'">{{ row.courseType }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="description" label="课程简介" min-width="220" show-overflow-tooltip />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next, sizes" @change="load" />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑课程' : '新增课程'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程编号" required><el-input v-model="form.courseNo" /></el-form-item>
        <el-form-item label="课程名称" required><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="开课学院" required>
          <el-select v-model="form.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学分" required><el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" :precision="1" /></el-form-item>
        <el-form-item label="学时" required><el-input-number v-model="form.hours" :min="8" :max="128" :step="2" /></el-form-item>
        <el-form-item label="课程性质">
          <el-radio-group v-model="form.courseType"><el-radio value="必修">必修</el-radio><el-radio value="选修">选修</el-radio><el-radio value="限选">限选</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="课程简介"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { baseApi, courseApi } from '../api'

const query = reactive({ keyword: '', collegeId: null, courseType: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const colleges = ref([])
const dialog = ref(false)
const form = reactive({ id: null, courseNo: '', courseName: '', collegeId: null, credit: 3, hours: 48, courseType: '必修', description: '' })

const load = async () => {
  const data = await courseApi.page({
    keyword: query.keyword || undefined,
    collegeId: query.collegeId || undefined,
    courseType: query.courseType || undefined,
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
  Object.assign(form, row ? { ...row } : { id: null, courseNo: '', courseName: '', collegeId: null, credit: 3, hours: 48, courseType: '必修', description: '' })
  dialog.value = true
}
const save = async () => {
  if (!form.courseNo || !form.courseName || !form.collegeId) return ElMessage.warning('请填写完整信息')
  if (form.id) await courseApi.update(form.id, form)
  else await courseApi.add(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除课程“${row.courseName}”吗？`, '提示', { type: 'warning' })
  await courseApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  colleges.value = await baseApi.colleges()
  load()
})
</script>
