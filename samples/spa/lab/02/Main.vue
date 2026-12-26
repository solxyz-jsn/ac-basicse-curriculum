<script setup lang="ts">
import { ref } from 'vue'
import { useOrders } from '../../src/useOrders.ts'
import { createOrder, searchOrders } from '../../src/api.ts'

const sample = { customer: '港運輸', orderedOn: '2026-12-26', amount: 1000 }
// 見出しと一覧が、別々に持つ
const headCount = ref(0)
const listCount = ref(0)
searchOrders('').then((o) => { headCount.value = o.length; listCount.value = o.length })
async function addCopy() {
  await createOrder(sample)
  listCount.value = (await searchOrders('')).length      // 一覧だけ、取り直した
}
// 1 つを、両方が見る
const { total, create } = useOrders()
</script>

<template>
  <section id="copy"><h2>別々に持つ</h2>
    <p>見出し {{ headCount }} 件 / 一覧 {{ listCount }} 件</p><button @click="addCopy">登録</button></section>
  <section id="one"><h2>1 つを見る</h2>
    <p>見出し {{ total }} 件 / 一覧 {{ total }} 件</p><button @click="create(sample)">登録</button></section>
</template>
