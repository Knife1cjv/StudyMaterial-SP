<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getAnnouncementDetail } from '../../api/announcement'

const route = useRoute()
const detail = ref(null)

onMounted(async () => {
  const res = await getAnnouncementDetail(route.params.id)
  if (res.code === 200) detail.value = res.data
})
</script>

<template>
  <div v-if="detail">
    <div class="content-card">
      <h1 style="font-size: 24px; color: #303133; margin-bottom: 12px">{{ detail.title }}</h1>
      <div style="display: flex; gap: 16px; color: #909399; font-size: 13px; margin-bottom: 24px">
        <span v-if="detail.author">{{ detail.author.realName }}</span>
        <span>{{ detail.createTime }}</span>
        <span><el-icon>
            <View />
          </el-icon> {{ detail.viewCount }}</span>
      </div>
      <div style="line-height: 1.8; color: #606266; white-space: pre-wrap">{{ detail.content }}</div>
    </div>
  </div>
</template>