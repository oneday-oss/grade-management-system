<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">基础数据</div>
    </div>
    <el-tabs v-model="tab" @tab-change="loadTab">
      <!-- 学院 -->
      <el-tab-pane label="学院管理" name="college">
        <div class="filter-bar">
          <el-button type="primary" @click="openCollege()">新增学院</el-button>
        </div>
        <el-table :data="colleges" stripe>
          <el-table-column prop="collegeCode" label="学院编码" width="110" />
          <el-table-column prop="collegeName" label="学院名称" min-width="180" />
          <el-table-column prop="dean" label="院长" width="110" />
          <el-table-column prop="phone" label="办公电话" width="150" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCollege(row)">编辑</el-button>
              <el-button link type="danger" @click="removeCollege(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 专业 -->
      <el-tab-pane label="专业管理" name="major">
        <div class="filter-bar">
          <el-select v-model="majorQuery.collegeId" placeholder="全部学院" clearable @change="loadMajors">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
          <el-button type="primary" @click="openMajor()">新增专业</el-button>
        </div>
        <el-table :data="majors" stripe>
          <el-table-column prop="majorCode" label="专业代码" width="110" />
          <el-table-column prop="majorName" label="专业名称" min-width="170" />
          <el-table-column prop="collegeName" label="所属学院" min-width="150" />
          <el-table-column prop="degreeType" label="学位类型" width="120" />
          <el-table-column prop="duration" label="学制" width="80" align="center" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openMajor(row)">编辑</el-button>
              <el-button link type="danger" @click="removeMajor(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 班级 -->
      <el-tab-pane label="班级管理" name="class">
        <div class="filter-bar">
          <el-input v-model="classQuery.keyword" placeholder="班级名称 / 编号" clearable @keyup.enter="searchClass" />
          <el-select v-model="classQuery.collegeId" placeholder="全部学院" clearable @change="onClassCollegeChange">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
          <el-select v-model="classQuery.majorId" placeholder="全部专业" clearable>
            <el-option v-for="m in classMajorOptions" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
          <el-button type="primary" @click="searchClass">查询</el-button>
          <el-button @click="openClass()">新增班级</el-button>
        </div>
        <el-table :data="classPage.records" stripe>
          <el-table-column prop="classNo" label="班级编号" width="110" />
          <el-table-column prop="className" label="班级名称" min-width="160" />
          <el-table-column prop="majorName" label="专业" min-width="150" />
          <el-table-column prop="collegeName" label="学院" min-width="140" />
          <el-table-column prop="gradeYear" label="入学年份" width="100" align="center" />
          <el-table-column prop="counselor" label="辅导员" width="100" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openClass(row)">编辑</el-button>
              <el-button link type="danger" @click="removeClass(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-bar">
          <el-pagination v-model:current-page="classQuery.page" v-model:page-size="classQuery.size"
                         :total="classPage.total" layout="total, prev, pager, next, sizes" @change="loadClasses" />
        </div>
      </el-tab-pane>

      <!-- 学期 -->
      <el-tab-pane label="学期管理" name="semester">
        <div class="filter-bar">
          <el-button type="primary" @click="openSemester()">新增学期</el-button>
        </div>
        <el-table :data="semesters" stripe>
          <el-table-column prop="semesterCode" label="学期编码" width="130" />
          <el-table-column prop="semesterName" label="学期名称" min-width="200" />
          <el-table-column prop="startDate" label="开始日期" width="120" />
          <el-table-column prop="endDate" label="结束日期" width="120" />
          <el-table-column label="当前学期" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isCurrent === 1" type="success" size="small">当前</el-tag>
              <span v-else class="muted">-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="230" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openSemester(row)">编辑</el-button>
              <el-button v-if="row.isCurrent !== 1" link type="success" @click="setCurrent(row)">设为当前</el-button>
              <el-button link type="danger" @click="removeSemester(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 学院弹窗 -->
    <el-dialog v-model="collegeDialog" :title="collegeForm.id ? '编辑学院' : '新增学院'" width="460px">
      <el-form :model="collegeForm" label-width="90px">
        <el-form-item label="学院编码" required><el-input v-model="collegeForm.collegeCode" /></el-form-item>
        <el-form-item label="学院名称" required><el-input v-model="collegeForm.collegeName" /></el-form-item>
        <el-form-item label="院长"><el-input v-model="collegeForm.dean" /></el-form-item>
        <el-form-item label="办公电话"><el-input v-model="collegeForm.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="collegeDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCollege">保存</el-button>
      </template>
    </el-dialog>

    <!-- 专业弹窗 -->
    <el-dialog v-model="majorDialog" :title="majorForm.id ? '编辑专业' : '新增专业'" width="480px">
      <el-form :model="majorForm" label-width="90px">
        <el-form-item label="专业代码" required><el-input v-model="majorForm.majorCode" /></el-form-item>
        <el-form-item label="专业名称" required><el-input v-model="majorForm.majorName" /></el-form-item>
        <el-form-item label="所属学院" required>
          <el-select v-model="majorForm.collegeId" style="width: 100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.collegeName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学位类型"><el-input v-model="majorForm.degreeType" placeholder="如：工学学士" /></el-form-item>
        <el-form-item label="学制（年）"><el-input-number v-model="majorForm.duration" :min="2" :max="8" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="majorDialog = false">取消</el-button>
        <el-button type="primary" @click="saveMajor">保存</el-button>
      </template>
    </el-dialog>

    <!-- 班级弹窗 -->
    <el-dialog v-model="classDialog" :title="classForm.id ? '编辑班级' : '新增班级'" width="480px">
      <el-form :model="classForm" label-width="90px">
        <el-form-item label="班级编号" required><el-input v-model="classForm.classNo" placeholder="如 RJ2401" /></el-form-item>
        <el-form-item label="班级名称" required><el-input v-model="classForm.className" placeholder="如 软件工程2024级1班" /></el-form-item>
        <el-form-item label="所属专业" required>
          <el-select v-model="classForm.majorId" style="width: 100%">
            <el-option v-for="m in majorsAll" :key="m.id" :label="`${m.majorName}（${m.collegeName}）`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份" required><el-input-number v-model="classForm.gradeYear" :min="2020" :max="2030" /></el-form-item>
        <el-form-item label="辅导员"><el-input v-model="classForm.counselor" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classDialog = false">取消</el-button>
        <el-button type="primary" @click="saveClass">保存</el-button>
      </template>
    </el-dialog>

    <!-- 学期弹窗 -->
    <el-dialog v-model="semesterDialog" :title="semesterForm.id ? '编辑学期' : '新增学期'" width="480px">
      <el-form :model="semesterForm" label-width="90px">
        <el-form-item label="学期编码" required><el-input v-model="semesterForm.semesterCode" placeholder="如 2026-2027-2" /></el-form-item>
        <el-form-item label="学期名称" required><el-input v-model="semesterForm.semesterName" placeholder="如 2026-2027学年第二学期" /></el-form-item>
        <el-form-item label="开始日期" required>
          <el-date-picker v-model="semesterForm.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" required>
          <el-date-picker v-model="semesterForm.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="semesterDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSemester">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { baseApi } from '../api'

