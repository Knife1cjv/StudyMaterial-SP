import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getPublicConfig } from '../api/config'

export const useConfigStore = defineStore('config', () => {
  const publicConfig = ref({})
  const loaded = ref(false)

  async function loadPublicConfig() {
    if (loaded.value && Object.keys(publicConfig.value).length > 0) {
      return publicConfig.value
    }
    try {
      const res = await getPublicConfig()
      if (res.code === 200 && res.data) {
        publicConfig.value = res.data
        loaded.value = true
      }
    } catch {
      // ignore
    }
    return publicConfig.value
  }

  return { publicConfig, loaded, loadPublicConfig }
})
