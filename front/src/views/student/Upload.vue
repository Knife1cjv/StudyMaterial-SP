<template>
  <div>
    <div class="page-header">
      <div class="page-title">{{ isEdit ? '修改资料' : '上传资料' }}</div>
      <div class="page-desc">
        {{ isEdit ? '保存后将重新进入待审核，审核通过前他人无法下载' : '分享你的学习资料，帮助更多同学' }}
      </div>
    </div>
    <GuestLoginPrompt v-if="!userStore.isLoggedIn" description="登录后可上传资料" />
    <div v-else class="content-card" style="max-width: 700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="large" v-loading="pageLoading">
        <el-form-item label="资料标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资料标题" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="积分价格">
          <el-input-number v-model="form.price" :min="0" :max="100" />
          <span style="color: var(--color-text-secondary); margin-left: 8px">设为0则免费</span>
        </el-form-item>
        <el-form-item label="资料描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入资料描述" />
        </el-form-item>
        <el-form-item label="详细内容">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入详细内容" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        <el-form-item label="下载链接" prop="fileUrl">
          <el-input
            v-model="form.fileUrl"
            placeholder="网盘分享链接、提取码说明或任意下载指引文字"
            clearable
          />
          <div class="form-field-tip">用户获取下载时将展示此处填写的内容（不会自动跳转），无需固定 http 开头</div>
        </el-form-item>
        <el-form-item label="链接说明">
          <el-input v-model="form.fileName" placeholder="选填，如：百度网盘-提取码abcd" />
        </el-form-item>
        <el-form-item label="封面图片">
          <ImageUpload v-model="form.coverImage" category="covers" button-text="上传封面" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            {{ isEdit ? '保存修改' : '提交上传' }}
          </el-button>
          <el-button @click="$router.push('/my-uploads')">返回</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import GuestLoginPrompt from '../../components/GuestLoginPrompt.vue'

const userStore = useUserStore()
import { addMaterial, updateMaterial, getMaterialDetail } from '../../api/material'
import { getCategoryList } from '../../api/category'
import { ElMessage } from 'element-plus'
import ImageUpload from '../../components/ImageUpload.vue'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const pageLoading = ref(false)
const categories = ref([])

const editId = computed(() => {
  const raw = route.params.id
  if (raw == null || raw === '') return null
  const n = Number(raw)
  return Number.isFinite(n) ? n : null
})
const isEdit = computed(() => editId.value != null)

const form = reactive({
  title: '', categoryId: null,
  price: 0, description: '', content: '', tags: '',
  fileUrl: '', fileName: '', fileType: '', fileSize: 0, coverImage: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题' }],
  categoryId: [{ required: true, message: '请选择分类' }],
  description: [{ required: true, message: '请输入描述' }],
  fileUrl: [{ required: true, message: '请填写下载链接或说明', trigger: 'blur' }]
}

async function loadCategories() {
  const res = await getCategoryList()
  if (res.code === 200) categories.value = res.data || []
}

function fillFormFromMaterial(data) {
  form.title = data.title || ''
  form.categoryId = data.categoryId ?? null
  form.price = data.price ?? 0
  form.description = data.description || ''
  form.content = data.content || ''
  form.tags = data.tags || ''
  form.fileUrl = data.fileUrl || ''
  form.fileName = data.fileName || ''
  form.fileType = data.fileType || 'link'
  form.fileSize = data.fileSize ?? 0
  form.coverImage = data.coverImage || ''
}

async function loadMaterialForEdit() {
  if (!editId.value) return
  pageLoading.value = true
  try {
    const res = await getMaterialDetail(editId.value)
    if (res.code !== 200 || !res.data) {
      ElMessage.error(res.message || '资料不存在')
      router.replace('/my-uploads')
      return
    }
    if (res.data.userId !== userStore.user?.id) {
      ElMessage.error('只能修改自己上传的资料')
      router.replace('/my-uploads')
      return
    }
    fillFormFromMaterial(res.data)
  } finally {
    pageLoading.value = false
  }
}

async function handleSubmit() {
  try { await formRef.value.validate() } catch { return }
  loading.value = true
  try {
    const payload = { ...form }
    const res = isEdit.value
      ? await updateMaterial(editId.value, payload)
      : await addMaterial(payload)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功，请等待重新审核' : '上传成功，等待审核')
      router.push('/my-uploads')
    } else {
      ElMessage.error(res.message || (isEdit.value ? '修改失败' : '上传失败'))
    }
  } catch {
    ElMessage.error(isEdit.value ? '修改失败' : '上传失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  if (!userStore.isLoggedIn) return
  await loadCategories()
  if (isEdit.value) await loadMaterialForEdit()
})
</script>
