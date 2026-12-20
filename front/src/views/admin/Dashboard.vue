<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getDashboard } from '../../api/admin'
import * as echarts from 'echarts'

const data = ref({})
const chartRef = ref(null)

onMounted(async () => {
  const res = await getDashboard()
  if (res.code === 200) {
    data.value = res.data || {}
    await nextTick()
    initChart()
  }
})

const STATUS_LABELS = { 0: '待审核', 1: '已通过', 2: '已拒绝', 3: '已下架' }

function buildStatusChartData() {
  const breakdown = data.value.materialStats?.statusBreakdown || []
  return breakdown.map(row => ({
    name: STATUS_LABELS[row.status] ?? `状态${row.status}`,
    value: Number(row.count) || 0
  }))
}

function initChart() {
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      label: { show: true, formatter: '{b}: {c}' },
      data: buildStatusChartData()
    }]
  })
}
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">数据概览</div>
    </div>
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon size="28">
            <User />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.userStats?.totalUsers || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green"><el-icon size="28">
            <Reading />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.materialStats?.totalMaterials || 0 }}</div>
          <div class="stat-label">资料总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon size="28">
            <Download />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.downloadStats?.totalDownloads || 0 }}</div>
          <div class="stat-label">下载次数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon red"><el-icon size="28">
            <ChatDotRound />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ data.commentStats?.totalComments || 0 }}</div>
          <div class="stat-label">评论总数</div>
        </div>
      </div>
    </div>
    <div style="display: flex; gap: 24px">
      <div class="content-card" style="flex: 1">
        <div class="card-header"><span class="card-title">资料状态分布</span></div>
        <div ref="chartRef" style="height: 300px"></div>
      </div>
      <div class="content-card" style="flex: 1">
        <div class="card-header"><span class="card-title">系统概况</span></div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="待审核资料">{{ data.materialStats?.pendingMaterials || 0 }}</el-descriptions-item>
          <el-descriptions-item label="待处理举报">{{ data.reportStats?.pendingReports || 0 }}</el-descriptions-item>
          <el-descriptions-item label="待处理反馈">{{ data.feedbackStats?.pendingFeedbacks || 0 }}</el-descriptions-item>
          <el-descriptions-item label="平均评分">{{ data.commentStats?.avgRating ? data.commentStats.avgRating.toFixed(1) :
            '-' }}</el-descriptions-item>
          <el-descriptions-item label="总浏览量">{{ data.materialStats?.totalViews || 0 }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </div>
</template>
