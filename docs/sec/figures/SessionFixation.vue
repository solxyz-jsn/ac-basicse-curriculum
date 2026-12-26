<script setup lang="ts">
// sec/03 全体像:セッション固定。結果は samples/sec/03/fixation.out
import { computed, ref } from 'vue'

const modes = [
  { b: '番号を変えない', after: 'ID-1', rows: [['ID-1', '佐藤']], r: '200 佐藤さんの画面', ok: false, n: '攻撃者は、パスワードも、佐藤さんの番号も盗んでいない。はじめから知っていた番号が、合鍵に変わった。' },
  { b: 'ログインで番号を変える', after: 'ID-2', rows: [['ID-1', '無効'], ['ID-2', '佐藤']], r: 'ログインしていません', ok: true, n: '佐藤さんのブラウザーには、新しい番号が渡る。攻撃者の知っている番号は、もうどこにもつながらない。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ログインのとき</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインしたときの番号の扱い">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 238" role="img" aria-label="攻撃者、佐藤さん、サーバーの間の番号の動き">
      <text class="t-strong" x="20" y="14">攻撃者</text>
      <rect class="box bad" x="20" y="28" width="150" height="40" rx="6" />
      <text class="t-mid t-bad" x="95" y="48">持っている: ID-1</text>
      <path class="line bad" d="M95 74 V 112 m -6 -8 l 6 8 l 6 -8" />
      <text class="t-bad" x="108" y="94">使わせる</text>
      <rect class="box" x="20" y="118" width="150" height="40" rx="6" />
      <text class="t-mid" x="95" y="138">ID-1 → {{ m.after }}</text>
      <text class="t-strong" x="20" y="172">佐藤さんのブラウザー</text>
      <path class="line" d="M176 138 H 404 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" x="290" y="122">ログイン(ID-1 を付けて)</text>
      <text class="t-strong" x="412" y="64">サーバーのセッション</text>
      <rect class="box" x="412" y="78" width="248" height="80" rx="8" />
      <g v-for="(r, i) in m.rows" :key="r[0]">
        <rect class="box" :class="r[1] === '佐藤' ? 'accent' : 'dash'" x="424" :y="86 + i * 34" width="224" height="28" rx="4" :opacity="r[1] === '佐藤' ? 1 : 0.6" />
        <text class="t-mono" :class="r[1] === '佐藤' ? 't-accent' : 't-sub'" x="438" :y="100 + i * 34">{{ r[0] }}</text>
        <text :class="r[1] === '佐藤' ? 't-accent' : 't-sub'" x="520" :y="100 + i * 34">{{ r[1] }}</text>
      </g>
      <path class="line bad" d="M176 48 H 404 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid t-bad" x="290" y="32">その後、ID-1 で画面を開く</text>
      <rect class="box" :class="m.ok ? 'good' : 'bad'" x="20" y="192" width="640" height="38" rx="6" />
      <text class="t-strong" :class="m.ok ? 't-good' : 't-bad'" x="36" y="211">攻撃者に返る画面: {{ m.r }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
