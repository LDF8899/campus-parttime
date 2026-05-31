import request from './request'

/** 获取待审核商家列表 */
export function getPendingBusinesses(params) {
  return request.get('/admin/business/pending', { params })
}

/** 审核商家 */
export function approveBusiness(data) {
  return request.put('/admin/business/approve', data)
}

/** 获取待审核岗位列表 */
export function getPendingJobs(params) {
  return request.get('/admin/job/pending', { params })
}

/** 审核岗位 */
export function auditJob(data) {
  return request.put('/admin/job/audit', data)
}

/** 获取用户列表 */
export function getUserList(params) {
  return request.get('/admin/user/list', { params })
}

/** 禁用/启用用户 */
export function toggleUserStatus(id) {
  return request.put(`/admin/user/toggle-status/${id}`)
}
