<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ApiError } from '../api.ts'
import { useOrders } from '../useOrders.ts'

const router = useRouter()
const { create } = useOrders()
// #region submit
const form = reactive({ customer: '', orderedOn: '2026-12-26', amount: '' })   // 入力中は、文字のまま持つ
const errors = ref<Record<string, string>>({})
const message = ref('')
const sending = ref(false)

async function submit() {
  if (sending.value) return               // 二度押し
  sending.value = true
  errors.value = {}
  message.value = ''
  try {
    const made = await create({ ...form, amount: Number(form.amount) })
    await router.push('/orders/' + made.orderNo)
  } catch (e) {
    if (e instanceof ApiError && e.status === 400) errors.value = Object.fromEntries(e.errors.map((x) => [x.field, x.message]))
    else message.value = (e as Error).message   // 入力したものは消さない
  } finally {
    sending.value = false
  }
}
// #endregion submit
</script>

<template>
  <h2>受注の登録</h2>
  <p v-if="message" class="error" role="alert">{{ message }}</p>
  <form novalidate @submit.prevent="submit">
    <label>顧客名 <input id="customer" v-model="form.customer"> <span class="error">{{ errors.customer }}</span></label>
    <label>受注日 <input id="orderedOn" v-model="form.orderedOn" type="date"></label>
    <label>金額 <input id="amount" v-model="form.amount" inputmode="numeric"> <span class="error">{{ errors.amount }}</span></label>
    <button id="save" :disabled="sending">{{ sending ? '送信中…' : '登録' }}</button>
  </form>
</template>
