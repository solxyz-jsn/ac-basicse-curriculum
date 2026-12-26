<script setup lang="ts">
import { ref, watch } from 'vue'
import { searchOrders } from '../../src/api.ts'

const word = ref('')
const bad = ref('')
const good = ref('')
const names = (o: { orderNo: string }[]) => o.map((x) => x.orderNo).join(' ') || '0 件'

// 届いた順に表示する。前の条件の結果が、後から来て上書きする
watch(word, async (w) => { bad.value = names(await searchOrders(w)) })
// 次の検索が始まったら、前のものは取りやめる
watch(word, async (w, _old, onCleanup) => {
  const abort = new AbortController()
  onCleanup(() => abort.abort())
  try { good.value = names(await searchOrders(w, abort.signal)) } catch { /* 取りやめた */ }
})
</script>

<template>
  <label>顧客名 <input id="word" v-model="word"></label>
  <p id="bad">届いた順に表示: {{ bad }}</p>
  <p id="good">前を取りやめる: {{ good }}</p>
</template>
