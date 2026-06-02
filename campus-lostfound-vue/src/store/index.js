import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

// ====== 学生用户 Store ======
export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const isLoggedIn = computed(() => userInfo.value !== null)

  function setUser(info) {
    userInfo.value = info
    localStorage.setItem('mockUser', JSON.stringify(info))
  }

  function logout() {
    userInfo.value = null
    localStorage.removeItem('mockUser')
  }

  // 初始化：尝试从 localStorage 恢复登录状态
  function init() {
    const saved = localStorage.getItem('mockUser')
    if (saved) {
      userInfo.value = JSON.parse(saved)
    }
    // 不自动设置默认用户，让用户手动登录
  }

  init()

  return { userInfo, isLoggedIn, setUser, logout }
})

// ====== 管理员 Store ======
export const useAdminStore = defineStore('admin', () => {
  const adminInfo = ref(null)
  const isLoggedIn = computed(() => adminInfo.value !== null)

  function setAdmin(info) {
    adminInfo.value = info
    sessionStorage.setItem('adminToken', 'mock_admin_token')
    sessionStorage.setItem('adminInfo', JSON.stringify(info))
  }

  function logout() {
    adminInfo.value = null
    sessionStorage.removeItem('adminToken')
    sessionStorage.removeItem('adminInfo')
  }

  function init() {
    const saved = sessionStorage.getItem('adminInfo')
    if (saved) {
      adminInfo.value = JSON.parse(saved)
    }
  }

  init()

  return { adminInfo, isLoggedIn, setAdmin, logout }
})
