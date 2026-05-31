import request from './request'

/** AI 企业安全核查 */
export function aiCheck(data) {
  return request.post('/ai/check', data)
}
