<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMaterialList } from '../../api/material'
import { getCategoryTree } from '../../api/category'
import MaterialCover from '../../components/MaterialCover.vue'
import AppPagination from '../../components/AppPagination.vue'

const list = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ page: 1, size: 12, keyword: '', categoryId: null })

async function loadData() {
  const res = await getMaterialList(query)
  if (res.code === 200) {
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  }
}

function resetQuery() {
  query.keyword = ''
  query.categoryId = null
  query.page = 1
  loadData()
}

onMounted(async () => {
  const catRes = await getCategoryTree()
  if (catRes.code === 200) {
    const flat = []
    catRes.data.forEach(c => {
      flat.push(c)
      if (c.children) c.children.forEach(gc => flat.push(gc))
    })
    categories.value = flat
  }
  loadData()
})
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">资料下载</div>
      <div class="page-desc">海量学习资料，无需登录即可下载</div>
    </div>

    <!-- 搜索筛选 -->
    <div class="content-card">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="搜索资料" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable @change="loadData">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 资料列表 -->
    <div class="material-grid">
      <div class="material-card" v-for="item in list" :key="item.id" @click="$router.push('/material/' + item.id)">
        <MaterialCover :cover-image="item.coverImage" :material-id="item.id" />
        <div class="material-info">
          <div class="material-title">{{ item.title }}</div>
          <div class="material-meta">
            <span v-if="item.user">{{ item.user.realName }}</span>
            <span v-if="item.category">{{ item.category.name }}</span>
          </div>
          <div class="material-stats">
            <span><el-icon>
                <View />
              </el-icon> {{ item.viewCount }}</span>
            <span><el-icon>
                <Download />
              </el-icon> {{ item.downloadCount }}</span>
            <span><el-icon>
                <Star />
              </el-icon> {{ item.likeCount }}</span>
            <span v-if="item.price > 0" style="color: #E6A23C; font-weight: 600">{{ item.price }}积分</span>
            <span v-else style="color: #67C23A; font-weight: 600">免费</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="list.length === 0" description="暂无资料" />

    <AppPagination v-model:page="query.page" v-model:size="query.size" :total="total" :page-sizes="[12, 24, 48]"
      @change="loadData" />
  </div>
</template>