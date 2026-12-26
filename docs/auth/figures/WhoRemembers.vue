<script setup lang="ts">
// auth/01 全体像:2 つの方式を 3 つの場面で比べる。結果は samples/auth/01/expected.txt
import { computed, ref } from 'vue'

const scenes = [
  { b: 'ふだん', s: '台帳を見て、佐藤さんだと分かる', t: '署名と期限を見て、佐藤さんだと分かる', sc: 'good', tc: 'good', n: 'どちらも、毎回の通信に付けて送る。違うのは、確かめ方。' },
  { b: '2 台目のサーバーに届いた', s: '台帳を共有していないと、401', t: '同じ鍵があれば、そのまま通る', sc: 'bad', tc: 'good', n: 'セッション方式で台数を増やすときは、台帳を Redis や DB などの共通の場所に置く。' },
  { b: '利用を止めた', s: '台帳から消したので、すぐに 401', t: '期限まで、通り続ける', sc: 'good', tc: 'bad', n: 'サーバーは、渡したトークンを覚えていない。だから、取り消す相手がいない。期限を短くして、被害を小さくする。' }
]
const n = ref(0)
const s = computed(() => scenes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="場面">
        <button v-for="(x, i) in scenes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 246" role="img" aria-label="セッション方式とトークン方式で、利用者が持つものと、サーバーが持つもの">
      <text class="t-sub" x="20" y="12">利用者が持つもの</text>
      <text class="t-sub" x="290" y="12">サーバーが持つもの</text>
      <g v-for="(r, i) in [0, 1]" :key="r">
        <text class="t-strong" x="20" :y="38 + i * 112">{{ i ? 'トークン方式' : 'セッション方式' }}</text>
        <rect class="box" x="20" :y="52 + i * 112" width="200" height="70" rx="6" />
        <template v-if="!i">
          <text class="t-mono" x="36" y="78">7f3a-91c2…</text>
          <text class="t-sub" x="36" y="102">番号だけ</text>
        </template>
        <template v-else>
          <text class="t-mono" x="36" y="188">佐藤, 10:30 まで</text>
          <text class="t-sub" x="36" y="214">+ 署名</text>
        </template>
        <path class="line" :d="`M228 ${87 + i * 112} H 280 m -8 -6 l 8 6 l -8 6`" />
        <rect class="box" :class="i ? '' : n === 2 ? 'dash' : 'accent'" x="290" :y="52 + i * 112" width="130" height="70" rx="6" />
        <template v-if="!i">
          <text class="t-mid" :class="n === 2 ? 't-sub' : 't-accent'" x="355" y="78">台帳</text>
          <text class="t-mid t-sub" style="font-size: 12px" x="355" y="102">{{ n === 2 ? '(消した)' : '7f3a… = 佐藤' }}</text>
        </template>
        <template v-else>
          <text class="t-mid" x="355" y="190">鍵だけ</text>
          <text class="t-mid t-sub" style="font-size: 12px" x="355" y="212">何も覚えていない</text>
        </template>
        <rect class="box" :class="i ? s.tc : s.sc" x="432" :y="52 + i * 112" width="238" height="70" rx="6" />
        <text class="t-mid" style="font-size: 13px" :class="'t-' + (i ? s.tc : s.sc)" x="551" :y="87 + i * 112">{{ i ? s.t : s.s }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
