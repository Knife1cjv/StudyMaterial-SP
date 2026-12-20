<script setup>
import { ref, computed, watch } from 'vue'
import { resolveDefaultAvatarUrl, resolveUserAvatarUrl } from '../utils/media'

const props = defineProps({
  avatar: { type: String, default: '' },
  imgClass: { type: String, default: 'user-avatar' },
  imgStyle: { type: [String, Object], default: '' }
})

const useDefault = ref(false)
const unavailable = ref(false)
const defaultSrc = computed(() => resolveDefaultAvatarUrl())

watch(
  () => [props.avatar, defaultSrc.value],
  () => {
    useDefault.value = false
    unavailable.value = false
  }
)

const src = computed(() => {
  if (unavailable.value) return ''
  return useDefault.value ? defaultSrc.value : resolveUserAvatarUrl(props.avatar)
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
  <img v-if="src" :src="src" :class="imgClass" :style="imgStyle" alt="" @error="onError" />
  <span v-else :class="[imgClass, 'avatar-placeholder']" :style="imgStyle" role="img"
    aria-label="头像暂不可用"></span>
</template>