const tab = ref('college')
const colleges = ref([])
const majors = ref([])
const majorsAll = ref([])
const semesters = ref([])
const majorQuery = reactive({ collegeId: null })
const classPage = reactive({ records: [], total: 0 })
const classQuery = reactive({ keyword: '', collegeId: null, majorId: null, page: 1, size: 10 })
const classMajorOptions = ref([])

const collegeDialog = ref(false)
const collegeForm = reactive({ id: null, collegeCode: '', collegeName: '', dean: '', phone: '' })
const majorDialog = ref(false)
const majorForm = reactive({ id: null, majorCode: '', majorName: '', collegeId: null, degreeType: '', duration: 4 })
const classDialog = ref(false)
const classForm = reactive({ id: null, classNo: '', className: '', majorId: null, gradeYear: 2026, counselor: '' })
const semesterDialog = ref(false)
const semesterForm = reactive({ id: null, semesterCode: '', semesterName: '', startDate: '', endDate: '' })

const loadColleges = async () => {
  colleges.value = await baseApi.colleges()
}

const loadMajors = async () => {
  majors.value = await baseApi.majors({ collegeId: majorQuery.collegeId || undefined })
  if (!majorQuery.collegeId) majorsAll.value = majors.value
}

const loadAllMajors = async () => {
  majorsAll.value = await baseApi.majors()
}

const loadClassMajorOptions = async () => {
  classMajorOptions.value = await baseApi.majors({ collegeId: classQuery.collegeId || undefined })
}

const onClassCollegeChange = () => {
  classQuery.majorId = null
  loadClassMajorOptions()
}

const loadClasses = async () => {
  const data = await baseApi.classes({
    keyword: classQuery.keyword || undefined,
    majorId: classQuery.majorId || undefined,
    collegeId: classQuery.collegeId || undefined,
    page: classQuery.page,
    size: classQuery.size
  })
  classPage.records = data.records
  classPage.total = data.total
}
const searchClass = () => {
  classQuery.page = 1
  loadClasses()
}

