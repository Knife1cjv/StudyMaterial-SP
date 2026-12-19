<script setup>
import { ref } from 'vue'
import { exportMaterials } from '../../api/auditor'
import { ElMessage } from 'element-plus'

const loading = ref(false)

async function handleExport() {
  loading.value = true
  try {
    const res = await exportMaterials()
    if (res.code === 200) {
      const data = res.data || []
      const headers = ['ID', '标题', '分类', '下载量', '浏览量', '点赞量', '状态', '上传时间']
      const rows = data.map(m => [m.id, m.title, m.category?.name || '', m.downloadCount, m.viewCount, m.likeCount, m.status, m.createTime])
      const csv = [headers.join(','), ...rows.map(r => r.join(','))].join('\n')
      const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = '学习资料数据_' + new Date().toISOString().slice(0, 10) + '.csv'
      a.click()
      URL.revokeObjectURL(url)
      ElMessage.success('导出成功')
    }
  } catch (e) {
    ElMessage.error('导出失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">数据导出</div>
    </div>
    <div class="content-card">
      <div class="card-header"><span class="card-title">导出资料数据</span></div>
      <p style="color: #606266; margin-bottom: 16px">导出平台所有资料数据为CSV格式</p>
      <el-button type="primary" @click="handleExport" :loading="loading">
        <el-icon>
          <Download />
        </el-icon> 导出资料列表
      </el-button>
    </div>
  </div>
</template>
