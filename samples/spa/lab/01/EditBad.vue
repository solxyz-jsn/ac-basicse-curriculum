<script setup lang="ts">
const props = defineProps<{ order: { orderNo: string; amount: number } }>()
</script>

<template>
  <input v-model.number="props.order.amount"> <button>保存</button>
</template>
