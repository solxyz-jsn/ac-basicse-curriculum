<script setup lang="ts">
// migration/02 全体像:samples/migration/02 の tasks.csv と expected.txt(20:00 開始、5:00 が期限)
import { computed, ref } from 'vue'

const names = ['停止', '控えを取る', '取り出す', '変換して入れる', '索引', '照らす', 'アプリ', '業務の確認', '開放']
const before = [[], [0], [0], [2], [3], [4], [1], [5, 6], [7]]
const runs = [
  { b: '予定', m: [15, 40, 60, 90, 20, 30, 20, 60, 15], t: '終わり 0:50。余り 250 分', c: 't-good', n: '机の上の計画。入れる時間は、見本のデータで測った値から置いた。' },
  { b: '1 回目', m: [20, 55, 60, 260, 0, 50, 20, 90, 15], t: '終わり 4:15。余り 45 分', c: 't-bad', n: '入れる時間が、予定の約 3 倍。しかも、索引を作るのを忘れ、照らす作業と業務の確認が遅くなった。1 つ失敗したら、朝に間に合わない。' },
  { b: '2 回目', m: [15, 50, 60, 130, 35, 30, 20, 60, 15], t: '終わり 1:45。余り 195 分', c: 't-good', n: '索引を後から作る順に直し、入れる処理を並列にした。余り 195 分は、戻す時間(120 分)より長い。ここで初めて、本番の日を決められる。' }
]
const n = ref(1)
const r = computed(() => runs[n.value])
const bars = computed(() => {
  const end: number[] = []
  return r.value.m.map((m, i) => {
    const at = Math.max(0, ...before[i].map((b) => end[b]))
    end[i] = at + m
    return { at, m, t: names[i], main: i !== 1 && i !== 6 }
  })
})
const x = (min: number) => 120 + min * 0.98
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>切替の時間</span>
      <div class="fx-seg" role="radiogroup" aria-label="予定とリハーサル">
        <button v-for="(k, i) in runs" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 262" role="img" aria-label="切替の作業を、始まりと終わりの時刻で並べた帯の図">
      <g v-for="h in [0, 2, 4, 6, 8]" :key="h">
        <line class="line dash" :x1="x(h * 60)" :x2="x(h * 60)" y1="22" y2="232" />
        <text class="t-sub t-mid" :x="x(h * 60)" y="12">{{ (20 + h) % 24 }}:00</text>
      </g>
      <line class="line bad" :x1="x(540)" :x2="x(540)" y1="22" y2="232" />
      <text class="t-bad t-mid" :x="x(540)" y="12" style="font-size: 12px">5:00 期限</text>
      <g v-for="(b, i) in bars" :key="b.t">
        <text class="t-sub" x="10" :y="36 + i * 23">{{ b.t }}</text>
        <rect class="box" :class="b.main ? 'accent' : ''" :x="x(b.at)" :y="27 + i * 23" :width="Math.max(b.m * 0.98, 0)" height="17" rx="3" />
        <text v-if="b.m === 0" class="t-bad" :x="x(b.at) + 6" :y="36 + i * 23" style="font-size: 12px">忘れた</text>
      </g>
      <text class="t-strong" :class="r.c" x="10" y="250">{{ r.t }}</text>
      <text class="t-sub t-end" x="670" y="250">青 = 遅れると、全体が遅れる</text>
    </svg>
    <p class="fx-note">{{ r.n }}</p>
  </div>
</template>
