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

export function addQuestion(data) {
  return request({
    url: '/question',
    method: 'post',
    data
  })
}

export function updateQuestion(data) {
  return request({
    url: '/question',
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/question/${id}`,
    method: 'delete'
  })
}

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/upload/image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export function batchDeleteQuestions(ids) {
  return request({
    url: '/question/batch-delete',
    method: 'post',
    data: ids
  })
}

export function batchUpdateCategory(ids, categoryId) {
  return request({
    url: '/question/batch-category',
    method: 'post',
    data: { ids, categoryId }
  })
}

export function batchUpdateDifficulty(ids, difficulty) {
  return request({
    url: '/question/batch-difficulty',
    method: 'post',
    data: { ids, difficulty }
  })
}
