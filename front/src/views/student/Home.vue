<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { useConfigStore } from '../../stores/config'
import { getHotMaterials, getLatestMaterials } from '../../api/material'
import { getAnnouncements } from '../../api/announcement'
import { getPlatformOverview } from '../../api/platform'
import { staticImages } from '../../utils/staticImages'
import MaterialCover from '../../components/MaterialCover.vue'

const userStore = useUserStore()
const configStore = useConfigStore()
const stats = ref({})
const hotMaterials = ref([])
const latestMaterials = ref([])
const announcements = ref([])

const siteName = computed(() => configStore.publicConfig.site_name || '')
const siteDescription = computed(() => configStore.publicConfig.site_description || '')

async function loadData() {
  try {
    await configStore.loadPublicConfig()
    const [hotRes, latestRes, announceRes, overviewRes] = await Promise.all([
      getHotMaterials({ size: 8 }),
      getLatestMaterials({ size: 8 }),
      getAnnouncements({ page: 1, size: 5 }),
      getPlatformOverview()
    ])
    if (hotRes.code === 200) {
      hotMaterials.value = hotRes.data || []
    }
    if (latestRes.code === 200) {
      latestMaterials.value = latestRes.data || []
    }
    if (announceRes.code === 200) {
      announcements.value = announceRes.data?.records || []
    }
    if (overviewRes.code === 200) {
      const d = overviewRes.data || {}
      stats.value = {
        totalMaterials: d.materialStats?.totalMaterials || 0,
        totalDownloads: (d.downloadStats?.totalDownloads ?? d.materialStats?.totalDownloads) || 0,
        totalUsers: d.userStats?.totalUsers || 0,
        totalComments: d.commentStats?.totalComments || 0
      }
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>


<template>
  <div>
    <div class="home-hero" :style="{ '--hero-scene': `url(${staticImages.heroScene})` }">
      <div class="home-hero-inner">
        <div>
          <h1>欢迎来到{{ siteName }}</h1>
          <p>{{ siteDescription }}</p>
          <div style="margin-top: 16px; display: flex; gap: 10px">
            <el-button class="el-btn-radius" type="primary" plain @click="$router.push('/materials')">浏览资料</el-button>
            <el-button class="el-btn-radius" v-if="userStore.isStudent" plain @click="$router.push('/upload')">上传资料</el-button>
          </div>
        </div>
        <div class="home-hero-stat">
          <div class="num">{{ stats.totalMaterials || 0 }}</div>
          <div class="label">优质资料</div>
        </div>
      </div>
    </div>

    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon size="28">
            <Reading />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalMaterials || 0 }}</div>
          <div class="stat-label">资料总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green"><el-icon size="28">
            <Download />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalDownloads || 0 }}</div>
          <div class="stat-label">累计下载</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon size="28">
            <User />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalUsers || 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon red"><el-icon size="28">
            <ChatDotRound />
          </el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalComments || 0 }}</div>
          <div class="stat-label">评论数量</div>
        </div>
      </div>
    </div>

    <div class="content-card" v-if="announcements.length > 0">
      <div class="card-header">
        <span class="card-title">平台公告</span>
        <el-link type="primary" @click="$router.push('/announcements')">查看更多</el-link>
      </div>
      <div v-for="item in announcements.slice(0, 3)" :key="item.id"
        style="padding: 12px 0; border-bottom: 1px solid #f0f0f0; cursor: pointer"
        @click="$router.push('/announcement/' + item.id)">
        <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 4px">
          <el-tag v-if="item.isTop" type="danger" size="small">置顶</el-tag>
          <span style="font-size: 15px; font-weight: 500; color: var(--color-text)">{{ item.title }}</span>
        </div>
        <div style="font-size: 12px; color: #909399">{{ item.createTime }}</div>
      </div>
    </div>

    <div class="content-card">
      <div class="card-header">
        <span class="card-title">热门资料</span>
        <el-link type="primary" @click="$router.push('/materials')">查看更多</el-link>
      </div>
      <div class="material-grid">
        <div class="material-card" v-for="item in hotMaterials" :key="item.id"
          @click="$router.push('/material/' + item.id)">
          <MaterialCover :cover-image="item.coverImage" :material-id="item.id" />
          <div class="material-info">
            <div class="material-title">{{ item.title }}</div>
            <div class="material-meta">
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
              <span v-if="item.price > 0" class="text-soft-warm">{{ item.price }}积分</span>
              <span v-else class="text-soft-green">免费</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="card-header">
        <span class="card-title">最新资料</span>
      </div>
      <div class="material-grid">
        <div class="material-card" v-for="item in latestMaterials" :key="item.id"
          @click="$router.push('/material/' + item.id)">
          <MaterialCover :cover-image="item.coverImage" :material-id="item.id" />
          <div class="material-info">
            <div class="material-title">{{ item.title }}</div>
            <div class="material-meta">
              <span v-if="item.category">{{ item.category.name }}</span>
            </div>
            <div class="material-stats">
              <span><el-icon>
                  <View />
                </el-icon> {{ item.viewCount }}</span>
              <span><el-icon>
                  <Download />
                </el-icon> {{ item.downloadCount }}</span>
              <span v-if="item.price > 0" class="text-soft-warm">{{ item.price }}积分</span>
              <span v-else class="text-soft-green">免费</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
