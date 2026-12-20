<script setup>
import { ref, watch, computed } from 'vue'
import { resolveMaterialCoverUrl } from '../utils/media'

const props = defineProps({
  coverImage: { type: String, default: '' },
  imgClass: { type: String, default: 'material-cover' },
  alt: { type: String, default: '' }
})

const useDefault = ref(false)
const unavailable = ref(false)
const defaultSrc = computed(() => resolveMaterialCoverUrl(''))

watch(
  () => [props.coverImage, defaultSrc.value],
  () => {
    useDefault.value = false
    unavailable.value = false
  }
)

const src = computed(() => {
  if (unavailable.value) return ''
  return useDefault.value ? defaultSrc.value : resolveMaterialCoverUrl(props.coverImage)
})

function onError() {
  if (!defaultSrc.value || src.value === defaultSrc.value) {
    unavailable.value = true
    return
  }
  useDefault.value = true
}
</script>

<template>
  <img v-if="src" :src="src" :class="imgClass" :alt="alt" loading="lazy" @error="onError" />
  <div v-else :class="[imgClass, 'media-placeholder']" role="img" :aria-label="alt || '封面暂不可用'">
    封面暂不可用
  </div>
</template>
