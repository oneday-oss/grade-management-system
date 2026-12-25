<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">教师管理</div>
      <el-button type="primary" @click="openDialog()">新增教师</el-button>
    </div>
    <div class="filter-bar">
      <el-input v-model="query.keyword" placeholder="工号 / 姓名" clearable @keyup.enter="search" />
      <el-select v-model="query.collegeId" placeholder="全部学院" clearable>
        <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
    </div>
    <el-table :data="page.records" stripe>
      <el-table-column prop="teacherNo" label="工号" width="110" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="gender" label="性别" width="70" align="center" />
      <el-table-column prop="collegeName" label="所属学院" min-width="160" />
      <el-table-column prop="title" label="职称" width="100" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="190" />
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
                     layout="total, prev, pager, next" @change="load" />
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑教师' : '新增教师'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号" required><el-input v-model="form.teacherNo" :disabled="!!form.id" placeholder="如 T2013" /></el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio value="男">男</el-radio><el-radio value="女">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="所属学院" required>
          <el-select v-model="form.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width: 100%">
            <el-option label="教授" value="教授" /><el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" /><el-option label="助教" value="助教" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <div class="muted" style="font-size: 12px; padding-left: 90px">新增教师自动创建账号（用户名为小写工号，如 t2013），初始密码 123456。</div>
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
import { baseApi, teacherApi } from '../api'

const query = reactive({ keyword: '', collegeId: null, page: 1, size: 10 })
const page = reactive({ records: [], total: 0 })
const colleges = ref([])
const dialog = ref(false)
const form = reactive({ id: null, teacherNo: '', name: '', gender: '男', collegeId: null, title: '讲师', phone: '', email: '' })

const load = async () => {
  const data = await teacherApi.page({
    keyword: query.keyword || undefined,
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
const openDialog = (row) => {
  Object.assign(form, row ? { ...row } : { id: null, teacherNo: '', name: '', gender: '男', collegeId: null, title: '讲师', phone: '', email: '' })
  dialog.value = true
}
const save = async () => {
  if (!form.teacherNo || !form.name || !form.collegeId) return ElMessage.warning('请填写工号、姓名与学院')
  if (form.id) await teacherApi.update(form.id, form)
  else await teacherApi.add(form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
const resetPassword = async (row) => {
  await ElMessageBox.confirm(`将教师“${row.name}”的密码重置为 123456？`, '提示', { type: 'warning' })
  await teacherApi.resetPassword(row.id)
  ElMessage.success('密码已重置')
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除教师“${row.name}”吗？`, '提示', { type: 'warning' })
  await teacherApi.remove(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  colleges.value = await baseApi.colleges()
  load()
})
</script>
