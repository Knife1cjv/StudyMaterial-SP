<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { getNotifications, markAsRead, markAllAsRead } from '../../api/notification'
import { ElMessage } from 'element-plus'
import GuestLoginPrompt from '../../components/GuestLoginPrompt.vue'
import AppPagination from '../../components/AppPagination.vue'

const userStore = useUserStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

async function loadData() {
  const res = await getNotifications({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

async function readItem(item) {
  if (!item.isRead) {
    await markAsRead(item.id)
    item.isRead = 1
  }
}

async function readAll() {
  await markAllAsRead()
  ElMessage.success('已全部标记为已读')
  loadData()
}

onMounted(() => {
  if (userStore.isLoggedIn) loadData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">消息通知</div>
      <div v-if="userStore.isLoggedIn" style="margin-top: 8px"><el-button size="small" @click="readAll">全部已读</el-button>
      </div>
    </div>
    <GuestLoginPrompt v-if="!userStore.isLoggedIn" description="登录后查看消息通知" />
    <div v-else class="content-card">
      <div v-for="item in list" :key="item.id"
        :style="{ padding: '16px', borderBottom: '1px solid #f0f0f0', background: item.isRead ? '' : '#f0f9ff', cursor: 'pointer' }"
        @click="readItem(item)">
        <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 4px">
          <el-badge :is-dot="!item.isRead" type="primary">
            <el-tag v-if="item.type === 1" size="small">系统</el-tag>
            <el-tag v-else-if="item.type === 2" size="small" type="success">审核</el-tag>
            <el-tag v-else-if="item.type === 3" size="small" type="warning">下载</el-tag>
            <el-tag v-else size="small" type="info">评论</el-tag>
          </el-badge>
          <span style="font-weight: 500; color: #303133">{{ item.title }}</span>
        </div>
        <div style="color: #606266; font-size: 14px; margin-bottom: 4px">{{ item.content }}</div>
        <div style="color: #c0c4cc; font-size: 12px">{{ item.createTime }}</div>
      </div>
      <el-empty v-if="list.length === 0" description="暂无通知" />
      <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>