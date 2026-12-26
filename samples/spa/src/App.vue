<script setup lang="ts">
import { useOrders } from './useOrders.ts'

const { total } = useOrders()
</script>

<template>
  <header>
    <h1>受注管理</h1>
    <nav><router-link to="/orders">一覧</router-link> | <router-link to="/orders/new">登録</router-link>
      <span id="total">(全 {{ total ?? '-' }} 件)</span></nav>
  </header>
  <main><router-view /></main>
</template>
