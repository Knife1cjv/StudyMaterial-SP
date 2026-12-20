<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  getAuditorCategories,
  getAuditorCategoryPage,
  addAuditorCategory,
  updateAuditorCategory,
  deleteAuditorCategory
} from '../../api/auditor'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const allCategories = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showDialog = ref(false)
const editingId = ref(null)
const form = reactive({ name: '', parentId: 0, sortOrder: 0 })

function openCreate() {
  showDialog.value = true
  editingId.value = null
  form.name = ''
  form.parentId = 0
  form.sortOrder = 0
}

async function loadAllCategories() {
  const res = await getAuditorCategories()
  if (res.code === 200) allCategories.value = res.data || []
}

async function loadData() {
  const res = await getAuditorCategoryPage({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function editCategory(row) {
  editingId.value = row.id
  form.name = row.name
  form.parentId = row.parentId
  form.sortOrder = row.sortOrder
  showDialog.value = true
}

async function saveCategory() {
  if (editingId.value) {
    await updateAuditorCategory(editingId.value, { ...form })
    ElMessage.success('更新成功')
  } else {
    await addAuditorCategory({ ...form, status: 1 })
    ElMessage.success('添加成功')
  }
  showDialog.value = false
  loadAllCategories()
  loadData()
}

async function deleteCategory(id) {
  await ElMessageBox.confirm('确定删除吗？')
  await deleteAuditorCategory(id)
  ElMessage.success('删除成功')
  loadAllCategories()
  loadData()
}

onMounted(() => {
  loadAllCategories()
  loadData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">分类管理</div>
      <el-button type="primary" @click="openCreate">新增分类</el-button>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe row-key="id">
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="parentId" label="父级ID" width="90" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="editCategory(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCategory(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
    </div>
    <el-dialog v-model="showDialog" :title="editingId ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" clearable filterable>
            <el-option label="顶级分类" :value="0" />
            <el-option v-for="c in allCategories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
