import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAdminStore = defineStore('admin', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('admin_user') || 'null'))
  const isLoggedIn = ref(!!token.value)
  
  const setToken = (newToken) => {
    token.value = newToken
    isLoggedIn.value = !!newToken
    if (newToken) {
      localStorage.setItem('admin_token', newToken)
    } else {
      localStorage.removeItem('admin_token')
    }
  }
  
  const setUser = (userData) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('admin_user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('admin_user')
    }
  }
  
  const logout = () => {
    setToken('')
    setUser(null)
  }
  
  return {
    token,
    user,
    isLoggedIn,
    setToken,
    setUser,
    logout
  }
})
