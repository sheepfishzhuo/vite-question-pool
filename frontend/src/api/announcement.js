import request from '../utils/request'

export function getAnnouncementPage(params) {
  return request({
    url: '/announcement/page',
    method: 'get',
    params
  })
}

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

export function createAnnouncement(data) {
  return request({
    url: '/announcement',
    method: 'post',
    data
  })
}

export function updateAnnouncement(data) {
  return request({
    url: '/announcement',
    method: 'put',
    data
  })
}

export function deleteAnnouncement(id) {
  return request({
    url: `/announcement/${id}`,
    method: 'delete'
  })
}

export function publishAnnouncement(id) {
  return request({
    url: `/announcement/publish/${id}`,
    method: 'post'
  })
}

export function unpublishAnnouncement(id) {
  return request({
    url: `/announcement/unpublish/${id}`,
    method: 'post'
  })
}

export function setTopAnnouncement(id, isTop) {
  return request({
    url: `/announcement/top/${id}`,
    method: 'post',
    params: { isTop }
  })
}
