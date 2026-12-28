<script setup lang="ts">
// monitor/03 全体像:samples/monitor/03/trace.out。時間は Trace.java の待ち時間(40 / 300 / 20 ミリ秒)
import { ref } from 'vue'

const on = ref(true)
const x = (ms: number) => 230 + ms * 1.12
const spans = [
  { t: 'POST /orders', d: 0, a: 0, w: 370, c: '' },
  { t: '与信の確認', d: 1, a: 0, w: 40, c: '' },
  { t: 'GET /stock', d: 1, a: 45, w: 302, c: 'accent' },
  { t: '行のロックを待つ', d: 2, a: 46, w: 300, c: 'bad' },
  { t: '受注の登録', d: 1, a: 350, w: 20, c: '' }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>在庫サービスを呼ぶとき、traceparent を</span>
      <div class="fx-seg" role="radiogroup" aria-label="traceparent の有無">
        <button role="radio" :aria-checked="!on" @click="on = false">付けない</button>
        <button role="radio" :aria-checked="on" @click="on = true">付ける</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="受注の要求が、どの処理に何ミリ秒使ったかの帯">
      <g v-for="(s, i) in spans" :key="s.t">
        <template v-if="on || (i !== 2 && i !== 3)">
          <text :x="16 + s.d * 20" :y="20 + i * 34">{{ s.t }}</text>
          <rect class="box" :class="s.c" :x="x(s.a)" :y="8 + i * 34" :width="s.w * 1.12" height="24" rx="4" />
          <text v-if="s.w >= 300" class="t-sub t-mid" :x="x(s.a + s.w / 2)" :y="20 + i * 34">約 {{ s.w }} ミリ秒</text>
        </template>
        <template v-else-if="i === 2">
          <rect class="box" :x="x(45)" y="76" :width="302 * 1.12" height="58" rx="4" style="stroke-dasharray: 4 4" />
          <text class="t-sub t-mid" :x="x(196)" y="105">何をしていたか分からない 300 ミリ秒</text>
        </template>
      </g>
      <text class="t-strong" :class="on ? 't-good' : 't-bad'" x="16" y="192">{{ on ? '1 つのトレースに、2 つのサービスの記録がつながった' : 'トレースが 2 つに分かれた。在庫の側の記録は、どの受注のものか分からない' }}</text>
    </svg>
    <p class="fx-note">{{ on ? '呼び出すときに番号を渡したので、在庫サービスの中の処理まで、同じ帯の図に並ぶ。遅い原因は、在庫の行のロックだと一目で分かる。' : '在庫サービスも記録はしている。番号を受け取っていないので、別の要求として記録されただけ。' }}</p>
  </div>
</template>
