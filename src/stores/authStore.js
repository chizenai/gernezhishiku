import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '../api/auth'
import { visitorApi } from '../api/visitor'

export const useAuthStore = defineStore('auth', () => {
  const currentUser = ref(null)
  const currentVisitor = ref(null)
  const isLoading = ref(false)
  const error = ref(null)
  
  const isLoggedIn = computed(() => currentUser.value !== null)
  const isVisitorLoggedIn = computed(() => currentVisitor.value !== null)
  const userType = computed(() => {
    if (currentUser.value) return 'admin'
    if (currentVisitor.value) return 'visitor'
    return 'guest'
  })
  const displayName = computed(() => {
    if (currentUser.value) return currentUser.value.username
    if (currentVisitor.value) return currentVisitor.value.nickname
    return '游客'
  })
  
  async function checkAuth() {
    const token = localStorage.getItem('token')
    if (token) {
      try {
        const response = await authApi.getCurrentUser()
        currentUser.value = response
      } catch (e) {
        localStorage.removeItem('token')
        currentUser.value = null
      }
    }
    
    try {
      const response = await visitorApi.getCurrentVisitor()
      currentVisitor.value = response
    } catch (e) {
      currentVisitor.value = null
    }
  }
  
  async function login(username, password) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await authApi.login({ username, password })
      if (response.success) {
        currentUser.value = response.user
        return true
      } else {
        error.value = response.message || '登录失败'
        return false
      }
    } catch (e) {
      error.value = e.message || '登录失败'
      return false
    } finally {
      isLoading.value = false
    }
  }
  
  async function visitorLogin(nickname, password) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await visitorApi.login({ nickname, password })
      if (response.success) {
        currentVisitor.value = response.visitor
        return true
      } else {
        error.value = response.message || '登录失败'
        return false
      }
    } catch (e) {
      error.value = e.message || '登录失败'
      return false
    } finally {
      isLoading.value = false
    }
  }
  
  async function visitorRegister(data) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await visitorApi.register(data)
      if (response.success) {
        return await visitorLogin(data.nickname, data.password)
      } else {
        error.value = response.message || '注册失败'
        return false
      }
    } catch (e) {
      error.value = e.message || '注册失败'
      return false
    } finally {
      isLoading.value = false
    }
  }
  
  function logout() {
    authApi.logout()
    currentUser.value = null
  }
  
  async function visitorLogout() {
    try {
      await visitorApi.logout()
    } finally {
      currentVisitor.value = null
    }
  }
  
  function clearError() {
    error.value = null
  }
  
  return {
    currentUser,
    currentVisitor,
    isLoading,
    error,
    isLoggedIn,
    isVisitorLoggedIn,
    userType,
    displayName,
    checkAuth,
    login,
    visitorLogin,
    visitorRegister,
    logout,
    visitorLogout,
    clearError
  }
})
