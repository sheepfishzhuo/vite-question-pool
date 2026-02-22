import request from '../utils/request'

export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/user/change-password',
    method: 'post',
    data
  })
}

export function getUserStats(userId) {
  return request({
    url: `/user/stats/${userId}`,
    method: 'get'
  })
}

export function getUserStudyTrend(userId) {
  return request({
    url: `/user/stats/${userId}/trend`,
    method: 'get'
  })
}

export function getUserCategoryStats(userId) {
  return request({
    url: `/user/stats/${userId}/category`,
    method: 'get'
  })
}
