import request from './request'

/** 学生个人中心统计 */
export function getStudentStats() {
  return request.get('/stats/student')
}

/** 商家个人中心统计 */
export function getBusinessStats() {
  return request.get('/stats/business')
}

/** 管理员仪表盘统计 */
export function getAdminStats() {
  return request.get('/stats/admin')
}
