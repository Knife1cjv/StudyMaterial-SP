<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { getFavoriteList } from '../../api/favorite'
import MaterialCover from '../../components/MaterialCover.vue'
import GuestLoginPrompt from '../../components/GuestLoginPrompt.vue'
import AppPagination from '../../components/AppPagination.vue'

const userStore = useUserStore()

const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)

async function loadData() {
  const res = await getFavoriteList({ page: page.value, size: pageSize.value })
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) loadData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">我的收藏</div>
    </div>
    <GuestLoginPrompt v-if="!userStore.isLoggedIn" description="登录后查看与管理收藏的资料" />
    <template v-else>
      <div class="material-grid">
        <div class="material-card" v-for="item in list" :key="item.id"
          @click="$router.push('/material/' + item.materialId)">
          <MaterialCover :cover-image="item.material?.coverImage" :material-id="item.material?.id" />
          <div class="material-info">
            <div class="material-title">{{ item.material?.title || '资料已删除' }}</div>
            <div class="material-meta">
              <span>{{ item.createTime }}</span>
            </div>
            <div class="material-stats">
              <span><el-icon>
                  <Download />
                </el-icon> {{ item.material?.downloadCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="list.length === 0" description="暂无收藏" />
      <AppPagination v-model:page="page" v-model:size="pageSize" :total="total" :page-sizes="[12, 24, 48]"
        @change="loadData" />
    </template>
  </div>
</template>
