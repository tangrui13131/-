import request from '@/utils/request'

// 查询任务列表
export function listTask(query) {
  return request({
    url: '/system/task/list',
    method: 'get',
    params: query
  })
}

// 查询可派发的接收人列表
export function listTaskUserOptions() {
  return request({
    url: '/system/task/userOptions',
    method: 'get'
  })
}

// 派发任务
export function addTask(data) {
  return request({
    url: '/system/task',
    method: 'post',
    data: data
  })
}

// 接受任务
export function acceptTask(id) {
  return request({
    url: '/system/task/accept/' + id,
    method: 'put'
  })
}

// 提交完成结果（进入待验收）
export function finishTask(id, data) {
  return request({
    url: '/system/task/finish/' + id,
    method: 'put',
    data: data
  })
}

// 验收通过
export function approveTask(id) {
  return request({
    url: '/system/task/approve/' + id,
    method: 'put'
  })
}

// 驳回任务（带理由）
export function rejectTask(id, data) {
  return request({
    url: '/system/task/reject/' + id,
    method: 'put',
    data: data
  })
}

// 删除任务（发起人删除自己发布的已完成任务）
export function delTask(id) {
  return request({
    url: '/system/task/' + id,
    method: 'delete'
  })
}

// 查询申诉列表
export function listAppeal(query) {
  return request({
    url: '/system/appeal/list',
    method: 'get',
    params: query
  })
}

// 提交申诉/提问
export function addAppeal(data) {
  return request({
    url: '/system/appeal',
    method: 'post',
    data: data
  })
}

// 回复申诉
export function replyAppeal(id, data) {
  return request({
    url: '/system/appeal/reply/' + id,
    method: 'put',
    data: data
  })
}
