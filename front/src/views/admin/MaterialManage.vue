<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminMaterials, updateMaterialStatus, deleteMaterial } from '../../api/admin'
import { ElMessage } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })

async function loadData() {
  const res = await getAdminMaterials(query)
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

async function updateStatus(id, status) {
  const res = await updateMaterialStatus(id, status)
  if (res.code === 200) {
    ElMessage.success('操作成功')
    loadData()
  } else {
    ElMessage.error(res.message || '操作失败')
  }
}

async function deleteItem(id) {
  const res = await deleteMaterial(id)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    loadData()
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">资料管理</div>
    </div>
    <div class="content-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="搜索"><el-input v-model="query.keyword" placeholder="搜索资料" clearable /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">搜索</el-button></el-form-item>
      </el-form>
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="user.realName" label="上传者" width="100" />
        <el-table-column prop="category.name" label="分类" width="100" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success" size="small">已通过</el-tag>
            <el-tag v-else type="danger" size="small">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载" width="70" />
        <el-table-column prop="viewCount" label="浏览" width="70" />
        <el-table-column prop="createTime" label="上传时间" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 1" type="success" size="small"
              @click="updateStatus(row.id, 1)">通过</el-button>
            <el-button v-if="row.status !== 2" type="warning" size="small"
              @click="updateStatus(row.id, 2)">拒绝</el-button>
            <el-popconfirm title="确定永久删除该资料吗？删除后不可恢复。" @confirm="deleteItem(row.id)">
              <template #reference><el-button type="danger" size="small">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <AppPagination v-model:page="query.page" v-model:size="query.size" :total="total" @change="loadData" />
    </div>
  </div>
</template>
