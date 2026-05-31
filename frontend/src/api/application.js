import request from './request'

/** 学生报名 */
export function applyJob(jobId) {
  return request.post('/application/apply', null, { params: { jobId } })
}

/** 学生查看自己的报名记录 */
export function getMyApplications(params) {
  return request.get('/application/my', { params })
}

/** 商家查看某岗位的报名列表 */
export function getJobApplications(jobId, params) {
  return request.get(`/application/job/${jobId}`, { params })
}

/** 商家确认录用 */
export function hireApplication(id) {
  return request.put(`/application/hire/${id}`)
}

/** 商家拒绝报名 */
export function rejectApplication(id) {
  return request.put(`/application/reject/${id}`)
}

/** 商家标记完成 */
export function completeApplication(id) {
  return request.put(`/application/complete/${id}`)
}

/** 标记违约 */
export function markBreak(id) {
  return request.put(`/application/break/${id}`)
}

/** 学生查看违约信息 */
export function getBreakInfo() {
  return request.get('/application/break-info')
}
