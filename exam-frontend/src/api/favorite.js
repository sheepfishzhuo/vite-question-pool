import request from '../utils/request'

export function toggleFavorite(userId, questionId) {
  return request({
    url: '/favorite/toggle',
    method: 'post',
    params: { userId, questionId }
  })
}

export function getFavoriteIds(userId) {
  return request({
    url: '/favorite/ids',
    method: 'get',
    params: { userId }
  })
}

export function getFavoritePage(params) {
  return request({
    url: '/favorite/page',
    method: 'get',
    params
  })
}

export function checkFavorite(userId, questionId) {
  return request({
    url: '/favorite/check',
    method: 'get',
    params: { userId, questionId }
  })
}
