import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getUserInfo, updateProfile, updatePassword } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => user.value?.role ?? -1)
  const isAdmin = computed(() => role.value === 2)
  const isAuditor = computed(() => role.value === 1 || role.value === 2)
  const isStudent = computed(() => role.value === 0)
  /** 游客或未登录的普通用户：展示学生端界面 */
  const isGuestOrStudent = computed(() => !isLoggedIn.value || role.value === 0)
  const username = computed(() => user.value?.username || '')

  async function doLogin(form) {
    const res = await login(form)
    if (res.code === 200) {
      token.value = res.data.token
      user.value = res.data.user
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.user))
    }
    return res
  }

  async function doRegister(form) {
    return await register(form)
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    if (res.code === 200) {
      user.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
    }
  }

  async function doUpdateProfile(form) {
    const res = await updateProfile(form)
    if (res.code === 200) {
      await fetchUserInfo()
    }
    return res
  }

  async function doUpdatePassword(form) {
    return await updatePassword(form)
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return {
    token, user, isLoggedIn, role, isAdmin, isAuditor, isStudent, isGuestOrStudent, username,
    doLogin, doRegister, fetchUserInfo, doUpdateProfile, doUpdatePassword, logout
  }
})
