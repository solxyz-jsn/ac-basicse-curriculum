<script setup lang="ts">
// java-basic/06 全体像:円未満の単価 × 数量を円未満切り捨てすると、double では 1 円ずつ少なくなる
import { computed, ref } from 'vue'

type T = 'double' | 'BigDecimal'
const t = ref<T>('double')
// 値は Java 21 で計算した結果
const rows = [
  { label: '19.99 × 100', d: '1998.9999999999998', df: 1998, b: '1999.00', bf: 1999 },
  { label: '4.35 × 100', d: '434.99999999999994', df: 434, b: '435.00', bf: 435 },
  { label: '8.20 × 15', d: '122.99999999999999', df: 122, b: '123.00', bf: 123 }
]
const view = computed(() => rows.map(r => t.value === 'double'
  ? { label: r.label, raw: r.d, yen: r.df, ok: r.df === r.bf }
  : { label: r.label, raw: r.b, yen: r.bf, ok: true }))
const total = computed(() => view.value.reduce((a, r) => a + r.yen, 0))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>計算に使う型</span>
      <div class="fx-seg" role="radiogroup" aria-label="計算に使う型">
        <button role="radio" :aria-checked="t === 'double'" @click="t = 'double'">double</button>
        <button role="radio" :aria-checked="t === 'BigDecimal'" @click="t = 'BigDecimal'">BigDecimal</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 240" role="img" aria-label="3 つの明細の単価 × 数量と、円未満を切り捨てた金額、その合計">
      <text class="t-sub" x="20" y="16">単価 × 数量</text>
      <text class="t-sub" x="200" y="16">掛け算の結果</text>
      <text class="t-sub t-end" x="660" y="16">円未満切り捨て</text>
      <g v-for="(r, i) in view" :key="i">
        <rect class="box" :class="r.ok ? 'good' : 'bad'" x="20" :y="28 + i * 48" width="640" height="36" rx="6" />
        <text class="t-mono" x="32" :y="46 + i * 48">{{ r.label }}</text>
        <text class="t-mono" :class="r.ok ? '' : 't-bad'" x="200" :y="46 + i * 48">{{ r.raw }}</text>
        <text class="t-strong t-end" :class="r.ok ? '' : 't-bad'" x="648" :y="46 + i * 48">{{ r.yen.toLocaleString() }} 円</text>
      </g>
      <line class="line" x1="420" y1="180" x2="660" y2="180" />
      <text class="t-sub" x="420" y="200">合計</text>
      <text class="t-strong t-end" :class="t === 'double' ? 't-bad' : 't-good'" x="648" y="200">{{ total.toLocaleString() }} 円</text>
      <text class="t-sub" x="20" y="200">{{ t === 'double' ? '正しい合計は 2,557 円。3 円足りない' : '10 進数のまま計算するので、誤差が入らない' }}</text>
    </svg>
    <p class="fx-note">
      double は 4.35 を 2 進数で正確に表せず、わずかに小さい値で持つ。掛け算の結果が 435 に届かないので、切り捨てると 434 円になる。
    </p>
  </div>
</template>
