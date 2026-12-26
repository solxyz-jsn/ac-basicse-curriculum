<script setup lang="ts">
import { shallowRef, watch } from 'vue'
import { ApiError, getOrder, type Order } from '../api.ts'

const props = defineProps<{ orderNo: string }>()   // アドレスの :orderNo
const order = shallowRef<Order>()
const message = shallowRef('読み込み中…')

watch(() => props.orderNo, async (no) => {
  order.value = undefined
  try {
    order.value = await getOrder(no)
  } catch (e) {
    message.value = e instanceof ApiError && e.status === 404 ? `受注 ${no} はありません` : (e as Error).message
  }
}, { immediate: true })
</script>

<template>
  <h2>受注の詳細</h2>
  <dl v-if="order"><dt>番号</dt><dd>{{ order.orderNo }}</dd><dt>顧客</dt><dd>{{ order.customer }}</dd></dl>
  <p v-else>{{ message }}</p>
</template>
