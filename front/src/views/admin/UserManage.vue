<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUsers, toggleUserStatus } from '../../api/admin'
import AppPagination from '../../components/AppPagination.vue'
import { ElMessage } from 'element-plus'

const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', role: null, status: null })

async function loadData() {
  const res = await getUsers(query)
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

async function toggleStatus(id) {
  await toggleUserStatus(id)
  ElMessage.success('操作成功')
  loadData()
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">用户管理</div>
    </div>
    <div class="content-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="搜索"><el-input v-model="query.keyword" placeholder="用户名/昵称/邮箱" clearable /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="query.role" clearable placeholder="全部">
            <el-option label="学生" :value="0" />
            <el-option label="审核员" :value="1" />
            <el-option label="管理员" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">搜索</el-button></el-form-item>
      </el-form>
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="昵称" width="100" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="['success', 'warning', 'danger'][row.role]" size="small">{{ ['学生', '审核员', '管理员'][row.role]
              }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '禁用'
              }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="80" />
        <el-table-column prop="createTime" label="注册时间" width="170" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button :type="row.status === 1 ? 'danger' : 'success'" size="small" @click="toggleStatus(row.id)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="query.page" v-model:size="query.size" :total="total" @change="loadData" />
      </div>
    </div>
  </div>
</template>
