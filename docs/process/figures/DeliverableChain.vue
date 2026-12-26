<script setup lang="ts">
// process/02 全体像:成果物ごとに、書く人、読む人、なければ困ること
import { computed, ref } from 'vue'

const items = [
  { t: '要件定義書', from: '要件定義', to: ['基本設計の担当', '受入テストをする顧客'], use: '「何のために」を確かめる', lack: '作った後で「頼んだものと違う」「言った、言わない」になる' },
  { t: '基本設計書', from: '基本設計', to: ['詳細設計の担当', '結合テストの担当', '承認する顧客'], use: '画面と決まりを知る', lack: '画面ごとに計算の決まりが違ってしまう' },
  { t: '詳細設計書', from: '詳細設計', to: ['製造の担当', '単体テストの担当', '保守の担当'], use: '作り方と、その理由を知る', lack: '直すときに、なぜこの形なのかが分からず、こわくて触れない' },
  { t: 'テスト仕様書', from: '各設計と同じ時期', to: ['テストをする人', '結果を確認する人'], use: '何を入れ、何が出れば正しいかを知る', lack: '人によって合否が変わり、どこまで確かめたかも分からない' },
  { t: '移行手順書', from: '移行の準備', to: ['当日に作業する人', '元に戻す判断をする人'], use: '順番と、やめる条件を知る', lack: '夜中の作業で手が止まり、元に戻す時間もなくなる' }
]
const n = ref(1)
const c = computed(() => items[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>成果物</span>
      <div class="fx-seg" role="radiogroup" aria-label="成果物">
        <button v-for="(x, i) in items" :key="x.t" role="radio" :aria-checked="n === i" @click="n = i">{{ x.t }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="選んだ成果物を、だれが読み、何に使うか">
      <text class="t-sub" x="20" y="14">書く時期: {{ c.from }}</text>
      <rect class="box accent" x="20" y="44" width="190" height="60" rx="8" />
      <text class="t-strong t-mid" x="115" y="74">{{ c.t }}</text>
      <g v-for="(r, i) in c.to" :key="r">
        <path class="line" :d="`M214 74 L 314 ${28 + i * 46}`" />
        <rect class="box" x="320" :y="10 + i * 46" width="340" height="36" rx="5" />
        <text x="336" :y="28 + i * 46">{{ r }}</text>
      </g>
      <text class="t-sub t-mid" x="115" y="122">{{ c.use }}</text>
      <rect class="box bad" x="20" y="146" width="640" height="34" rx="6" />
      <text class="t-bad" x="36" y="163">なければ: {{ c.lack }}</text>
    </svg>
    <p class="fx-note">書くときは、右側の人の顔を思い浮かべる。その人が、自分に聞かずに作業できれば、よい成果物になっている。</p>
  </div>
</template>
