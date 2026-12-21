<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { getMaterialDetail, downloadMaterial, toggleFavorite, toggleLike, getMaterialComments } from '../../api/material'
import { addComment } from '../../api/comment'
import { addReport } from '../../api/report'
import { deleteMaterial as adminDeleteMaterial } from '../../api/admin'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { formatMaterialDownloadDisplay } from '../../utils/download'
import MaterialCover from '../../components/MaterialCover.vue'
import UserAvatar from '../../components/UserAvatar.vue'
import AppPagination from '../../components/AppPagination.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const material = ref(null)
const comments = ref({ records: [], total: 0 })
const commentForm = reactive({ content: '', rating: 5 })
const showReportDialog = ref(false)
const reportForm = reactive({ reason: '', description: '' })
const reportTarget = ref({ targetType: 1, targetId: null, title: '举报资料' })
const commentPage = ref(1)
const commentSize = ref(10)
const showDownloadDialog = ref(false)
const downloadInfo = reactive({ fileUrl: '', fileName: '' })

async function loadComments() {
  const id = route.params.id
  const commRes = await getMaterialComments(id, { page: commentPage.value, size: commentSize.value })
  if (commRes.code === 200) comments.value = commRes.data
}

async function loadData() {
  const id = route.params.id
  const res = await getMaterialDetail(id)
  if (res.code === 200) material.value = res.data
  commentPage.value = 1
  await loadComments()
}

async function handleDownload() {
  const res = await downloadMaterial(material.value.id)
  if (res.code === 200) {
    const cost = res.data?.pointsCost || 0
    const remain = res.data?.remainingPoints
    if (res.data?.fileUrl) {
      downloadInfo.fileUrl = formatMaterialDownloadDisplay(res.data.fileUrl)
      downloadInfo.fileName = res.data.fileName || ''
      showDownloadDialog.value = true
    }
    if (userStore.isLoggedIn) {
      try {
        await userStore.fetchUserInfo()
      } catch {
        // 积分刷新失败不影响下载结果展示
      }
    }
    if (cost > 0) {
      ElMessage.success(`已扣 ${cost} 积分${remain != null ? `，当前剩余 ${remain} 积分` : ''}`)
    } else if (!userStore.isLoggedIn) {
      ElMessage.success('游客下载不扣积分，请查看下载链接')
    } else {
      ElMessage.success('下载成功，请查看下载链接')
    }
    loadData()
  } else {
    ElMessage.error(res.message || '下载失败')
  }
}

async function copyDownloadLink() {
  const text = downloadInfo.fileUrl
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.warning('复制失败，请手动选中复制')
  }
}

async function handleFavorite() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  const res = await toggleFavorite(material.value.id)
  if (res.code === 200) {
    material.value.isFavorited = res.data
    material.value.favoriteCount = Math.max(0, (material.value.favoriteCount || 0) + (res.data ? 1 : -1))
    ElMessage.success(res.data ? '收藏成功' : '已取消收藏')
  }
}

async function handleLike() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  const res = await toggleLike(material.value.id)
  if (res.code === 200) {
    material.value.isLiked = res.data
    material.value.likeCount = Math.max(0, (material.value.likeCount || 0) + (res.data ? 1 : -1))
    ElMessage.success(res.data ? '点赞成功' : '已取消点赞')
  }
}

async function submitComment() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  if (!commentForm.content) { ElMessage.warning('请输入评论内容'); return }
  const res = await addComment({
    materialId: material.value.id,
    content: commentForm.content,
    rating: commentForm.rating
  })
  if (res.code === 200) {
    ElMessage.success('评论成功')
    commentForm.content = ''
    loadData()
  } else {
    ElMessage.error(res.message || '评论失败')
  }
}

