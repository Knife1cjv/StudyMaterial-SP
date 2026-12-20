<script setup>
import { computed } from 'vue'

const props = defineProps({
  page: { type: Number, default: 1 },
  size: { type: Number, default: 10 },
  total: { type: Number, default: 0 },
  pageSizes: { type: Array, default: () => [10, 20, 50] },
  layout: { type: String, default: 'total, sizes, prev, pager, next' }
})

const emit = defineEmits(['update:page', 'update:size', 'change'])

const currentPage = computed({
  get: () => props.page,
  set: (v) => emit('update:page', v)
})

const currentSize = computed({
  get: () => props.size,
  set: (v) => emit('update:size', v)
})

function onChange() {
  emit('change')
}
</script>

<template>
  <div v-if="total > 0" class="app-pagination">
    <el-pagination v-model:current-page="currentPage" v-model:page-size="currentSize" :total="total"
      :page-sizes="pageSizes" :layout="layout" background @current-change="onChange" @size-change="onChange" />
  </div>
</template>
