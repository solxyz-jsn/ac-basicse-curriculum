<script setup lang="ts">
// java-basic/05:1 月分の範囲を「23:59:59 まで」で切ると、端数の時刻がこぼれる
import { computed, ref } from 'vue'

// 1/31 23:59:58.000 からの経過ミリ秒(0〜3000)
const ms = ref(1500)
const label = computed(() => {
  const t = 58000 + ms.value
  if (t >= 60000) return `2025-02-01T00:00:${String(Math.floor((t - 60000) / 1000)).padStart(2, '0')}.${String(t % 1000).padStart(3, '0')}`
  return `2025-01-31T23:59:${Math.floor(t / 1000)}.${String(t % 1000).padStart(3, '0')}`
})
const inClosed = computed(() => 58000 + ms.value <= 59000)        // <= 23:59:59.000
const inHalfOpen = computed(() => 58000 + ms.value < 60000)       // < 2/1 00:00:00
const px = (m: number) => 60 + m / 3000 * 560
</script>

<template>
  <div>
    <div class="fx-controls">
      <label for="ho-ms">データの時刻</label>
      <input id="ho-ms" v-model.number="ms" type="range" min="0" max="3000" step="100" style="flex:1; min-width: 160px" />
      <code>{{ label }}</code>
    </div>
    <svg class="fx" viewBox="0 0 680 210" role="img" aria-label="月末付近の時間軸と、2 つの範囲の終わり方">
      <line class="line" x1="60" y1="40" x2="620" y2="40" />
      <g v-for="(t, i) in ['23:59:58', '23:59:59', '00:00:00(2/1)', '00:00:01']" :key="t">
        <line class="line" :x1="px(i * 1000)" y1="34" :x2="px(i * 1000)" y2="46" />
        <text class="t-sub t-mid" :x="px(i * 1000)" y="20">{{ t }}</text>
      </g>
      <line class="line accent" :x1="px(ms)" y1="30" :x2="px(ms)" y2="186" />
      <circle :cx="px(ms)" cy="40" r="5" class="box accent" />

      <text class="t-strong" x="20" y="88">&lt;= 23:59:59</text>
      <rect class="box" :class="inClosed ? 'good' : 'bad'" x="60" y="98" :width="px(1000) - 60" height="18" rx="3" />
      <text class="t-sub" :class="inClosed ? 't-good' : 't-bad'" :x="px(1000) + 10" y="107">{{ inClosed ? '範囲内' : '範囲外(取りこぼす)' }}</text>

      <text class="t-strong" x="20" y="146">&lt; 2/1 00:00</text>
      <rect class="box" :class="inHalfOpen ? 'good' : 'bad'" x="60" y="156" :width="px(2000) - 60" height="18" rx="3" />
      <text class="t-sub" :class="inHalfOpen ? 't-good' : 't-bad'" :x="px(2000) + 10" y="165">{{ inHalfOpen ? '範囲内' : '範囲外(2 月のデータ)' }}</text>
    </svg>
    <p class="fx-note">
      つまみを 23:59:59 と 2/1 00:00 の間に動かすと、上の条件だけが取りこぼす。
      下の「翌月初を含まない」条件は、時刻の精度に関係なく 1 月のデータをすべて含む。
    </p>
  </div>
</template>
