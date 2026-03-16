import request from './request'

// 查询备案详情
export function getFilingById(id) {
  return request({
    url: `/filing/${id}`,
    method: 'get'
  })
}

// 分页查询备案列表
export function getFilingPage(params) {
  return request({
    url: '/filing/page',
    method: 'get',
    params
  })
}

// 保存备案
export function saveFiling(data) {
  return request({
    url: '/filing',
    method: 'post',
    data
  })
}

// 更新备案
export function updateFiling(data) {
  return request({
    url: '/filing',
    method: 'put',
    data
  })
}

// 删除备案
export function deleteFiling(id) {
  return request({
    url: `/filing/${id}`,
    method: 'delete'
  })
}

// 提交审核
export function submitForAudit(id) {
  return request({
    url: `/filing/${id}/submit`,
    method: 'post'
  })
}

// 审核通过
export function auditPass(id, comment) {
  return request({
    url: `/filing/${id}/audit/pass`,
    method: 'post',
    params: { comment }
  })
}

// 审核拒绝
export function auditReject(id, comment) {
  return request({
    url: `/filing/${id}/audit/reject`,
    method: 'post',
    params: { comment }
  })
}

// 发布备案
export function publishFiling(id) {
  return request({
    url: `/filing/${id}/publish`,
    method: 'post'
  })
}

// 实时校验
export function validateRealTime(data) {
  return request({
    url: '/filing/validate/realtime',
    method: 'post',
    data
  })
}

// 批量校验
export function validateBatch(ids) {
  return request({
    url: '/filing/validate/batch',
    method: 'post',
    data: ids
  })
}

// 智能推荐
export function getRecommendations(keyword) {
  return request({
    url: '/filing/recommend',
    method: 'get',
    params: { keyword }
  })
}

// 获取填写引导
export function getFilingGuidance(tariffType) {
  return request({
    url: '/filing/guidance',
    method: 'get',
    params: { tariffType }
  })
}

// 获取统计信息
export function getStatistics() {
  return request({
    url: '/filing/statistics',
    method: 'get'
  })
}
