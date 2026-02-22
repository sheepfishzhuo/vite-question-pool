import request from '../utils/request'

export function getQuestionCountRank(params) {
  return request({
    url: '/rank/question-count',
    method: 'get',
    params
  })
}

export function getCorrectRateRank(params) {
  return request({
    url: '/rank/correct-rate',
    method: 'get',
    params
  })
}

export function getStudyTimeRank(params) {
  return request({
    url: '/rank/study-time',
    method: 'get',
    params
  })
}

export function getAvgScoreRank(params) {
  return request({
    url: '/rank/avg-score',
    method: 'get',
    params
  })
}
