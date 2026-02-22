import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const token = ref(localStorage.getItem('token') || '')
  const isLoggedIn = ref(!!user.value)
  
  const setUser = (userData) => {
    user.value = userData
    isLoggedIn.value = !!userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }
  
  const setToken = (tokenValue) => {
    token.value = tokenValue
    if (tokenValue) {
      localStorage.setItem('token', tokenValue)
    } else {
      localStorage.removeItem('token')
    }
  }
  
  const logout = () => {
    setUser(null)
    setToken('')
  }
  
  return {
    user,
    token,
    isLoggedIn,
    setUser,
    setToken,
    logout
  }
})
