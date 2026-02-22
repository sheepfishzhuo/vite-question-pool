import request from '../utils/request'

export function getPaperList() {
  return request({
    url: '/paper/list',
    method: 'get'
  })
}

export function getPaperPage(params) {
  return request({
    url: '/paper/page',
    method: 'get',
    params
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

export function createPaper(data) {
  return request({
    url: '/paper',
    method: 'post',
    data
  })
}

export function updatePaper(data) {
  return request({
    url: '/paper',
    method: 'put',
    data
  })
}

export function deletePaper(id) {
  return request({
    url: `/paper/${id}`,
    method: 'delete'
  })
}

export function generatePaper(data) {
  return request({
    url: '/paper/generate',
    method: 'post',
    data
  })
}
