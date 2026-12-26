import { readonly, ref } from 'vue'
import * as api from './api.ts'

// #region store
// ファイルの一番外に置くので、どの画面から呼んでも同じもの
const total = ref<number | null>(null)

export function useOrders() {
  async function refresh() {
    total.value = (await api.searchOrders('')).length
  }
  async function create(order: api.NewOrder) {
    const made = await api.createOrder(order)
    await refresh()                       // 変えた所が、数え直しまで責任を持つ
    return made
  }
  if (total.value === null) refresh().catch(() => {})
  return { total: readonly(total), create }   // 外からは読むだけ。変えるのは create を通す
}
// #endregion store
