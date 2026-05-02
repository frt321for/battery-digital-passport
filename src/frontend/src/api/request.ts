import axios from 'axios'
import { createDiscreteApi } from 'naive-ui'

const request = axios.create({
  baseURL: '/api',
  timeout: 120000,
})

const { message } = createDiscreteApi(['message'])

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
    const msg = error.response?.data?.error || error.message || '网络错误'
    message.error(msg)
    return Promise.reject(error)
  },
)

export default request
