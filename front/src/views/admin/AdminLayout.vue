<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { useConfigStore } from '../../stores/config'
import UserAvatar from '../../components/UserAvatar.vue'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const configStore = useConfigStore()

const siteName = computed(() => configStore.publicConfig.site_name || '学习资料分享平台')
const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '系统管理')

function handleCommand(command) {
  if (command === 'front') {
    router.push('/materials')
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

onMounted(() => configStore.loadPublicConfig())
</script>

<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="admin-sidebar-brand">
        <span class="admin-sidebar-title">系统管理</span>
        <span class="admin-sidebar-sub">{{ siteName }}</span>
      </div>
      <el-menu :default-active="activeMenu" class="admin-sidebar-menu" router>
        <el-menu-item index="/admin/dashboard">
          <el-icon>
            <DataAnalysis />
          </el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon>
            <User />
          </el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/auditors">
          <el-icon>
            <UserFilled />
          </el-icon>
          <span>审核员管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/materials">
          <el-icon>
            <Document />
          </el-icon>
          <span>资料管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon>
            <Menu />
          </el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/reports">
          <el-icon>
            <Warning />
          </el-icon>
          <span>举报管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/announcements">
          <el-icon>
            <Bell />
          </el-icon>
          <span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/settings">
          <el-icon>
            <Setting />
          </el-icon>
          <span>系统设置</span>
        </el-menu-item>
        <el-menu-item index="/admin/logs">
          <el-icon>
            <List />
          </el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
      <div class="admin-sidebar-footer">
        <el-button text type="primary" @click="$router.push('/materials')">
          <el-icon>
            <Back />
          </el-icon>
          返回资料下载
        </el-button>
      </div>
    </aside>

    <div class="admin-main">
      <header class="admin-topbar">
        <div class="admin-topbar-title">{{ pageTitle }}</div>
        <div class="admin-topbar-actions">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="site-user-trigger">
              <UserAvatar :avatar="userStore.user?.avatar" :user-id="userStore.user?.id" />
              <span class="site-username">{{ userStore.username }}</span>
              <el-tag size="small" type="danger" effect="plain">管理员</el-tag>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="front">资料下载前台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>
