<script setup>
import { ref, onMounted } from 'vue'
import { getAuditorNotifications } from '../../api/auditor'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

async function loadData() {
  const res = await getAuditorNotifications({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">消息管理</div>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ ['', '系统', '审核', '下载', '评论'][row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.isRead ? 'info' : 'primary'" size="small">{{ row.isRead ? '已读' : '未读' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
      </div>
    </div>
  </div>
</template>