async function handleAdminDelete() {
  const res = await adminDeleteMaterial(material.value.id)
  if (res.code === 200) {
    ElMessage.success('资料已删除')
    router.push('/admin/materials')
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

function openMaterialReport() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  reportTarget.value = { targetType: 1, targetId: material.value.id, title: '举报资料' }
  reportForm.reason = ''
  reportForm.description = ''
  showReportDialog.value = true
}

function openCommentReport(comment) {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  if (!comment?.id) return
  reportTarget.value = { targetType: 2, targetId: comment.id, title: '举报评论' }
  reportForm.reason = ''
  reportForm.description = ''
  showReportDialog.value = true
}

async function submitReport() {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  if (!reportForm.reason) { ElMessage.warning('请选择举报原因'); return }
  const res = await addReport({
    targetType: reportTarget.value.targetType,
    targetId: reportTarget.value.targetId,
    reason: reportForm.reason,
    description: reportForm.description
  })
  if (res.code === 200) {
    ElMessage.success('举报已提交')
    showReportDialog.value = false
    reportForm.reason = ''
    reportForm.description = ''
  } else {
    ElMessage.error(res.message || '提交失败')
  }
}

onMounted(() => loadData())
</script>

<template>
  <div v-if="material">
    <div class="content-card material-detail-hero">
      <div class="material-detail-layout">
        <div class="material-detail-cover-wrap">
          <MaterialCover :cover-image="material.coverImage" img-class="material-detail-cover" />
        </div>
        <div class="material-detail-main">
          <h1 class="material-detail-title">{{ material.title }}</h1>
          <div class="material-detail-tags">
            <el-tag v-if="material.category" type="primary" effect="light">{{ material.category.name }}</el-tag>
            <el-tag v-if="material.subject" type="success" effect="light">{{ material.subject.name }}</el-tag>
            <el-tag v-if="material.status === 1" type="success" effect="light">已通过</el-tag>
            <el-tag v-else-if="material.status === 0" type="warning" effect="light">审核中</el-tag>
          </div>
          <p class="material-detail-desc">{{ material.description }}</p>
          <div class="material-detail-stats">
            <span v-if="material.user">
              <el-icon>
                <User />
              </el-icon> {{ material.user.realName }}
            </span>
            <span><el-icon>
                <View />
              </el-icon> {{ material.viewCount }} 次浏览</span>
            <span><el-icon>
                <Download />
              </el-icon> {{ material.downloadCount }} 次下载</span>
            <span><el-icon>
                <Star />
              </el-icon> {{ material.likeCount }} 次点赞</span>
            <span><el-icon>
                <CollectionTag />
              </el-icon> {{ material.favoriteCount || 0 }} 次收藏</span>
          </div>
          <div class="material-detail-actions">
            <span v-if="material.price > 0" class="material-detail-price text-soft-warm">{{ material.price }} 积分</span>
            <span v-else class="material-detail-price text-soft-green">免费</span>
            <el-button type="primary" size="large" @click="handleDownload">
              <el-icon>
                <Download />
              </el-icon> 下载资料
            </el-button>
            <el-button :type="material.isFavorited ? 'warning' : 'default'" size="large" @click="handleFavorite">
              <el-icon>
                <Star />
              </el-icon> {{ material.isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button :type="material.isLiked ? 'danger' : 'default'" size="large" @click="handleLike">
              <el-icon>
                <CircleCheck />
              </el-icon> {{ material.isLiked ? '已点赞' : '点赞' }}
            </el-button>
            <el-button v-if="material.status === 1" size="large" @click="openMaterialReport">举报资料</el-button>
            <el-popconfirm v-if="userStore.isAdmin" title="确定删除该资料吗？" @confirm="handleAdminDelete">
              <template #reference>
                <el-button type="danger" size="large">删除资料</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>
    </div>

    <!-- 详情内容 -->
    <div class="content-card">
      <div class="card-header">
        <span class="card-title">资料详情</span>
      </div>
      <div style="line-height: 1.8; color: #606266; white-space: pre-wrap">{{ material.content }}</div>
    </div>

    <!-- 标签 -->
    <div class="content-card" v-if="material.tags">
      <div class="card-header">
        <span class="card-title">标签</span>
      </div>
      <div>
        <el-tag v-for="tag in material.tags.split(',')" :key="tag" style="margin-right: 8px; margin-bottom: 8px">{{ tag
          }}</el-tag>
      </div>
    </div>

    <!-- 评论区 -->
    <div class="content-card">
      <div class="card-header">
        <span class="card-title">评论 ({{ comments.total || 0 }})</span>
      </div>
      <!-- 发表评论 -->
      <div style="display: flex; gap: 12px; margin-bottom: 20px">
        <el-input v-model="commentForm.content" type="textarea" :rows="2" placeholder="写下你的评论..." />
        <div style="display: flex; flex-direction: column; gap: 8px">
          <el-rate v-model="commentForm.rating" />
          <el-button type="primary" @click="submitComment">发表</el-button>
        </div>
      </div>
      <!-- 评论列表 -->
      <div v-for="item in comments.records" :key="item.id" style="padding: 16px 0; border-bottom: 1px solid #f0f0f0">
        <div style="display: flex; gap: 12px">
          <UserAvatar :avatar="item.user?.avatar" img-class=""
            :img-style="{ width: '40px', height: '40px', borderRadius: '50%', objectFit: 'cover' }" />
          <div style="flex: 1">
            <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 4px; flex-wrap: wrap">
              <span style="font-weight: 600; color: #303133">{{ item.user?.realName }}</span>
              <el-rate v-if="item.rating" v-model="item.rating" disabled size="small" />
              <span style="color: #909399; font-size: 12px">{{ item.createTime }}</span>
              <el-button link type="danger" size="small" @click="openCommentReport(item)">举报评论</el-button>
            </div>
            <div style="color: #606266; line-height: 1.6">{{ item.content }}</div>
            <!-- 子评论 -->
            <div v-if="item.children && item.children.length > 0"
              style="margin-top: 12px; padding-left: 20px; border-left: 3px solid #eee">
              <div v-for="child in item.children" :key="child.id"
                style="padding: 8px 0; display: flex; flex-wrap: wrap; align-items: center; gap: 6px">
                <span style="font-weight: 500; color: #303133">{{ child.user?.realName }}</span>
                <span v-if="child.replyUser" style="color: #909399"> 回复 </span>
                <span v-if="child.replyUser" style="font-weight: 500; color: #303133">{{ child.replyUser?.realName
                  }}</span>
                <span style="color: #606266">: {{ child.content }}</span>
                <span style="color: #c0c4cc; font-size: 12px">{{ child.createTime }}</span>
                <el-button link type="danger" size="small" @click="openCommentReport(child)">举报</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
      <el-empty v-if="!comments.records || comments.records.length === 0" description="暂无评论" />
      <AppPagination v-model:page="commentPage" v-model:size="commentSize" :total="comments.total || 0"
        :page-sizes="[10, 20, 50]" @change="loadComments" />
    </div>

    <el-dialog v-model="showDownloadDialog" title="下载链接" width="560px">
      <p class="download-link-tip">请复制下方链接，在浏览器或网盘 App 中自行打开（本站不会自动跳转）。</p>
      <el-form label-width="80px">
        <el-form-item label="下载链接">
          <el-input :model-value="downloadInfo.fileUrl" readonly>
            <template #append>
              <el-button @click="copyDownloadLink">复制</el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item v-if="downloadInfo.fileName" label="链接说明">
          <span class="download-link-desc">{{ downloadInfo.fileName }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button type="primary" @click="showDownloadDialog = false">知道了</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showReportDialog" :title="reportTarget.title" width="480px">
      <el-form label-width="80px">
        <el-form-item label="原因" required>
          <el-select v-model="reportForm.reason" placeholder="请选择">
            <template v-if="reportTarget.targetType === 2">
              <el-option label="恶意评论" value="恶意评论" />
              <el-option label="辱骂/人身攻击" value="辱骂人身攻击" />
              <el-option label="广告 spam" value="广告" />
              <el-option label="其他" value="其他" />
            </template>
            <template v-else>
              <el-option label="侵权" value="侵权" />
              <el-option label="虚假内容" value="虚假内容" />
              <el-option label="广告 spam" value="广告" />
              <el-option label="其他" value="其他" />
            </template>
          </el-select>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="reportForm.description" type="textarea" :rows="3" placeholder="补充说明（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.download-link-tip {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.5;
}

.download-link-desc {
  color: var(--el-text-color-regular);
  word-break: break-all;
}
</style>
