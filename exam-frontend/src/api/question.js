import request from '../utils/request'

export function getQuestionPage(params) {
  return request({
    url: '/question/page',
    method: 'get',
    params
  })
}

export function getQuestionById(id) {
  return request({
    url: `/question/${id}`,
    method: 'get'
  })
}

export function getQuestionStats() {
  return request({
    url: '/question/stats',
    method: 'get'
  })
}
