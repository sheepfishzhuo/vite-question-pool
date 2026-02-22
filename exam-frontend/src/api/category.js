import request from '../utils/request'

export function getCategoryTree() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function getPublicStats() {
  return request({
    url: '/category/stats',
    method: 'get'
  })
}
