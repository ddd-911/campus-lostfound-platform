import api from './request'

export const getLostList = (params) => api.get('/lost/list', { params })
export const getLostDetail = (id) => api.get('/lost/detail/' + id)
export const publishLost = (data) => api.post('/lost/publish', data)
export const deleteLost = (id) => api.delete('/lost/delete/' + id)
export const getMyLostList = (userId) => api.get('/lost/my/' + userId)
