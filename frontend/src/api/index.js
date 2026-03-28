import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

export const authApi = {
  login: body => api.post('/auth/login', body),
  changePassword: body => api.post('/auth/change-password', body),
  changeUsername: body => api.post('/auth/change-username', body),
}

export const roomApi = {
  list: () => api.get('/rooms'),
  add: body => api.post('/rooms', body),
  update: (id, body) => api.put(`/rooms/${id}`, body),
  remove: id => api.delete(`/rooms/${id}`),
  checkin: (id, body) => api.post(`/rooms/${id}/checkin`, body),
  checkout: id => api.post(`/rooms/${id}/checkout`),
  signContract: id => api.post(`/rooms/${id}/sign-contract`),
  uploadPhoto: (id, formData) => api.post(`/rooms/${id}/photo`, formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
}

export const billApi = {
  list: (params) => api.get('/bills', { params }),
  create: body => api.post('/bills', body),
  update: (id, body) => api.put(`/bills/${id}`, body),
  remove: id => api.delete(`/bills/${id}`),
  togglePay: id => api.put(`/bills/${id}/toggle-pay`),
  exportUrl: (params) => {
    const qs = params ? '?' + new URLSearchParams(params).toString() : ''
    return `/api/bills/export${qs}`
  },
}

export const settingsApi = {
  get: () => api.get('/settings'),
  save: body => api.put('/settings', body),
}

export const userApi = {
  list: () => api.get('/users'),
  create: body => api.post('/users', body),
  update: (id, body) => api.put(`/users/${id}`, body),
  remove: id => api.delete(`/users/${id}`),
}

export const dashboardApi = {
  stats: (startDate, endDate) => api.get('/dashboard', { params: { startDate, endDate } }),
}

export default api