const loadSemesters = async () => {
  semesters.value = await baseApi.semesters()
}

const loadTab = (name) => {
  if (name === 'college') loadColleges()
  if (name === 'major') loadMajors()
  if (name === 'class') {
    loadClassMajorOptions()
    loadClasses()
  }
  if (name === 'semester') loadSemesters()
}

// 学院
const openCollege = (row) => {
  Object.assign(collegeForm, row ? { ...row } : { id: null, collegeCode: '', collegeName: '', dean: '', phone: '' })
  collegeDialog.value = true
}
const saveCollege = async () => {
  if (!collegeForm.collegeCode || !collegeForm.collegeName) return ElMessage.warning('请填写学院编码和名称')
  if (collegeForm.id) await baseApi.updateCollege(collegeForm.id, collegeForm)
  else await baseApi.addCollege(collegeForm)
  ElMessage.success('保存成功')
  collegeDialog.value = false
  loadColleges()
}
const removeCollege = async (row) => {
  await ElMessageBox.confirm(`确定删除学院“${row.collegeName}”吗？`, '提示', { type: 'warning' })
  await baseApi.deleteCollege(row.id)
  ElMessage.success('删除成功')
  loadColleges()
}

// 专业
const openMajor = (row) => {
  Object.assign(majorForm, row ? { ...row } : { id: null, majorCode: '', majorName: '', collegeId: null, degreeType: '工学学士', duration: 4 })
  majorDialog.value = true
}
const saveMajor = async () => {
  if (!majorForm.majorCode || !majorForm.majorName || !majorForm.collegeId) return ElMessage.warning('请填写完整信息')
  if (majorForm.id) await baseApi.updateMajor(majorForm.id, majorForm)
  else await baseApi.addMajor(majorForm)
  ElMessage.success('保存成功')
  majorDialog.value = false
  loadMajors()
  loadAllMajors()
}
const removeMajor = async (row) => {
  await ElMessageBox.confirm(`确定删除专业“${row.majorName}”吗？`, '提示', { type: 'warning' })
  await baseApi.deleteMajor(row.id)
  ElMessage.success('删除成功')
  loadMajors()
  loadAllMajors()
}

// 班级
const openClass = (row) => {
  Object.assign(classForm, row ? { ...row } : { id: null, classNo: '', className: '', majorId: null, gradeYear: 2026, counselor: '' })
  classDialog.value = true
}
const saveClass = async () => {
  if (!classForm.classNo || !classForm.className || !classForm.majorId) return ElMessage.warning('请填写完整信息')
  if (classForm.id) await baseApi.updateClass(classForm.id, classForm)
  else await baseApi.addClass(classForm)
  ElMessage.success('保存成功')
  classDialog.value = false
  loadClasses()
}
const removeClass = async (row) => {
  await ElMessageBox.confirm(`确定删除班级“${row.className}”吗？`, '提示', { type: 'warning' })
  await baseApi.deleteClass(row.id)
  ElMessage.success('删除成功')
  loadClasses()
}

// 学期
const openSemester = (row) => {
  Object.assign(semesterForm, row ? { ...row } : { id: null, semesterCode: '', semesterName: '', startDate: '', endDate: '' })
  semesterDialog.value = true
}
const saveSemester = async () => {
  if (!semesterForm.semesterCode || !semesterForm.semesterName || !semesterForm.startDate || !semesterForm.endDate) {
    return ElMessage.warning('请填写完整信息')
  }
  if (semesterForm.id) await baseApi.updateSemester(semesterForm.id, semesterForm)
  else await baseApi.addSemester(semesterForm)
  ElMessage.success('保存成功')
  semesterDialog.value = false
  loadSemesters()
}
const setCurrent = async (row) => {
  await ElMessageBox.confirm(`将“${row.semesterName}”设为当前学期？`, '提示', { type: 'warning' })
  await baseApi.setCurrentSemester(row.id)
  ElMessage.success('设置成功')
  loadSemesters()
}
const removeSemester = async (row) => {
  await ElMessageBox.confirm(`确定删除学期“${row.semesterName}”吗？`, '提示', { type: 'warning' })
  await baseApi.deleteSemester(row.id)
  ElMessage.success('删除成功')
  loadSemesters()
}

onMounted(async () => {
  await Promise.all([loadColleges(), loadAllMajors()])
  loadMajors()
  loadSemesters()
})
</script>
