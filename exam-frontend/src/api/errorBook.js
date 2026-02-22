import request from '../utils/request'

export function addToErrorBook(userId, questionId) {
  return request({
    url: '/error-book/add',
    method: 'post',
    params: { userId, questionId }
  })
}

export function getErrorQuestionIds(userId) {
  return request({
    url: '/error-book/ids',
    method: 'get',
    params: { userId }
  })
}

export function getErrorBookPage(params) {
  return request({
    url: '/error-book/page',
    method: 'get',
    params
  })
}

export function removeFromErrorBook(userId, questionId) {
  return request({
    url: '/error-book/remove',
    method: 'delete',
    params: { userId, questionId }
  })
}

export function clearErrorBook(userId) {
  return request({
    url: '/error-book/clear',
    method: 'delete',
    params: { userId }
  })
}
