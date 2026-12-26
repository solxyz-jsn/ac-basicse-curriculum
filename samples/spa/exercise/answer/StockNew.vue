<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ApiError, create } from './api.ts'

const router = useRouter()
const form = reactive({ code: '', name: '', quantity: '' })
const errors = ref<Record<string, string>>({})
const message = ref('')
const sending = ref(false)

async function submit() {
  if (sending.value) return
  sending.value = true
  errors.value = {}
  message.value = ''
  try {
    await create({ ...form, quantity: form.quantity === '' ? NaN : Number(form.quantity) })
    await router.push('/stocks')
  } catch (e) {
    if (e instanceof ApiError && e.status === 400) errors.value = Object.fromEntries(e.errors.map((x) => [x.field, x.message]))
    else message.value = (e as Error).message
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <h2>在庫の登録</h2>
  <p v-if="message" role="alert">{{ message }}</p>
  <form @submit.prevent="submit">
    <p><label>商品コード <input id="code" v-model="form.code"></label> {{ errors.code }}</p>
    <p><label>名前 <input id="name" v-model="form.name"></label> {{ errors.name }}</p>
    <p><label>数 <input id="quantity" v-model="form.quantity" inputmode="numeric"></label> {{ errors.quantity }}</p>
    <button id="save" :disabled="sending">登録</button>
  </form>
</template>
