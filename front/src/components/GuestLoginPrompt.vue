<script setup>
import { useRoute, useRouter } from 'vue-router'
import { staticImages } from '../utils/staticImages'

defineProps({
  description: { type: String, default: '登录后可使用此功能，当前为游客浏览模式' }
})

const route = useRoute()
const router = useRouter()

function goLogin() {
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}
</script>

<template>
  <div class="content-card guest-login-prompt">
    <el-empty :image="staticImages.guestEmpty" :image-size="160" :description="description">
      <el-button type="primary" @click="goLogin">登录</el-button>
      <el-button @click="$router.push('/register')">注册账号</el-button>
    </el-empty>
  </div>
</template>

<style scoped>
.guest-login-prompt {
  max-width: 520px;
  margin: 40px auto;
  text-align: center;
}
</style>
