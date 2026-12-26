<script setup lang="ts">
import { ref, watch } from 'vue'

// 親から受け取るのは、はじめの値。親へ伝えるのは「検索してほしい」
const props = defineProps<{ customer: string }>()
const emit = defineEmits<{ search: [customer: string] }>()

const text = ref(props.customer)
watch(() => props.customer, (v) => (text.value = v))   // 戻るボタンで条件が変わったとき
</script>

<template>
  <form @submit.prevent="emit('search', text)">
    <label>顧客名 <input id="customer" v-model="text"></label>
    <button>検索</button>
  </form>
</template>
