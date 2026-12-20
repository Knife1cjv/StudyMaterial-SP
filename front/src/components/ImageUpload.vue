<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '../api/file'
import { resolveMediaUrl } from '../utils/media'

const props = defineProps({
  modelValue: { type: String, default: '' },
  category: { type: String, default: 'common' },
  buttonText: { type: String, default: '上传图片' },
  clearable: { type: Boolean, default: true },
  /** 个人中心等场景：圆形头像，仅展示一处预览 */
  avatar: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const loading = ref(false)
const previewFailed = ref(false)
const displayUrl = computed(() => resolveMediaUrl(props.modelValue, 'image'))

watch(
  () => props.modelValue,
  () => {
    previewFailed.value = false
  }
)

async function handleUpload({ file }) {
  loading.value = true
  try {
    const res = await uploadImage(file, props.category)
    if (res.code === 200) {
      emit('update:modelValue', res.data.path)
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch {
    ElMessage.error('上传失败')
  } finally {
    loading.value = false
  }
}

function clear() {
  emit('update:modelValue', '')
}

function onPreviewError() {
  previewFailed.value = true
}
</script>

<template>
  <div class="image-upload" :class="{ 'image-upload--avatar': avatar }">
    <el-upload :show-file-list="false" accept="image/*" :http-request="handleUpload" :disabled="loading">
      <div v-if="displayUrl && !previewFailed" class="preview-wrap" :class="{ 'preview-wrap--avatar': avatar }">
        <img :src="displayUrl" class="preview-img" alt="" @error="onPreviewError" />
        <div class="preview-mask">{{ avatar ? '更换头像' : '点击更换' }}</div>
      </div>
      <el-button v-else type="primary" plain :loading="loading">{{ buttonText }}</el-button>
    </el-upload>
    <el-button v-if="modelValue && clearable" link type="danger" @click="clear">移除</el-button>
  </div>
</template>

<style scoped>
.image-upload {
  display: flex;
  align-items: flex-end;
  gap: 8px;
}

.preview-wrap {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--color-border-light);
  cursor: pointer;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-mask {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.65);
  color: var(--color-text-secondary);
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.preview-wrap:hover .preview-mask {
  opacity: 1;
}

.image-upload--avatar {
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.preview-wrap--avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  margin-bottom: 0;
}
</style>
