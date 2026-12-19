import axios from 'axios'

const api = axios.create({ baseURL: '/api' })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Oturum süresi dolduğunda (401) kullanıcıyı giriş sayfasına yönlendir.
api.interceptors.response.use(
  (res) => res,
  (err) => {
    const isLogin = err.config?.url?.includes('/auth/login')
    if (err.response?.status === 401 && !isLogin) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

/** Sunucudan gelen hata mesajını okunabilir metne çevirir. */
export function errorMessage(err) {
  const data = err.response?.data
  if (data?.errors) return Object.values(data.errors).join(' • ')
  return data?.message || 'Bir hata oluştu, lütfen tekrar deneyin.'
}

export default api
