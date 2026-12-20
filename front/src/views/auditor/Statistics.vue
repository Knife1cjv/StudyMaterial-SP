<script setup>
import { ref, computed, onMounted } from 'vue'
import { getAuditorStatistics } from '../../api/auditor'
import AppPagination from '../../components/AppPagination.vue'

const stats = ref({})
const categoryStats = ref([])
const catPage = ref(1)
const catSize = ref(10)

const pagedCategoryStats = computed(() => {
  const start = (catPage.value - 1) * catSize.value
  return categoryStats.value.slice(start, start + catSize.value)
})

onMounted(async () => {
  const res = await getAuditorStatistics()
  if (res.code === 200) {
    stats.value = res.data?.materialStats || {}
    categoryStats.value = res.data?.categoryStats || []
  }
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">数据统计</div>
    </div>
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon size="28">
            <Document />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalMaterials || 0 }}</div>
          <div class="stat-label">资料总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green"><el-icon size="28">
            <CircleCheck />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.approvedMaterials || 0 }}</div>
          <div class="stat-label">已审核</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon size="28">
            <Clock />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.pendingMaterials || 0 }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </div>
    </div>
    <div class="content-card">
      <div class="card-header"><span class="card-title">分类统计</span></div>
      <el-table :data="pagedCategoryStats" stripe>
        <el-table-column prop="name" label="分类" />
        <el-table-column prop="count" label="资料数量" />
      </el-table>
      <AppPagination v-model:page="catPage" v-model:size="catSize" :total="categoryStats.length" @change="() => { }" />
    </div>
  </div>
</template>
