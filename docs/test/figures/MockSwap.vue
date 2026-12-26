<script setup lang="ts">
// test/02 全体像:DunningService は同じまま、渡す相手だけを本番とテストで入れ替える
import { computed, ref } from 'vue'

type Mode = 'prod' | 'test'
const mode = ref<Mode>('test')
const deps = {
  prod: [
    { title: 'JdbcInvoiceRepository', sub: 'PostgreSQL に SQL を発行する' },
    { title: 'MailNotifier', sub: '本当にメールが届く' },
    { title: 'Clock.system(東京)', sub: '実行した日で結果が変わる' }
  ],
  test: [
    { title: '@Mock InvoiceRepository', sub: 'when(...) で戻り値を決める' },
    { title: '@Mock Notifier', sub: 'verify(...) で呼ばれたか確かめる' },
    { title: 'Clock.fixed(...)', sub: '2025-04-01 01:00 に固定' }
  ]
}
const note = {
  prod: '本物につなぐと、遅い・メールが送られる・日によって結果が変わる。単体テストには使えない。',
  test: 'コンストラクタで渡す相手を替えるだけ。DunningService のコードは 1 行も変えない。'
}
const rows = computed(() => deps[mode.value])
const ys = [20, 90, 160]
</script>

<template>
  <div>
    <div class="fx-controls">
      <div class="fx-seg" role="radiogroup" aria-label="表示する構成">
        <button role="radio" :aria-checked="mode === 'prod'" @click="mode = 'prod'">本番</button>
        <button role="radio" :aria-checked="mode === 'test'" @click="mode = 'test'">テスト</button>
      </div>
      <span>ボタンで、DunningService に渡す相手を切り替える</span>
    </div>
    <svg class="fx" viewBox="0 0 680 230" role="img" aria-label="DunningService と、本番またはテストで渡される 3 つの依存先">
      <defs>
        <marker id="ms-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <rect class="box" x="20" y="85" width="190" height="60" rx="8" />
      <text class="t-strong t-mid" x="115" y="106">DunningService</text>
      <text class="t-sub t-mid" x="115" y="126">督促処理(変えない)</text>
      <g v-for="(d, i) in rows" :key="mode + i" class="swap">
        <path class="line" :d="`M210 115 C 250 115, 250 ${ys[i] + 25}, 294 ${ys[i] + 25}`" marker-end="url(#ms-a)" />
        <rect class="box" :class="mode === 'prod' ? 'bad' : 'good'" x="300" :y="ys[i]" width="360" height="50" rx="8" />
        <text class="t-strong t-mid" x="480" :y="ys[i] + 18">{{ d.title }}</text>
        <text class="t-sub t-mid" x="480" :y="ys[i] + 36">{{ d.sub }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ note[mode] }}</p>
  </div>
</template>

<style scoped>
.swap { animation: fade .3s ease }
@keyframes fade { from { opacity: 0 } to { opacity: 1 } }
@media (prefers-reduced-motion: reduce) { .swap { animation: none } }
</style>
