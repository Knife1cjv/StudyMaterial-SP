<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminAnnouncements, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '../../api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const editingId = ref(null)
const form = reactive({ title: '', content: '', isTop: 0 })

async function loadData() {
  const res = await getAdminAnnouncements({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function editItem(row) {
  editingId.value = row.id
  form.title = row.title
  form.content = row.content
  form.isTop = row.isTop
  showDialog.value = true
}

async function saveItem() {
  if (editingId.value) {
    await updateAnnouncement(editingId.value, { ...form })
    ElMessage.success('更新成功')
  } else {
    await addAnnouncement({ ...form, status: 1 })
    ElMessage.success('发布成功')
  }
  showDialog.value = false
  loadData()
}

async function deleteItem(id) {
  await deleteAnnouncement(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">公告管理</div>
      <el-button type="primary"
        @click="showDialog = true; editingId = null; form.title = ''; form.content = ''; form.isTop = 0">发布公告</el-button>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="author.realName" label="作者" width="100" />
        <el-table-column label="置顶" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.isTop" type="danger" size="small">置顶</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '已发布' : '草稿'
              }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="70" />
        <el-table-column prop="createTime" label="发布时间" width="170" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="editItem(row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deleteItem(row.id)">
              <template #reference><el-button size="small" type="danger">删除</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="showDialog" :title="editingId ? '编辑公告' : '发布公告'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
        <el-form-item label="置顶"><el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
