<script setup lang="ts">
// servlet/03 全体像:フィルタは Servlet を包む。行きと帰りの 2 回通る
// 順番と番号は samples/servlet/03/chain.out、trouble.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'ログイン済み', log: ['記録 開始 /orders', '確認 ログイン済み=true', 'OrdersServlet', '記録 終了 /orders 200'], depth: 2, res: '200 受注一覧', ok: true, note: 'chain.doFilter を呼ぶと次へ進み、戻ってくると続きが動く。だから、1 つのフィルタで前後をはさめる。' },
  { b: '未ログイン', log: ['記録 開始 /orders', '確認 ログイン済み=false', '記録 終了 /orders 302'], depth: 1, res: '302 /login へ', ok: true, note: '確認のフィルタが chain.doFilter を呼ばずに返した。Servlet は動いていない。それでも、外側の記録は残る。' },
  { b: '呼び忘れ', log: ['記録 開始 /forgot', 'chain.doFilter を呼び忘れた', '記録 終了 /forgot 200'], depth: 1, res: '200 なのに、画面は真っ白', ok: false, note: '番号は 200 で、エラーも出ない。画面だけが白い。フィルタを足した直後にこうなったら、まずここを見る。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場合</span>
      <div class="fx-seg" role="radiogroup" aria-label="フィルタを通る場合">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 222" role="img" aria-label="リクエストがフィルタをどこまで進み、どこで返るか。あわせて出力される記録">
      <rect class="box" x="60" y="10" width="300" height="160" rx="10" style="fill: none" />
      <text class="t-strong" x="74" y="28">記録のフィルタ</text>
      <rect class="box" :class="c.depth === 1 ? (c.ok ? 'accent' : 'bad') : ''" x="130" y="42" width="220" height="118" rx="8" style="fill: none" />
      <text class="t-strong" x="144" y="60">{{ n === 2 ? '忘れたフィルタ' : '確認のフィルタ' }}</text>
      <rect class="box" :class="c.depth === 2 ? 'good' : ''" :opacity="c.depth === 2 ? 1 : 0.4" x="240" y="76" width="100" height="74" rx="6" />
      <text class="t-strong t-mid" x="290" y="113" :opacity="c.depth === 2 ? 1 : 0.4">Servlet</text>
      <path class="line accent" :d="`M20 96 H ${c.depth === 2 ? 234 : 190} m -7 -5 l 7 5 l -7 5`" />
      <path class="line" :class="c.ok ? 'good' : 'bad'" :d="`M${c.depth === 2 ? 236 : 190} 130 H 20 m 7 -5 l -7 5 l 7 5`" />
      <path v-if="c.depth === 1" class="line" d="M190 96 V 130" />
      <text class="t-sub" x="380" y="20">出力された記録</text>
      <g v-for="(l, i) in c.log" :key="l">
        <rect class="box" x="380" :y="32 + i * 34" width="280" height="28" rx="4" />
        <text class="t-mono" x="392" :y="46 + i * 34">{{ l }}</text>
      </g>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="20" y="180" width="640" height="34" rx="6" />
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="36" y="197">返事: {{ c.res }}</text>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
