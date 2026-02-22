import request from '../utils/request'

export function getPaperList() {
  return request({
    url: '/paper/list',
    method: 'get'
  })
}

export function getPaperDetail(id) {
  return request({
    url: `/paper/${id}`,
    method: 'get'
  })
}

export function getPaperQuestions(id) {
  return request({
    url: `/paper/${id}/questions`,
    method: 'get'
  })
}

export function startExam(paperId) {
  return request({
    url: `/exam/start/${paperId}`,
    method: 'post'
  })
}

export function submitExam(data) {
  return request({
    url: '/exam/submit',
    method: 'post',
    data
  })
}

export function getExamHistory(params) {
  return request({
    url: '/exam/history',
    method: 'get',
    params
  })
}

export function getExamResult(id) {
  return request({
    url: `/exam/result/${id}`,
    method: 'get'
  })
}
