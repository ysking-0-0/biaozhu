
import request from '../utils/request.js'

// 能力列表分页查询
export function getCapabilityPage(params) {
  return request.get('/api-backend_layout/capability/page', { params })
}

// 新建能力
export function createCapability(data) {
  return request.post('/api-backend_layout/capability/create', data)
}

// 编辑能力
export function updateCapability(data) {
  return request.put('/api-backend_layout/capability/update', data)
}

// 能力详情
export function getCapabilityDetail(id) {
  return request.get(`/api-backend_layout/capability/detail/${id}`)
}

// 发布能力
export function publishCapability(id) {
  return request.put(`/api-backend_layout/capability/publish/${id}`)
}

// 禁用能力
export function disableCapability(id) {
  return request.put(`/api-backend_layout/capability/disable/${id}`)
}

// 启用能力
export function enableCapability(id) {
  return request.put(`/api-backend_layout/capability/enable/${id}`)
}

// 删除能力
export function deleteCapability(id) {
  return request.delete(`/api-backend_layout/capability/delete/${id}`)
}

// 获取文件类型下拉列表
export function getFileTypeList() {
  return request.get('/api-backend_layout/capability/file-type/list')
}

// 获取模板类型下拉列表
export function getToolList() {
  return request.get('/api-backend_layout/capability/tool/list')
}

// 获取能力标签列表
export function getTagList() {
  return request.get('/api-backend_layout/capability/tag/list')
}

// 版本列表分页查询
export function getVersionPage(params) {
  return request.get('/api-backend_layout/capability/version/page', { params })
}

// 新建版本
export function createVersion(data) {
  return request.post('/api-backend_layout/capability/version/create', data)
}

// 编辑版本
export function updateVersion(data) {
  return request.put('/api-backend_layout/capability/version/update', data)
}

// 版本详情
export function getVersionDetail(id) {
  return request.get(`/api-backend_layout/capability/version/detail/${id}`)
}

// 禁用版本
export function disableVersion(id) {
  return request.put(`/api-backend_layout/capability/version/disable/${id}`)
}

// 启用版本
export function enableVersion(id) {
  return request.put(`/api-backend_layout/capability/version/enable/${id}`)
}

// 删除版本
export function deleteVersion(id) {
  return request.delete(`/api-backend_layout/capability/version/delete/${id}`)
}

// 设为默认版本
export function setDefaultVersion(id) {
  return request.put(`/api-backend_layout/capability/version/set-default/${id}`)
}

// 获取启用模型下拉列表
export function getModelList() {
  return request.get('/api-backend_layout/capability/model/list')
}

// 运行能力
export function runCapability(data) {
  return request.post('/api-backend_layout/capability/run', data)
}

// 选择数据集分页查询
export function getDatasetPage(params) {
  return request.get('/api-backend_layout/capability/dataset/page', { params })
}
