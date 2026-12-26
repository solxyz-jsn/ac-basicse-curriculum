<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{ order: { orderNo: string; amount: number } }>()
const emit = defineEmits<{ save: [amount: number] }>()
const amount = ref(props.order.amount)      // 入力中の値は、自分で持つ
</script>

<template>
  <input v-model.number="amount"> <button @click="emit('save', amount)">保存</button>
</template>
