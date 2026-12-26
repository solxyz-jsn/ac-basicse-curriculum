<script setup lang="ts">
import { computed, shallowRef, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { searchOrders, type Order } from '../api.ts'
import OrderTable from '../components/OrderTable.vue'
import SearchForm from '../components/SearchForm.vue'

type State = { kind: 'loading' } | { kind: 'ok'; orders: Order[] } | { kind: 'error'; message: string }

const route = useRoute()
const router = useRouter()
// #region list
// 検索の条件は、アドレスに置く。再読み込みしても、人に送っても、同じ結果になる
const customer = computed(() => String(route.query.customer ?? ''))
const state = shallowRef<State>({ kind: 'loading' })

watch(customer, async (name, _old, onCleanup) => {
  const abort = new AbortController()
  onCleanup(() => abort.abort())          // 次の検索が始まったら、前の通信を取りやめる
  state.value = { kind: 'loading' }
  try {
    state.value = { kind: 'ok', orders: await searchOrders(name, abort.signal) }
  } catch (e) {
    if (!abort.signal.aborted) state.value = { kind: 'error', message: (e as Error).message }
  }
}, { immediate: true })
// #endregion list
</script>

<template>
  <h2>受注の一覧</h2>
  <SearchForm :customer="customer" @search="(name) => router.push({ query: name ? { customer: name } : {} })" />
  <p v-if="state.kind === 'loading'">読み込み中…</p>
  <p v-else-if="state.kind === 'error'" class="error" role="alert">{{ state.message }}</p>
  <p v-else-if="state.orders.length === 0">該当する受注はありません</p>
  <OrderTable v-else :orders="state.orders" />
</template>
