<script setup>
import { ref, onMounted } from 'vue'
import { getAuditorDashboard } from '../../api/auditor'

const stats = ref({})

onMounted(async () => {
  const res = await getAuditorDashboard()
  if (res.code === 200) {
    stats.value = {
      pendingMaterials: res.data?.pendingMaterials || 0,
      pendingReports: res.data?.reportStats?.pendingReports || 0,
      pendingFeedbacks: res.data?.feedbackStats?.pendingFeedbacks || 0
    }
  }
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">审核工作台</div>
    </div>
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon size="28">
            <Document />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingMaterials || 0 }}</div>
          <div class="stat-label">待审核资料</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon red"><el-icon size="28">
            <Warning />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingReports || 0 }}</div>
          <div class="stat-label">待处理举报</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon size="28">
            <Service />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingFeedbacks || 0 }}</div>
          <div class="stat-label">待处理反馈</div>
        </div>
      </div>
    </div>
    <div style="display: flex; gap: 24px">
      <div class="content-card" style="flex: 1">
        <div class="card-header"><span class="card-title">快捷操作</span></div>
        <div style="display: flex; gap: 16px; flex-wrap: wrap">
          <el-button type="primary" @click="$router.push('/auditor/materials')">审核资料</el-button>
          <el-button type="warning" @click="$router.push('/auditor/reports')">处理举报</el-button>
          <el-button type="success" @click="$router.push('/auditor/feedbacks')">处理反馈</el-button>
          <el-button @click="$router.push('/auditor/statistics')">查看统计</el-button>
          <el-button @click="$router.push('/auditor/work-logs')">工作日志</el-button>
        </div>
      </div>
    </div>
  </div>
</template>
