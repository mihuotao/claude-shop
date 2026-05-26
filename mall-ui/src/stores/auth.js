import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, registerApi, refreshApi } from '@/api/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => roles.value.includes('ROLE_ADMIN'))

  async function login(credentials) {
    const res = await loginApi(credentials)
    token.value = res.data.token
    user.value = { id: res.data.userId, username: res.data.username, nickname: res.data.nickname }
    roles.value = res.data.roles || []
    permissions.value = res.data.permissions || []

    localStorage.setItem('token', token.value)
    localStorage.setItem('user', JSON.stringify(user.value))
    localStorage.setItem('roles', JSON.stringify(roles.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))

    router.push('/')
  }

  async function register(data) {
    await registerApi(data)
    router.push('/login')
  }

  function logout() {
    token.value = ''
    user.value = null
    roles.value = []
    permissions.value = []
    localStorage.clear()
    router.push('/login')
  }

  return { token, user, roles, permissions, isLoggedIn, isAdmin, login, register, logout }
}, {
  persist: true,
})
