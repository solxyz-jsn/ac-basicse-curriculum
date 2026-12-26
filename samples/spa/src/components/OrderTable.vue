<script setup lang="ts">
import type { Order } from '../api.ts'

defineProps<{ orders: Order[] }>()   // 渡されたものを見せるだけ。通信も、画面の移動も知らない
</script>

<template>
  <table>
    <thead><tr><th>番号</th><th>顧客</th><th>受注日</th><th>金額</th></tr></thead>
    <tbody>
      <tr v-for="o in orders" :key="o.orderNo">
        <td><router-link :to="`/orders/${o.orderNo}`">{{ o.orderNo }}</router-link></td>
        <td>{{ o.customer }}</td><td>{{ o.orderedOn }}</td><td>{{ o.amount.toLocaleString('ja-JP') }}</td>
      </tr>
    </tbody>
  </table>
</template>
