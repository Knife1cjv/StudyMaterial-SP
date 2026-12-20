<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAuditorMaterials, auditMaterial, getMaterialDetail } from '../../api/auditor'
import { ElMessage } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', status: null })
const showAudit = ref(false)
const currentMaterial = ref(null)
const auditStatus = ref(1)
const auditRemark = ref('')
const auditId = ref(null)

async function loadData() {
  const res = await getAuditorMaterials(query)
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function handleAudit(id, status) {
  auditId.value = id
  auditStatus.value = status
  auditRemark.value = ''
  showAudit.value = true
}

async function confirmAudit() {
  if (auditStatus.value === 2 && !auditRemark.value) {
    ElMessage.warning('拒绝时请填写原因')
    return
  }
  const res = await auditMaterial(auditId.value, { status: auditStatus.value, remark: auditRemark.value })
  if (res.code === 200) {
    ElMessage.success('审核成功')
    showAudit.value = false
    loadData()
  } else {
    ElMessage.error(res.message)
  }
}

async function viewDetail(row) {
  const res = await getMaterialDetail(row.id)
  if (res.code === 200) {
    currentMaterial.value = res.data
    showAudit.value = true
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">资料审核</div>
    </div>
    <div class="content-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词"><el-input v-model="query.keyword" placeholder="搜索" clearable /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary"
            @click="() => { query.page = 1; loadData() }">搜索</el-button></el-form-item>
      </el-form>
      <el-table :data="list" stripe>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="user.realName" label="上传者" width="100" />
        <el-table-column prop="category.name" label="分类" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" size="small"
              @click="handleAudit(row.id, 1)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" size="small" @click="handleAudit(row.id, 2)">拒绝</el-button>
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <AppPagination v-model:page="query.page" v-model:size="query.size" :total="total" @change="loadData" />
    </div>

    <!-- 审核弹窗 -->
    <el-dialog v-model="showAudit" title="审核资料" width="500px">
      <div v-if="currentMaterial">
        <h3>{{ currentMaterial.title }}</h3>
        <p style="color: #606266; margin: 12px 0">{{ currentMaterial.description }}</p>
        <p style="color: #909399; font-size: 13px">上传者: {{ currentMaterial.user?.realName }} | 分类: {{
          currentMaterial.category?.name }}</p>
      </div>
      <el-input v-model="auditRemark" type="textarea" :rows="3" placeholder="审核备注（拒绝时必填）" style="margin-top: 16px" />
      <template #footer>
        <el-button @click="showAudit = false">取消</el-button>
        <el-button v-if="auditStatus === 1" type="success" @click="confirmAudit">确认通过</el-button>
        <el-button v-if="auditStatus === 2" type="danger" @click="confirmAudit">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>
