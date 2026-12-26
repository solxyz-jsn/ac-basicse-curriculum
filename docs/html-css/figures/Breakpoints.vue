<script setup lang="ts">
// html-css/03 全体像:同じ HTML が、画面の幅で配置を変える
// 配置は samples/html-css/03/check.out(幅 1280 / 768 / 375 で動かした結果)
import { computed, ref } from 'vue'

const w = ref(1280)
const d = computed(() => ({
  1280: { W: 420, label: 'パソコン', note: 'メニューを左に置く余裕がある。一覧は表のまま。' },
  768: { W: 280, label: 'タブレット', note: 'メニューが上に移る。本文に使える幅を減らさないため。一覧はまだ表で読める。' },
  375: { W: 150, label: 'スマートフォン', note: '検索条件は 1 列。一覧は、1 件を 1 枚のカードにして縦に並べる。横に動かさずに読める。' }
}[w.value]!))
const left = computed(() => w.value === 1280)
const x0 = 20
const mx = computed(() => x0 + (left.value ? 72 : 0) + 10)
const mw = computed(() => d.value.W - (left.value ? 72 : 0) - 20)
const top = computed(() => left.value ? 34 : 60)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>画面の幅</span>
      <div class="fx-seg" role="radiogroup" aria-label="画面の幅">
        <button v-for="n in [1280, 768, 375]" :key="n" role="radio" :aria-checked="w === n" @click="w = n">{{ n }}px</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="選んだ画面の幅での、メニュー、検索条件、一覧の配置">
      <rect class="box" :x="x0" y="24" :width="d.W" height="204" rx="6" style="fill: var(--vp-c-bg)" />
      <text class="t-sub" :x="x0" y="12">{{ d.label }}</text>
      <rect class="box accent" :x="x0" y="24" :width="left ? 72 : d.W" :height="left ? 204 : 28" rx="6" />
      <text class="t-sub t-mid" :x="x0 + (left ? 36 : d.W / 2)" y="39">メニュー</text>
      <template v-if="w !== 375">
        <rect v-for="i in 3" :key="i" class="box" :x="mx + (i - 1) * ((mw + 8) / 3)" :y="top" :width="(mw - 16) / 3" height="24" rx="3" />
        <text class="t-sub t-mid" :x="mx + mw / 2" :y="top + 36">検索条件 3 列</text>
        <g v-for="r in 4" :key="r">
          <rect class="box" :class="r === 1 ? '' : 'good'" :x="mx" :y="top + 50 + (r - 1) * 24" :width="mw" height="24" />
          <line v-for="c in 3" :key="c" class="line" style="stroke-width: 0.5" :x1="mx + c * mw / 4" :x2="mx + c * mw / 4" :y1="top + 50 + (r - 1) * 24" :y2="top + 74 + (r - 1) * 24" />
        </g>
      </template>
      <template v-else>
        <rect v-for="i in 3" :key="i" class="box" :x="mx" :y="60 + (i - 1) * 20" :width="mw" height="16" rx="3" />
        <g v-for="r in 2" :key="r">
          <rect class="box good" :x="mx" :y="126 + (r - 1) * 50" :width="mw" height="44" rx="4" />
          <text class="t-sub" :x="mx + 8" :y="138 + (r - 1) * 50">受注番号</text>
          <text class="t-sub t-end" :x="mx + mw - 8" :y="138 + (r - 1) * 50">A00{{ r }}</text>
          <text class="t-sub" :x="mx + 8" :y="156 + (r - 1) * 50">得意先</text>
          <text class="t-sub t-end" :x="mx + mw - 8" :y="156 + (r - 1) * 50">{{ r === 1 ? '青葉商事' : '若松工業' }}</text>
        </g>
      </template>
      <g v-for="(m, i) in [
        { c: '基本の指定', on: true, t: 'メニューは上、一覧は表' },
        { c: 'max-width: 767px', on: w <= 767, t: '一覧をカードにする' },
        { c: 'min-width: 1024px', on: w >= 1024, t: 'メニューを左に置く' }]" :key="m.c">
        <rect class="box" :class="m.on ? 'accent' : ''" :opacity="m.on ? 1 : 0.5" x="460" :y="24 + i * 66" width="200" height="54" rx="6" />
        <text class="t-mono" x="472" :y="41 + i * 66">{{ m.c }}</text>
        <text class="t-sub" x="472" :y="61 + i * 66">{{ m.on ? m.t : '(働かない)' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
