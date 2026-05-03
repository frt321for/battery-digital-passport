import axios from 'axios'
import { createDiscreteApi } from 'naive-ui'

const request = axios.create({
  baseURL: '/api',
  timeout: 120000,
})

const { message } = createDiscreteApi(['message'])

// 请求拦截：自动附加 JWT Token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：处理 401 自动跳转登录
request.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data.success === false) {
      message.error(data.error || '请求失败')
      return Promise.reject(new Error(data.error))
    }
    return data
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
      return Promise.reject(error)
    }
    const msg = error.response?.data?.error || error.message || '网络错误'
    message.error(msg)
    return Promise.reject(error)
  },
)

export default request
