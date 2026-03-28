import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || null)
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')
  const roomId = ref(localStorage.getItem('roomId') || null)

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isTenant = computed(() => role.value === 'TENANT')

  function setAuth(data) {
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    role.value = data.role
    roomId.value = data.roomId || null
    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', data.userId)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role', data.role)
    localStorage.setItem('roomId', data.roomId || '')
  }

  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    role.value = ''
    roomId.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('role')
    localStorage.removeItem('roomId')
  }

  function updateUsername(newUsername, newToken) {
    username.value = newUsername
    token.value = newToken
    localStorage.setItem('username', newUsername)
    localStorage.setItem('token', newToken)
  }

  return { token, userId, username, role, roomId, isLoggedIn, isAdmin, isTenant, setAuth, logout, updateUsername }
})
