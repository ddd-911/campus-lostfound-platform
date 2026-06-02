import api from './request'

export const adminLogin = (data) => api.post('/admin/login', data)
export const getStatistics = () => api.get('/admin/statistics')
export const auditLost = (id, status) => api.put('/lost/audit', null, { params: { id, status } })
export const auditFind = (id, status) => api.put('/find/audit', null, { params: { id, status } })
export const getAllUsers = () => api.get('/user/list')
export const deleteUser = (id) => api.delete('/user/delete/' + id)
export const getAllTypes = () => api.get('/type/list')
export const addType = (data) => api.post('/type/add', data)
export const updateType = (data) => api.put('/type/update', data)
export const deleteType = (id) => api.delete('/type/delete/' + id)
