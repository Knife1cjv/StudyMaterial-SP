<script setup>
import { ref, onMounted } from 'vue'
import { getAdminReports, handleReport } from '../../api/admin'
import { ElMessage } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const currentId = ref(null)
const currentRow = ref(null)
const remark = ref('')
const handleAction = ref(0)

async function loadData() {
  const res = await getAdminReports({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function showHandle(row) {
  currentId.value = row.id
  currentRow.value = row
  remark.value = ''
  handleAction.value = 0
  showDialog.value = true
}

async function confirmHandle(status) {
  const payload = { status, remark: remark.value }
  if (status === 1) {
    payload.action = handleAction.value
  }
  const res = await handleReport(currentId.value, payload)
  if (res.code === 200) {
    ElMessage.success('处理成功')
    showDialog.value = false
    loadData()
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">举报管理</div>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="reporter.realName" label="举报人" width="100" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ ['', '资料', '评论', '用户'][row.targetType] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="原因" width="100" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">待处理</el-tag>
            <el-tag v-else-if="row.status === 1" type="success" size="small">已处理</el-tag>
            <el-tag v-else type="info" size="small">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" size="small" @click="showHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="showDialog" title="处理举报" width="440px">
      <div v-if="currentRow" class="handle-target">
        举报类型：<strong>{{ ['', '资料', '评论', '用户'][currentRow.targetType] }}</strong>
      </div>
      <div class="handle-section">
        <div class="handle-label">通过时处置（可选）</div>
        <el-radio-group v-model="handleAction" class="handle-actions">
          <el-radio :value="0">仅标记已处理，不删除不禁用</el-radio>
          <el-radio v-if="currentRow && currentRow.targetType !== 3" :value="1">删除被举报内容</el-radio>
          <el-radio :value="2">
            {{ currentRow && currentRow.targetType === 3 ? '禁用被举报用户' : '禁用内容发布者' }}
          </el-radio>
        </el-radio-group>
      </div>
      <el-input v-model="remark" type="textarea" :rows="3" placeholder="处理备注" />
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="success" @click="confirmHandle(1)">通过举报</el-button>
        <el-button type="info" @click="confirmHandle(2)">驳回举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>


<style scoped>
.handle-target {
  margin-bottom: 12px;
  font-size: 14px;
}

.handle-section {
  margin-bottom: 12px;
}

.handle-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.handle-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}
</style>
