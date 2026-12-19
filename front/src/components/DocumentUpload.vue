<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadDocument } from '../api/file'

const props = defineProps({
  modelValue: { type: String, default: '' },
  fileName: { type: String, default: '' },
  buttonText: { type: String, default: '上传资料文件' }
})
const emit = defineEmits(['update:modelValue', 'update:fileName', 'update:fileSize', 'update:fileType'])

const loading = ref(false)
const fileName = ref(props.fileName)

watch(() => props.fileName, v => { fileName.value = v })

async function handleUpload({ file }) {
  loading.value = true
  try {
    const res = await uploadDocument(file)
    if (res.code === 200) {
      emit('update:modelValue', res.data.path)
      emit('update:fileName', res.data.fileName)
      emit('update:fileSize', res.data.fileSize)
      emit('update:fileType', res.data.fileType)
      fileName.value = res.data.fileName
      ElMessage.success('文件上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch {
    ElMessage.error('上传失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <el-upload :show-file-list="false" :http-request="handleUpload" :disabled="loading">
      <el-button type="primary" plain :loading="loading">{{ modelValue ? '重新上传文件' : buttonText }}</el-button>
    </el-upload>
    <div v-if="fileName" style="margin-top: 8px; font-size: 13px; color: var(--color-text-secondary)">
      已选：{{ fileName }}
    </div>
  </div>
</template>
