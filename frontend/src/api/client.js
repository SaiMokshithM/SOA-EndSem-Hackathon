import axios from 'axios'

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8000'

const api = axios.create({
  baseURL: BASE_URL,
  timeout: 15000,
})

// Request interceptor — inject JWT
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor — handle 401
// IMPORTANT: Do NOT redirect on 401 for login/register requests —
// that causes an infinite redirect loop and "just refreshes" the page.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || ''
    const isAuthEndpoint = url.includes('/api/auth/login') || url.includes('/api/auth/register')
    if (error.response?.status === 401 && !isAuthEndpoint) {
      // Only force-logout for 401s on protected routes, not on the login call itself
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// ─── Auth ────────────────────────────────────────────────────────────────────
export const authApi = {
  login: (data) => api.post('/api/auth/login', data),
  register: (data) => api.post('/api/auth/register', data),
  me: () => api.get('/api/auth/me'),
  getUsers: () => api.get('/api/auth/users'),
  updateUser: (id, data) => api.put(`/api/auth/users/${id}`, data),
  deleteUser: (id) => api.delete(`/api/auth/users/${id}`),
}

// ─── Assets ──────────────────────────────────────────────────────────────────
export const assetsApi = {
  getAll: () => api.get('/api/assets'),
  getById: (id) => api.get(`/api/assets/${id}`),
  getMy: () => api.get('/api/assets/my'),
  create: (data) => api.post('/api/assets', data),
  update: (id, data) => api.put(`/api/assets/${id}`, data),
  delete: (id) => api.delete(`/api/assets/${id}`),
}

// ─── Orders ──────────────────────────────────────────────────────────────────
export const ordersApi = {
  getMy: () => api.get('/api/orders/my'),
  getAll: () => api.get('/api/orders'),
  create: (data) => api.post('/api/orders', data),
  confirm: (id) => api.post(`/api/orders/${id}/confirm`),
  cancel: (id) => api.delete(`/api/orders/${id}`),
}

// ─── Licenses ────────────────────────────────────────────────────────────────
export const licensesApi = {
  getMy: () => api.get('/api/licenses/my'),
  getDownloadLink: (licenseId) => api.get(`/api/delivery/${licenseId}/link`),
}

// ─── Rights Terms ─────────────────────────────────────────────────────────────
export const rightsApi = {
  getForAsset: (assetId) => api.get(`/api/rights-terms/asset/${assetId}`),
  create: (data) => api.post('/api/rights-terms', data),
  getAll: () => api.get('/api/rights-terms'),
}

export default api
