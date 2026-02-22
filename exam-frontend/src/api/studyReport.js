import request from '../utils/request'

export function getStudyReport(params) {
  return request({
    url: '/study-report',
    method: 'get',
    params
  })
}

export function getTimeDistribution() {
  return request({
    url: '/study-report/time-distribution',
    method: 'get'
  })
}
