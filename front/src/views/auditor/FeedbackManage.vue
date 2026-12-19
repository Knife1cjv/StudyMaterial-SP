<script setup>
import { ref, onMounted } from 'vue'
import { getAuditorFeedbacks, handleFeedback as apiHandle } from '../../api/auditor'
import { ElMessage } from 'element-plus'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const currentItem = ref(null)
const reply = ref('')

async function loadData() {
  const res = await getAuditorFeedbacks({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function handleFeedback(item) {
  currentItem.value = item
  reply.value = ''
  showDialog.value = true
}

async function confirmHandle() {
  if (!reply.value) { ElMessage.warning('请输入回复'); return }
  const res = await apiHandle(currentItem.value.id, { reply: reply.value })
  if (res.code === 200) {
    ElMessage.success('回复成功')
    showDialog.value = false
    loadData()
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">用户反馈</div>
    </div>
    <div class="content-card">
      <el-table :data="list" stripe>
        <el-table-column prop="user.realName" label="用户" width="100" />
        <el-table-column prop="title" label="标题" min-width="150" />
        <el-table-column prop="content" label="内容" min-width="250" show-overflow-tooltip />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ ['建议', 'Bug', '投诉', '其他'][row.type - 1] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="warning" size="small">待处理</el-tag>
            <el-tag v-else type="success" size="small">已处理</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" size="small" @click="handleFeedback(row)">处理</el-button>
            <span v-else style="color: #909399; font-size: 12px">{{ row.reply }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center; margin-top: 20px" v-if="total > 0">
        <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
      </div>
    </div>
    <el-dialog v-model="showDialog" title="回复反馈" width="500px">
      <div v-if="currentItem" style="margin-bottom: 16px">
        <h3>{{ currentItem.title }}</h3>
        <p style="color: #606266; margin-top: 8px">{{ currentItem.content }}</p>
      </div>
      <el-input v-model="reply" type="textarea" :rows="3" placeholder="输入回复内容" />
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
