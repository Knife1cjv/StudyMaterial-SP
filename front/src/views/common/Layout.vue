<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getUnreadCount } from '../../api/notification'
import { ElMessageBox } from 'element-plus'
import UserAvatar from '../../components/UserAvatar.vue'
import { useConfigStore } from '../../stores/config'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const configStore = useConfigStore()
const siteName = computed(() => configStore.publicConfig.site_name || '')
const unreadCount = ref(0)

const activeMenu = computed(() => route.path)
const roleText = computed(() => {
  if (!userStore.isLoggedIn) return '游客'
  switch (userStore.role) {
    case 2: return '管理员'
    case 1: return '审核员'
    default: return '学生'
  }
})

async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (e) {
    // ignore
  }
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/materials')
    })
  }
}

onMounted(() => {
  configStore.loadPublicConfig()
  if (userStore.isLoggedIn) {
    fetchUnreadCount()
  }
})
</script>

<template>
  <div class="app-layout app-layout--topnav">
    <header class="site-header">
      <div class="site-header-inner">
        <router-link to="/materials" class="site-brand">{{ siteName || '学习资料分享平台' }}</router-link>

        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          class="site-nav"
          :ellipsis="false"
          router
        >
          <el-menu-item index="/materials">资料下载</el-menu-item>
          <el-menu-item index="/home">平台概览</el-menu-item>
          <el-menu-item index="/announcements">平台公告</el-menu-item>

          <template v-if="userStore.isGuestOrStudent">
            <el-sub-menu index="student-tools">
              <template #title>用户中心</template>
              <el-menu-item index="/profile">个人中心</el-menu-item>
              <el-menu-item index="/upload">上传资料</el-menu-item>
              <el-menu-item index="/favorites">我的收藏</el-menu-item>
              <el-menu-item index="/my-uploads">我的上传</el-menu-item>
              <el-menu-item index="/notifications">消息通知</el-menu-item>
            </el-sub-menu>
          </template>

          <el-menu-item v-if="userStore.isAuditor" index="/auditor/dashboard">资料审核</el-menu-item>
          <el-menu-item v-if="userStore.isAdmin" index="/admin/dashboard">系统管理</el-menu-item>
        </el-menu>

        <div class="site-header-actions">
          <el-badge v-if="userStore.isLoggedIn" :value="unreadCount" :hidden="unreadCount === 0" :max="99">
            <el-button text circle @click="$router.push('/notifications')">
              <el-icon size="20"><Bell /></el-icon>
            </el-button>
          </el-badge>
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="site-user-trigger">
                <UserAvatar :avatar="userStore.user?.avatar" :user-id="userStore.user?.id" />
                <span class="site-username">{{ userStore.username }}</span>
                <el-tag size="small" effect="plain">{{ roleText }}</el-tag>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item icon="User" command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item icon="SwitchButton" divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <div v-else class="site-guest-actions">
            <el-tag size="small" effect="plain">游客</el-tag>
            <el-button link type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" size="small" @click="$router.push('/register')">注册</el-button>
          </div>
        </div>
      </div>
    </header>

    <div class="main-content main-content--full">
      <router-view />
    </div>
  </div>
</template>