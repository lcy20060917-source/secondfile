import axios from 'axios'

// Axios 实例，baseURL 指向同域（开发时通过 Vite proxy 转发到后端）
const request = axios.create({
  baseURL: '/',
  timeout: 15000,
})

// 401 时跳回登录页
request.interceptors.response.use(
  (resp) => resp,
  (error) => {
    if (error.response?.status === 401) {
      window.location.hash = '#/login'
    }
    return Promise.reject(error)
  },
)

export default request
