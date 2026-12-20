<script setup>
import { ref, onMounted } from 'vue'
import { getAnnouncements } from '../../api/announcement'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)

async function loadData() {
  const res = await getAnnouncements({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

onMounted(() => loadData())
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">平台公告</div>
    </div>
    <div class="content-card" v-for="item in list" :key="item.id" style="cursor: pointer"
      @click="$router.push('/announcement/' + item.id)">
      <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 8px">
        <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
        <h3 style="font-size: 18px; color: #303133; flex: 1">{{ item.title }}</h3>
      </div>
      <div style="display: flex; gap: 16px; color: #909399; font-size: 13px">
        <span v-if="item.author">{{ item.author.realName }}</span>
        <span>{{ item.createTime }}</span>
        <span><el-icon>
            <View />
          </el-icon> {{ item.viewCount }}</span>
      </div>
    </div>
    <el-empty v-if="list.length === 0" description="暂无公告" />
    <div style="text-align: center; margin-top: 20px" v-if="total > 0">
      <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" @change="loadData" />
    </div>
  </div>
</template>
