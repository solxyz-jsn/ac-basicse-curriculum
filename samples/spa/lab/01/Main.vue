<script setup lang="ts">
import { ref } from 'vue'
import EditBad from './EditBad.vue'
import EditGood from './EditGood.vue'

const a = ref({ orderNo: 'A001', amount: 12000 })
const b = ref({ orderNo: 'A001', amount: 12000 })
</script>

<template>
  <section id="bad"><h2>渡されたものを、子が書き換える</h2>
    <p>一覧の金額: <b>{{ a.amount }}</b></p><EditBad :order="a" /></section>
  <section id="good"><h2>子は、変えたいことを伝える</h2>
    <p>一覧の金額: <b>{{ b.amount }}</b></p><EditGood :order="b" @save="(amount) => (b = { ...b, amount })" /></section>
</template>
