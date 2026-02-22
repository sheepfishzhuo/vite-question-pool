import request from '../utils/request'

export function adminLogin(data) {
  return request({
    url: '/admin/login',
    method: 'post',
    data
  })
}

export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/admin/user/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

export function getStats() {
  return request({
    url: '/admin/stats',
    method: 'get'
  })
}

export function getAllExamRecords(params) {
  return request({
    url: '/admin/exam-records',
    method: 'get',
    params
  })
}

export function getExamRecordDetail(id) {
  return request({
    url: `/admin/exam-records/${id}`,
    method: 'get'
  })
}

export function deleteExamRecord(id) {
  return request({
    url: `/admin/exam-records/${id}`,
    method: 'delete'
  })
}

export function getExamRecordsStats() {
  return request({
    url: '/admin/exam-records/stats',
    method: 'get'
  })
}

export function getUserStudyStats(userId) {
  return request({
    url: `/admin/user/${userId}/study-stats`,
    method: 'get'
  })
}

export function getUserStudyTrend(userId) {
  return request({
    url: `/admin/user/${userId}/study-trend`,
    method: 'get'
  })
}

export function getUserCategoryStats(userId) {
  return request({
    url: `/admin/user/${userId}/category-stats`,
    method: 'get'
  })
}
