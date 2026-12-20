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
const pageTitle = computed(() => route.meta.title || '资料审核')
const roleLabel = computed(() => (userStore.isAdmin ? '管理员' : '审核员'))

function handleCommand(command) {
  if (command === 'front') {
    router.push('/materials')
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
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
        <span class="admin-sidebar-title">资料审核</span>
        <span class="admin-sidebar-sub">{{ siteName }}</span>
      </div>
      <el-menu :default-active="activeMenu" class="admin-sidebar-menu" router>
        <el-menu-item index="/auditor/dashboard">
          <el-icon>
            <Monitor />
          </el-icon>
          <span>审核工作台</span>
        </el-menu-item>
        <el-menu-item index="/auditor/materials">
          <el-icon>
            <DocumentChecked />
          </el-icon>
          <span>资料审核</span>
        </el-menu-item>
        <el-menu-item index="/auditor/categories">
          <el-icon>
            <Menu />
          </el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/auditor/reports">
          <el-icon>
            <Warning />
          </el-icon>
          <span>举报处理</span>
        </el-menu-item>
        <el-menu-item index="/auditor/statistics">
          <el-icon>
            <DataLine />
          </el-icon>
          <span>数据统计</span>
        </el-menu-item>
        <el-menu-item index="/auditor/feedbacks">
          <el-icon>
            <ChatLineRound />
          </el-icon>
          <span>用户反馈</span>
        </el-menu-item>
        <el-menu-item index="/auditor/work-logs">
          <el-icon>
            <Notebook />
          </el-icon>
          <span>工作日志</span>
        </el-menu-item>
        <el-menu-item index="/auditor/export">
          <el-icon>
            <Download />
          </el-icon>
          <span>数据导出</span>
        </el-menu-item>
        <el-menu-item index="/auditor/notifications">
          <el-icon>
            <Bell />
          </el-icon>
          <span>消息管理</span>
        </el-menu-item>
      </el-menu>
      <div class="admin-sidebar-footer">
        <el-button text type="primary" @click="$router.push('/materials')">
          <el-icon>
            <Back />
          </el-icon>
          返回资料下载
        </el-button>
        <el-button v-if="userStore.isAdmin" text type="primary" style="margin-top: 4px"
          @click="$router.push('/admin/dashboard')">
          进入系统管理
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
              <el-tag size="small" type="warning" effect="plain">{{ roleLabel }}</el-tag>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="front">资料下载前台</el-dropdown-item>
                <el-dropdown-item v-if="userStore.isAdmin" command="admin">系统管理</el-dropdown-item>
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
