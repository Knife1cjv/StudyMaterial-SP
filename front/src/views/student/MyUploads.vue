<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getMyUploads, deleteMyMaterial } from '../../api/material'
import { ElMessage } from 'element-plus'
import GuestLoginPrompt from '../../components/GuestLoginPrompt.vue'
import AppPagination from '../../components/AppPagination.vue'

const userStore = useUserStore()
const router = useRouter()

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

function goEdit(id) {
  router.push(`/upload/${id}`)
}

async function handleDelete(id) {
  const res = await deleteMyMaterial(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

async function loadData() {
  const res = await getMyUploads({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) loadData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">我的上传</div>
    </div>
    <GuestLoginPrompt v-if="!userStore.isLoggedIn" description="登录后查看已上传的资料" />
    <div v-else class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="category.name" label="分类" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else-if="row.status === 2" type="danger">已拒绝</el-tag>
            <el-tag v-else type="info">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载" width="80" />
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="createTime" label="上传时间" width="170" />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="goEdit(row.id)">修改</el-button>
            <el-popconfirm title="确定删除该资料吗？删除后不可恢复" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>