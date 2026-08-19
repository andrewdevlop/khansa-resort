// Generic admin data layer — talks to the Express backend (server/).
import { http } from '@/lib/http'

export const resourceApi = (name) => ({
  list: (params) => http.get(`/admin/resources/${name}`, { params }).then((r) => r.data),
  create: (body) => http.post(`/admin/resources/${name}`, body).then((r) => r.data),
  update: (id, body) => http.put(`/admin/resources/${name}/${id}`, body).then((r) => r.data),
  remove: (id) => http.delete(`/admin/resources/${name}/${id}`).then((r) => r.data),
})

export const singletonApi = (name) => ({
  get: () => http.get(`/admin/singletons/${name}`).then((r) => r.data),
  update: (body) => http.put(`/admin/singletons/${name}`, body).then((r) => r.data),
})

export const dashboardApi = () => http.get('/admin/dashboard').then((r) => r.data)

export const uploadFile = (file) => {
  const fd = new FormData()
  fd.append('file', file)
  return http.post('/admin/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } }).then((r) => r.data)
}

export const authApi = {
  login: (body) => http.post('/auth/login', body).then((r) => r.data),
  me: () => http.get('/auth/me').then((r) => r.data),
}
