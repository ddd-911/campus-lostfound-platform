import api from './request'

export const studentLogin = (data) => api.post('/user/login', data)
export const studentRegister = (data) => api.post('/user/register', data)
export const getStudentInfo = (id) => api.get('/user/info/' + id)
export const updateStudentInfo = (data) => api.put('/user/update', data)
