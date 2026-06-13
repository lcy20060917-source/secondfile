import request from './request'

/** 登录——使用 URLSearchParams 以 x-www-form-urlencoded 格式提交 */
export function loginApi(username: string, password: string) {
  const body = new URLSearchParams()
  body.append('username', username)
  body.append('password', password)
  return request.post('/api/auth/login', body, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
  })
}

/** 登出 */
export function logoutApi() {
  return request.post('/api/auth/logout')
}
