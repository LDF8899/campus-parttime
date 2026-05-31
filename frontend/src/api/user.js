import request from './request'

/** 用户登录 */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 用户注册 */
export function register(data) {
  return request.post('/auth/register', data)
}

/** 获取当前用户信息 */
export function getUserInfo() {
  return request.get('/user/info')
}

/** 修改个人信息 */
export function updateUserInfo(data) {
  return request.put('/user/update', data)
}
