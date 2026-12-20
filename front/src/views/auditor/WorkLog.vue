<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getWorkLogs, addWorkLog } from '../../api/auditor'
import { ElMessage } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const form = reactive({ logDate: '', content: '', summary: '', durationHours: 1 })

async function loadData() {
  const res = await getWorkLogs({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

async function saveLog() {
  if (!form.logDate || !form.content) { ElMessage.warning('请填写完整'); return }
  await addWorkLog({ ...form })
  ElMessage.success('日志已保存')
  showDialog.value = false
  loadData()
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">工作日志</div>
      <el-button type="primary" @click="showDialog = true">新增日志</el-button>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="logDate" label="日期" width="120" />
        <el-table-column prop="content" label="工作内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="summary" label="总结" min-width="200" show-overflow-tooltip />
        <el-table-column prop="durationHours" label="时长(h)" width="80" />
        <el-table-column prop="createTime" label="记录时间" width="170" />
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="showDialog" title="新增工作日志" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="日期"><el-date-picker v-model="form.logDate" type="date"
            value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="工作内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="工作总结"><el-input v-model="form.summary" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="工作时长"><el-input-number v-model="form.durationHours" :min="0.5" :max="24"
            :step="0.5" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveLog">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
