import api from './request'

export const getFindList = (params) => api.get('/find/list', { params })
export const getFindDetail = (id) => api.get('/find/detail/' + id)
export const publishFind = (data) => api.post('/find/publish', data)
export const deleteFind = (id) => api.delete('/find/delete/' + id)
export const getMyFindList = (userId) => api.get('/find/my/' + userId)
