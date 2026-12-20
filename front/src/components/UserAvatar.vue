<script setup>
import { ref, computed, watch } from 'vue'
import { resolveUserAvatarUrl } from '../utils/media'

const props = defineProps({
  avatar: { type: String, default: '' },
  userId: { type: [Number, String], default: null },
  imgClass: { type: String, default: 'user-avatar' },
  imgStyle: { type: [String, Object], default: '' }
})

const forceDefault = ref(false)

watch(
  () => [props.avatar, props.userId],
  () => {
    forceDefault.value = false
  }
)

const src = computed(() => {
  if (forceDefault.value) {
    return resolveUserAvatarUrl('', null)
  }
  return resolveUserAvatarUrl(props.avatar, props.userId)
})

function onError() {
  forceDefault.value = true
}
</script>

<template>
  <img :src="src" :class="imgClass" :style="imgStyle" alt="" @error="onError" />
</template>
