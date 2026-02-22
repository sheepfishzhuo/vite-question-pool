import request from '../utils/request'

export function getStudyPlans(params) {
  return request({
    url: '/study-plan/list',
    method: 'get',
    params
  })
}

export function getStudyPlanDetail(id) {
  return request({
    url: `/study-plan/${id}`,
    method: 'get'
  })
}

export function createStudyPlan(data) {
  return request({
    url: '/study-plan',
    method: 'post',
    data
  })
}

export function updateStudyPlan(id, data) {
  return request({
    url: `/study-plan/${id}`,
    method: 'put',
    data
  })
}

export function deleteStudyPlan(id) {
  return request({
    url: `/study-plan/${id}`,
    method: 'delete'
  })
}

export function updatePlanProgress(id, count) {
  return request({
    url: `/study-plan/${id}/progress`,
    method: 'post',
    params: { count }
  })
}

export function updateProgressByCategory(categoryId, count) {
  return request({
    url: '/study-plan/progress/category',
    method: 'post',
    params: { categoryId, count }
  })
}

export function getPlanStats() {
  return request({
    url: '/study-plan/stats',
    method: 'get'
  })
}

export function getTodayPlans() {
  return request({
    url: '/study-plan/today',
    method: 'get'
  })
}
