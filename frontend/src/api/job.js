import request from './request'

/** 获取已审核岗位列表（学生端） */
export function getJobList(params) {
  return request.get('/job/list', { params })
}

/** 获取岗位详情 */
export function getJobDetail(id) {
  return request.get(`/job/detail/${id}`)
}

/** 商家发布岗位 */
export function publishJob(data) {
  return request.post('/job/publish', data)
}

/** 商家查看自己的岗位 */
export function getMyJobs(params) {
  return request.get('/job/my', { params })
}

/** 商家下架岗位 */
export function offlineJob(id) {
  return request.put(`/job/offline/${id}`)
}
