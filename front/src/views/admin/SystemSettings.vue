<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getConfig, updateConfig } from '../../api/admin'
import { ElMessage } from 'element-plus'

/** 不在管理端展示的配置项（仍保留在库中，保存时不覆盖） */
const HIDDEN_CONFIG_KEYS = new Set([
  'audit_auto_pass',
  'site_logo',
  'contact_email',
  'icp_number',
  'default_avatar',
  'default_cover',
])

const loading = ref(false)
const configList = ref([])
const visibleConfigList = computed(() =>
  configList.value.filter((c) => !HIDDEN_CONFIG_KEYS.has(c.configKey))
)
const form = reactive({})

onMounted(async () => {
  const res = await getConfig()
  if (res.code === 200) {
    configList.value = res.data || []
    configList.value.forEach(c => {
      form[c.configKey] = c.configValue
    })
  }
})

async function saveConfig() {
  loading.value = true
  const data = {}
  configList.value.forEach(c => {
    data[c.configKey] = String(form[c.configKey] ?? '')
  })
  const res = await updateConfig(data)
  loading.value = false
  if (res.code === 200) {
    ElMessage.success('保存成功')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <div class="page-title">系统设置</div>
    </div>
    <div class="content-card" style="max-width: 700px">
      <el-form :model="form" label-width="140px" size="large">
        <el-form-item v-for="item in visibleConfigList" :key="item.configKey"
          :label="item.configName || item.configKey">
          <el-input v-model="form[item.configKey]" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveConfig" :loading="loading">保存设置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>
