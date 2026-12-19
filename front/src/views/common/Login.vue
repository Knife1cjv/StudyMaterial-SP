<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { useConfigStore } from '../../stores/config'
import { ElMessage } from 'element-plus'
import { staticImages } from '../../utils/staticImages'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const configStore = useConfigStore()
const formRef = ref(null)
const loading = ref(false)

const loginMode = ref('user')

const siteName = computed(() => configStore.publicConfig.site_name || '学习资料分享平台')
const siteDescription = computed(() => configStore.publicConfig.site_description || '')

const modeLabels = {
  user: '用户登录',
  auditor: '资料审核员登录',
  admin: '管理端登录'
}

const activeSubtitle = computed(() => {
  if (loginMode.value === 'admin') return '系统管理员请在此登录'
  if (loginMode.value === 'auditor') return '资料审核员请在此登录'
  return siteDescription.value || '为学习者提供优质学习资料'
})

const usernamePlaceholder = computed(() => {
  if (loginMode.value === 'admin') return '请输入管理员账号'
  if (loginMode.value === 'auditor') return '请输入资料审核员账号'
  return '请输入用户名'
})

const loginButtonText = computed(() => {
  if (loading.value) return '登录中...'
  return modeLabels[loginMode.value] || '登录'
})

/** 与 init.sql 种子账号一致，便于演示一键登录 */
const demoAccounts = {
  user: { username: 'student_wang', password: '123456' },
  auditor: { username: 'auditor_zhang', password: '123456' },
  admin: { username: 'admin', password: '123456' }
}

const form = reactive({
  username: demoAccounts.user.username,
  password: demoAccounts.user.password
})

function applyDemoCredentials() {
  const demo = demoAccounts[loginMode.value] || demoAccounts.user
  form.username = demo.username
  form.password = demo.password
  formRef.value?.clearValidate()
}

watch(loginMode, () => {
  applyDemoCredentials()
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function onTabChange() {
  applyDemoCredentials()
}

function expectedRoleForMode() {
  if (loginMode.value === 'user') return 0
  if (loginMode.value === 'auditor') return 1
  return 2
}

function modeForRole(role) {
  if (role === 2) return 'admin'
  if (role === 1) return 'auditor'
  return 'user'
}

function roleMatchesMode(role) {
  return role === expectedRoleForMode()
}

async function handleLogin() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const res = await userStore.doLogin(form)
    if (res.code !== 200) {
      ElMessage.error(res.message || '用户名或密码错误')
      return
    }
    const role = userStore.user?.role
    if (!roleMatchesMode(role)) {
      userStore.logout()
      const target = modeForRole(role)
      ElMessage.warning(`该账号需使用「${modeLabels[target]}」，已为您切换`)
      loginMode.value = target
      applyDemoCredentials()
      return
    }
    ElMessage.success('登录成功')
    const redirect = route.query.redirect
    if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')) {
      router.push(redirect)
      return
    }
    if (role === 2) router.push('/admin/dashboard')
    else if (role === 1) router.push('/auditor/dashboard')
    else router.push('/materials')
  } catch {
    ElMessage.error('登录失败')
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/materials')
}

onMounted(() => {
  configStore.loadPublicConfig()
  const mode = route.query.mode
  if (mode === 'admin' || mode === 'auditor' || mode === 'user') {
    loginMode.value = mode
  }
  applyDemoCredentials()
})
</script>

<template>
  <div class="login-container" :style="{ '--login-backdrop': `url(${staticImages.loginBackdrop})` }">
    <el-button class="login-back-btn" round @click="goBack">
      <el-icon class="login-back-icon">
        <ArrowLeft />
      </el-icon>
      返回资料下载
    </el-button>
    <div class="login-card">
      <div class="login-title">{{ siteName }}</div>
      <div class="login-subtitle">{{ activeSubtitle }}</div>

      <el-tabs v-model="loginMode" class="login-tabs" stretch @tab-change="onTabChange">
        <el-tab-pane label="用户登录" name="user" />
        <el-tab-pane label="资料审核员" name="auditor" />
        <el-tab-pane label="管理端登录" name="admin" />
      </el-tabs>

      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" :placeholder="usernamePlaceholder" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password
            @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">
            {{ loginButtonText }}
          </el-button>
        </el-form-item>
      </el-form>

      <div v-if="loginMode === 'user'" class="login-footer">
        <span class="login-footer-hint">还没有账号？</span>
        <el-link type="primary" @click="$router.push('/register')">立即注册</el-link>
      </div>
    </div>
  </div>
</template>
