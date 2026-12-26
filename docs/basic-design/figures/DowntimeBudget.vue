<script setup lang="ts">
// basic-design/03 全体像:稼働率と止まってよい時間。時間は samples/basic-design/03/expected.txt。要る作りは、代表的な例
import { computed, ref } from 'vue'

const rates = [
  { b: '99%', h: 87.6, y: '87.6 時間', m: '7.3 時間', need: ['1 台ずつ', '壊れたら、翌日に直す', '毎日のバックアップから戻す'], n: '丸 1 日止まることが、年に 3 回あってもよい、という約束。' },
  { b: '99.5%', h: 43.8, y: '43.8 時間', m: '3.7 時間', need: ['1 台 + すぐ使える予備', '昼間は、数時間で直す', '更新の記録も残す'], n: '業務時間だけ使う社内システムで、選ばれることの多い範囲。' },
  { b: '99.9%', h: 8.76, y: '8.8 時間', m: '44 分', need: ['全部を 2 台ずつ', '自動で切り替える', '夜間も、見張る人がいる'], n: '人が気づいて、集まって、直すには短い。自動の切り替えが要る。' },
  { b: '99.99%', h: 0.88, y: '53 分', m: '4 分', need: ['離れた場所にも置く', '止めずに、入れ替える', '24 時間の体制'], n: '1 か月に 4 分。人が画面を開いたときには、もう使い切っている。' }
]
const n = ref(1)
const r = computed(() => rates[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>稼働率</span>
      <div class="fx-seg" role="radiogroup" aria-label="稼働率">
        <button v-for="(x, i) in rates" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="稼働率ごとの、止まってよい時間と、要る作り">
      <text class="t-sub" x="20" y="14">1 年で、止まってよい時間</text>
      <text class="t-strong t-end" x="660" y="14">{{ r.y }}(1 か月なら {{ r.m }})</text>
      <rect class="box" x="20" y="28" width="640" height="26" rx="4" />
      <rect class="box accent" x="20" y="28" :width="Math.max(4, r.h / 87.6 * 640)" height="26" rx="4" />
      <text class="t-sub" x="20" y="84">そのために要る作りと体制</text>
      <g v-for="(t, i) in r.need" :key="t">
        <rect class="box accent" :x="20 + i * 216" y="98" width="206" height="40" rx="6" />
        <text class="t-mid" :x="123 + i * 216" y="118" style="font-size: 13px">{{ t }}</text>
      </g>
      <text class="t-sub" x="20" y="166">費用</text>
      <rect v-for="i in 4" :key="i" class="box" :class="i <= n + 1 ? 'bad' : ''" :x="60 + (i - 1) * 44" y="154" width="38" height="24" rx="4" />
      <text class="t-sub" x="248" y="166">多いほど高い(大まかな目安)</text>
    </svg>
    <p class="fx-note">{{ r.n }}</p>
  </div>
</template>
