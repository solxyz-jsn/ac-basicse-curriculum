<script setup lang="ts">
// batch/03 全体像:ジョブの順番と終わる時刻。計算は samples/batch/03/Main.java と同じ。時刻は expected.txt と一致する
import { computed, ref } from 'vue'

const net = [
  { n: '受信確認', m: 10, a: [] as number[] }, { n: '受注取込', m: 60, a: [0] }, { n: '在庫引当', m: 90, a: [1] },
  { n: '売上集計', m: 120, a: [1] }, { n: '会計送信', m: 30, a: [3] }, { n: '請求作成', m: 100, a: [2, 3] }, { n: '日付更新', m: 10, a: [4, 5] }
]
const picks = [{ b: 'なし', i: -1 }, { b: '受注取込', i: 1 }, { b: '在庫引当', i: 2 }, { b: '会計送信', i: 4 }, { b: '請求作成', i: 5 }]
const n = ref(0)
const bars = computed(() => {
  const ends: number[] = []
  return net.map((j, i) => {
    const s = Math.max(0, ...j.a.map(x => ends[x]))
    const e = s + j.m + (picks[n.value].i === i ? 60 : 0)
    ends.push(e)
    return { ...j, s, e, late: picks[n.value].i === i }
  })
})
const X = (m: number) => 110 + m * 1.08
const clock = (m: number) => `${Math.floor(22 + m / 60) % 24}:${String(m % 60).padStart(2, '0')}`
const end = computed(() => bars.value[6].e)
const notes = [
  '3:00 に終わる。6:00 までに、3 時間の余裕がある。',
  '取込を待つジョブが、全部 60 分後ろにずれる。',
  '30 分までは、売上集計を待つ間に吸収される。残りの 30 分だけ遅れる。',
  '請求作成のほうが後に終わるので、60 分遅れても、最後は変わらない。',
  '最後の時刻を決めている道の上にあるので、60 分がそのまま遅れになる。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>60 分遅れる</span>
      <div class="fx-seg" role="radiogroup" aria-label="遅れるジョブ">
        <button v-for="(x, i) in picks" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 246" role="img" aria-label="7 つのジョブの始まりと終わりの時刻">
      <g v-for="h in 9" :key="h">
        <path class="line dash" :d="`M${X((h - 1) * 60)} 22 V 194`" opacity="0.4" />
        <text class="t-sub t-mid" style="font-size: 12px" :x="X((h - 1) * 60)" y="10">{{ clock((h - 1) * 60) }}</text>
      </g>
      <path class="line bad" :d="`M${X(480)} 22 V 194`" />
      <g v-for="(j, i) in bars" :key="j.n">
        <text x="20" :y="36 + i * 24">{{ j.n }}</text>
        <rect class="box" :class="j.late ? 'bad' : 'accent'" :x="X(j.s)" :y="27 + i * 24" :width="(j.e - j.s) * 1.08" height="18" rx="3" />
        <text class="halo" style="font-size: 12px" :class="j.late ? 't-bad' : 't-sub'" :x="X(j.e) + 6" :y="36 + i * 24">{{ clock(j.e) }}</text>
      </g>
      <rect class="box" :class="end > 300 ? 'bad' : 'good'" x="20" y="204" width="640" height="36" rx="6" />
      <text class="t-strong" :class="end > 300 ? 't-bad' : 't-good'" x="36" y="222">全部終わるのは {{ clock(end) }}{{ end > 300 ? `(${end - 300} 分の遅れ)` : '(いつもどおり)' }}</text>
      <text class="t-sub t-end" x="646" y="222">期限は 6:00</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
