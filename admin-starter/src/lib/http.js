import axios from 'axios'
import { env } from '@/config/env'

// 1 instance axios terpusat. Semua request lewat sini.
export const http = axios.create({
  baseURL: env.API_BASE_URL,
  timeout: 20000,
})

// Sisipkan Bearer token tiap request (opsional — isi 'token' saat login).
http.interceptors.request.use((config) => {
  const token = typeof localStorage !== 'undefined' ? localStorage.getItem('token') : null
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Normalisasi error → bentuk standar { message, fieldErrors, status }.
http.interceptors.response.use(
  (res) => res,
  (error) => {
    const data = error.response?.data
    const status = error.response?.status
    if (status === 401 && typeof window !== 'undefined') {
      localStorage.removeItem('token')
      if (!window.location.pathname.startsWith('/login')) window.location.assign('/login')
    }
    return Promise.reject({
      message: data?.message || error.message || 'Terjadi kesalahan',
      fieldErrors: data?.fieldErrors,
      status,
    })
  },
)
