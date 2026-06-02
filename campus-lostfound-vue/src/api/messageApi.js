import api from './request'

export const getGoodsTypes = () => api.get('/type/list')
export const getMessages = (publishType, publishId) => api.get('/message/list', { params: { publishType, publishId } })
export const addMessage = (data) => api.post('/message/add', data)
export const submitClaim = (data) => api.post('/claim/submit', data)
export const getClaimsByUser = (userId) => api.get('/claim/my/' + userId)
export const smartMatch = (keyword, typeId, address) => api.get('/match/recommend', { params: { keyword, typeId, address } })
export const getReceivedClaims = (userId) => api.get('/claim/received/' + userId)
export const auditClaim = (id, status) => api.put('/claim/audit', null, { params: { id, status } })
