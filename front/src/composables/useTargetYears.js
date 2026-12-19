import { ref, onMounted } from 'vue'
import { getTargetYears } from '../api/platform'

export function useTargetYears() {
  const targetYears = ref([])

  async function loadTargetYears() {
    const res = await getTargetYears()
    if (res.code === 200) {
      targetYears.value = res.data || []
    }
  }

  onMounted(() => loadTargetYears())

  return { targetYears, loadTargetYears }
}
