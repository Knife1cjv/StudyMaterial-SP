<script setup>
import { ref, watch, computed } from 'vue'
import { resolveMaterialCoverUrl, resolveLocalCoverUrl } from '../utils/media'

const props = defineProps({
  coverImage: { type: String, default: '' },
  materialId: { type: [Number, String], default: null },
  imgClass: { type: String, default: 'material-cover' },
  alt: { type: String, default: '' }
})

const useBundled = ref(false)

watch(
  () => [props.coverImage, props.materialId],
  () => {
    useBundled.value = false
  }
)

const src = computed(() => {
  if (useBundled.value) {
    return resolveLocalCoverUrl(props.coverImage, props.materialId)
  }
  return resolveMaterialCoverUrl(props.coverImage, props.materialId)
})

function onError() {
  if (!useBundled.value) {
    useBundled.value = true
  }
}
</script>

<template>
  <img :src="src" :class="imgClass" :alt="alt" loading="lazy" @error="onError" />
</template>
