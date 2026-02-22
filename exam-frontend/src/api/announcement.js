import request from '../utils/request'

export function getActiveAnnouncements() {
  return request({
    url: '/announcement/list',
    method: 'get'
  })
}

export function getAnnouncementById(id) {
  return request({
    url: `/announcement/${id}`,
    method: 'get'
  })
}
