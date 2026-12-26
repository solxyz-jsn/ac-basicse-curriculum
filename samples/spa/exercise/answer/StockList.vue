<script setup lang="ts">
import { computed, ref, shallowRef, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { search, type Stock } from './api.ts'

type State = { kind: 'loading' } | { kind: 'ok'; stocks: Stock[] } | { kind: 'error'; message: string }
const route = useRoute()
const router = useRouter()
const name = computed(() => String(route.query.name ?? ''))
const text = ref('')
const state = shallowRef<State>({ kind: 'loading' })

watch(name, async (v, _old, onCleanup) => {
  const abort = new AbortController()
  onCleanup(() => abort.abort())
  text.value = v
  state.value = { kind: 'loading' }
  try {
    state.value = { kind: 'ok', stocks: await search(v, abort.signal) }
  } catch (e) {
    if (!abort.signal.aborted) state.value = { kind: 'error', message: (e as Error).message }
  }
}, { immediate: true })
</script>

<template>
  <h2>在庫の一覧</h2>
  <form @submit.prevent="router.push({ query: text ? { name: text } : {} })">
    <label>名前 <input id="name" v-model="text"></label> <button>検索</button>
  </form>
  <p v-if="state.kind === 'loading'">読み込み中…</p>
  <p v-else-if="state.kind === 'error'" role="alert">{{ state.message }}</p>
  <p v-else-if="!state.stocks.length">該当する商品はありません</p>
  <table v-else>
    <tr v-for="s in state.stocks" :key="s.code"><td>{{ s.code }}</td><td>{{ s.name }}</td><td>{{ s.quantity }}</td></tr>
  </table>
</template>
