import request from './request'

export const authApi = {
  captcha: () => request.get('/auth/captcha'),
  login: (data) => request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  info: () => request.get('/auth/info'),
  changePassword: (data) => request.put('/auth/password', data)
}

export const baseApi = {
  colleges: () => request.get('/base/colleges'),
  addCollege: (data) => request.post('/base/colleges', data),
  updateCollege: (id, data) => request.put(`/base/colleges/${id}`, data),
  deleteCollege: (id) => request.delete(`/base/colleges/${id}`),
  majors: (params) => request.get('/base/majors', { params }),
  addMajor: (data) => request.post('/base/majors', data),
  updateMajor: (id, data) => request.put(`/base/majors/${id}`, data),
  deleteMajor: (id) => request.delete(`/base/majors/${id}`),
  classes: (params) => request.get('/base/classes', { params }),
  classOptions: (params) => request.get('/base/classes/options', { params }),
  addClass: (data) => request.post('/base/classes', data),
  updateClass: (id, data) => request.put(`/base/classes/${id}`, data),
  deleteClass: (id) => request.delete(`/base/classes/${id}`),
  semesters: () => request.get('/base/semesters'),
  addSemester: (data) => request.post('/base/semesters', data),
  updateSemester: (id, data) => request.put(`/base/semesters/${id}`, data),
  deleteSemester: (id) => request.delete(`/base/semesters/${id}`),
  setCurrentSemester: (id) => request.put(`/base/semesters/${id}/current`)
}

export const studentApi = {
  page: (params) => request.get('/students', { params }),
  options: (params) => request.get('/students/options', { params }),
  add: (data) => request.post('/students', data),
  update: (id, data) => request.put(`/students/${id}`, data),
  remove: (id) => request.delete(`/students/${id}`),
  resetPassword: (id) => request.put(`/students/${id}/reset-password`)
}

export const teacherApi = {
  page: (params) => request.get('/teachers', { params }),
  options: () => request.get('/teachers/options'),
  add: (data) => request.post('/teachers', data),
  update: (id, data) => request.put(`/teachers/${id}`, data),
  remove: (id) => request.delete(`/teachers/${id}`),
  resetPassword: (id) => request.put(`/teachers/${id}/reset-password`)
}

export const courseApi = {
  page: (params) => request.get('/courses', { params }),
  options: () => request.get('/courses/options'),
  add: (data) => request.post('/courses', data),
  update: (id, data) => request.put(`/courses/${id}`, data),
  remove: (id) => request.delete(`/courses/${id}`)
}

export const tcApi = {
  page: (params) => request.get('/teaching-classes', { params }),
  available: (params) => request.get('/teaching-classes/available', { params }),
  detail: (id) => request.get(`/teaching-classes/${id}`),
  add: (data) => request.post('/teaching-classes', data),
  update: (id, data) => request.put(`/teaching-classes/${id}`, data),
  remove: (id) => request.delete(`/teaching-classes/${id}`),
  updateStatus: (id, status) => request.put(`/teaching-classes/${id}/status`, { status })
}

export const selectionApi = {
  my: (params) => request.get('/selections/my', { params }),
  select: (teachingClassId) => request.post('/selections', { teachingClassId }),
  drop: (id) => request.delete(`/selections/${id}`)
}

export const scoreApi = {
  classScores: (tcId) => request.get(`/scores/class/${tcId}`),
  saveBatch: (data) => request.post('/scores/batch', data),
  submit: (tcId) => request.post(`/scores/class/${tcId}/submit`),
  auditPage: (params) => request.get('/scores/audit/page', { params }),
  audit: (id, data) => request.post(`/scores/${id}/audit`, data),
  my: (params) => request.get('/scores/my', { params }),
  exportClass: (tcId) => request.get(`/scores/export/class/${tcId}`, { responseType: 'blob' }),
  exportMy: () => request.get('/scores/export/my', { responseType: 'blob' })
}

export const applyApi = {
  changePage: (params) => request.get('/applies/change/page', { params }),
  applyChange: (data) => request.post('/applies/change', data),
  auditChange: (id, data) => request.post(`/applies/change/${id}/audit`, data),
  cancelChange: (id) => request.put(`/applies/change/${id}/cancel`),
  reviewPage: (params) => request.get('/applies/review/page', { params }),
  applyReview: (data) => request.post('/applies/review', data),
  handleReview: (id, data) => request.post(`/applies/review/${id}/handle`, data)
}

export const statsApi = {
  overview: () => request.get('/stats/overview'),
  courseStats: (tcId) => request.get(`/stats/course/${tcId}`),
  ranking: (tcId) => request.get(`/stats/course/${tcId}/ranking`),
  overall: (params) => request.get('/stats/overall', { params }),
  teacherOverview: () => request.get('/stats/teacher/overview'),
  studentOverview: () => request.get('/stats/student/overview'),
  transcript: () => request.get('/stats/transcript')
}

export const systemApi = {
  logs: (params) => request.get('/logs', { params }),
  users: (params) => request.get('/users', { params }),
  toggleStatus: (id, status) => request.put(`/users/${id}/status`, null, { params: { status } }),
  resetPassword: (id) => request.put(`/users/${id}/reset-password`)
}
