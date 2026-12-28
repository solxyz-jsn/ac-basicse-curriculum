<script setup lang="ts">
// perf-test/02 全体像:samples/perf-test/02/Main.java の closed() と open()、expected.txt
import { computed, ref } from 'vue'

const open = ref(false)
const respond = (at: number) => (at >= 20000 && at < 30000 ? 30000 : at) + 200 - at
const points = computed(() => {
  const list: { at: number; t: number }[] = []
  for (let at = 0; at < 60000; ) {
    const t = respond(at)
    list.push({ at, t })
    at += open.value ? 1000 : t + 800
  }
  return list
})
const x = (at: number) => 60 + at * 0.01
const y = (t: number) => 150 - t * 0.0115
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>負荷のかけ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="負荷のかけ方">
        <button role="radio" :aria-checked="!open" @click="open = false">返事を待って、次を送る</button>
        <button role="radio" :aria-checked="open" @click="open = true">1 秒に 1 回、必ず送る</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 204" role="img" aria-label="60 秒間の、送った時刻ごとの応答時間">
      <rect class="box bad" :x="x(20000)" y="20" width="100" height="130" style="stroke: none" />
      <text class="t-sub t-mid" :x="x(25000)" y="12">サーバーが停止</text>
      <line class="line" x1="56" x2="664" y1="150" y2="150" />
      <text class="t-sub t-end" x="52" :y="y(10000)">10 秒</text>
      <text class="t-sub t-end" x="52" y="148">0 秒</text>
      <circle v-for="p in points" :key="p.at" class="box" :class="p.t > 1000 ? 'bad' : 'accent'" :cx="x(p.at)" :cy="y(p.t)" r="4" />
      <text v-for="s in [0, 20, 40, 60]" :key="s" class="t-sub t-mid" :x="x(s * 1000)" y="166">{{ s }} 秒</text>
      <text class="t-strong" :class="open ? 't-bad' : 't-good'" x="60" y="192">{{ points.length }} 回送って、遅かったのは {{ points.filter((p) => p.t > 1000).length }} 回。95% は {{ open ? '7.2' : '0.2' }} 秒以内</text>
    </svg>
    <p class="fx-note">{{ open ? '利用者は、サーバーの都合を知らずに来る。止まっていた間に来た 10 人が、みんな待たされた。95% の値にも、はっきり出る。' : '止まっている間、送るほうも待っていた。だから記録に残った遅い要求は 1 回だけ。10 秒の停止があったのに、95% は 0.2 秒で「合格」になる。' }}</p>
  </div>
</template>
