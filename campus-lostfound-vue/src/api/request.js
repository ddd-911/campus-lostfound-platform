/**
 * 请求封装 — 当前使用 真实后端 模式
 * 切回 Mock 模式时，注释 axios 部分，取消注释 mockData
 */

// ===== Mock 模式（注释掉即可切换到真实后端） =====
// import * as mockData from './mockData'
// export default mockData

// ===== 真实后端模式（当前使用） =====
import axios from 'axios'
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})
request.interceptors.response.use(
  response => response.data,
  error => Promise.reject(error)
)
export default request
