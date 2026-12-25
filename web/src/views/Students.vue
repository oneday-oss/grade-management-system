<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">学生管理</div>
      <el-button type="primary" @click="openDialog()">新增学生</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="学号 / 姓名 / 班级" clearable @keyup.enter="search" />
      <el-select v-model="query.collegeId" placeholder="全部学院" clearable @change="onCollegeChange">
        <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
      </el-select>
      <el-select v-model="query.majorId" placeholder="全部专业" clearable>
        <el-option v-for="m in majorOptions" :key="m.id" :label="m.majorName" :value="m.id" />
      </el-select>
      <el-select v-model="query.classId" placeholder="全部班级" clearable>
        <el-option v-for="c in classOptions" :key="c.id" :label="c.className" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="resetQuery">重置</el-button>
    </div>

    <el-table :data="page.records" stripe>
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" align="center" />
      <el-table-column prop="className" label="班级" min-width="150" />
      <el-table-column prop="majorName" label="专业" min-width="150" />
      <el-table-column prop="enrollmentYear" label="入学年份" width="95" align="center" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="190" show-overflow-tooltip />
      <el-table-column label="学籍状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '在读' : row.status === 2 ? '休学' : '毕业' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination-bar">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="page.total"
                     layout="total, prev, pager, next, sizes" @change="load" />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑学生' : '新增学生'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号" required><el-input v-model="form.studentNo" :disabled="!!form.id" placeholder="10 位学号，如 1120240049" /></el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio value="男">男</el-radio><el-radio value="女">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="班级" required>
          <el-select v-model="form.classId" style="width: 100%" filterable>
            <el-option v-for="c in classOptions" :key="c.id" :label="`${c.className}（${c.majorName}）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份" required><el-input-number v-model="form.enrollmentYear" :min="2020" :max="2030" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="学籍状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="在读" :value="1" /><el-option label="休学" :value="2" /><el-option label="毕业" :value="3" />
          </el-select>
        </el-form-item>
        <div class="muted" style="font-size: 12px; padding-left: 90px">新增学生时自动创建登录账号，用户名为学号，初始密码 123456。</div>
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
import { baseApi, studentApi } from '../api'

const query = reactive({ keyword: '', collegeId: null, majorId: null, classId: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const colleges = ref([])
const majorOptions = ref([])
const classOptions = ref([])
const dialog = ref(false)
const form = reactive({ id: null, studentNo: '', name: '', gender: '男', classId: null, enrollmentYear: 2026, phone: '', email: '', status: 1 })

const load = async () => {
  const data = await studentApi.page({
    keyword: query.keyword || undefined,
    classId: query.classId || undefined,
    majorId: query.majorId || undefined,
    collegeId: query.collegeId || undefined,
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
const resetQuery = () => {
  Object.assign(query, { keyword: '', collegeId: null, majorId: null, classId: null, page: 1 })
  load()
}
const onCollegeChange = async () => {
  query.majorId = null
  query.classId = null
  majorOptions.value = await baseApi.majors({ collegeId: query.collegeId || undefined })
}
const openDialog = (row) => {
  Object.assign(form, row ? { ...row } : { id: null, studentNo: '', name: '', gender: '男', classId: null, enrollmentYear: 2026, phone: '', email: '', status: 1 })
  dialog.value = true
}
const save = async () => {
  if (!form.studentNo || !form.name || !form.classId) return ElMessage.warning('请填写学号、姓名与班级')
  if (form.id) await studentApi.update(form.id, form)
  else await studentApi.add(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
const resetPassword = async (row) => {
  await ElMessageBox.confirm(`将学生“${row.name}”的密码重置为 123456？`, '提示', { type: 'warning' })
  await studentApi.resetPassword(row.id)
  ElMessage.success('密码已重置')
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除学生“${row.name}”吗？`, '提示', { type: 'warning' })
  await studentApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  colleges.value = await baseApi.colleges()
  majorOptions.value = await baseApi.majors()
  classOptions.value = await baseApi.classOptions()
  load()
})
</script>
