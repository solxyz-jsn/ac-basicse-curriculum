<script setup lang="ts">
// deps/04 全体像:期限と始める時期。期限は samples/deps/04/eol.csv(endoflife.date で 2026-12-26 に確認)
import { computed, ref } from 'vue'

const opts = [3, 9, 18]
const n = ref(1)
const items = [
  { t: 'Spring Boot 3.5', y: 2026, m: 6 },
  { t: 'PostgreSQL 14', y: 2026, m: 11.4 },
  { t: 'Tomcat 9.0', y: 2027, m: 3 },
  { t: 'AlmaLinux 8', y: 2029, m: 5 },
  { t: 'Corretto 21', y: 2030, m: 10 }
]
const X = (y: number, m: number) => 150 + ((y - 2026) * 12 + m) * 8.6
const now = X(2026, 11.85)
const rows = computed(() =>
  items.map((i) => {
    const end = X(i.y, i.m)
    const start = end - opts[n.value] * 8.6
    const st = end <= now ? 'bad' : start <= now ? 'accent' : 'good'
    return { t: i.t, end, start: Math.max(start, 150), st, s: st === 'bad' ? '切れている' : st === 'accent' ? 'もう始める' : 'まだ先' }
  })
)
const count = computed(() => rows.value.filter((r) => r.st !== 'good').length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>準備の時間</span>
      <div class="fx-seg" role="radiogroup" aria-label="準備の時間">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }} か月</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" :aria-label="`5 つの製品の期限と準備の期間。いま動くものは ${count} つ`">
      <g v-for="y in 5" :key="y">
        <text class="t-sub t-mid" style="font-size: 12px" :x="X(2025 + y, 6)" y="12">{{ 2025 + y }}</text>
        <path class="line dash" :d="`M${X(2025 + y, 0)} 22 V 192`" />
      </g>
      <g v-for="(r, i) in rows" :key="r.t">
        <text x="12" :y="40 + i * 34">{{ r.t }}</text>
        <rect class="box" :x="150" :y="30 + i * 34" :width="r.end - 150" height="20" rx="3" />
        <rect class="box" :class="r.st" :x="r.start" :y="30 + i * 34" :width="r.end - r.start" height="20" rx="3" />
        <text v-if="r.end < 540" :class="'t-' + r.st" class="halo" style="font-size: 12px" :x="Math.max(r.end, now) + 10" :y="40 + i * 34">{{ r.s }}</text>
        <text v-else :class="'t-' + r.st" class="t-end halo" style="font-size: 12px" :x="r.start - 10" :y="40 + i * 34">{{ r.s }}</text>
      </g>
      <path class="line accent" :d="`M${now} 22 V 200`" />
      <text class="t-mid t-accent t-strong" style="font-size: 12px" :x="now" y="212">今日</text>
      <text class="t-end t-strong" x="668" y="212">いま動くもの: {{ count }} つ</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '3 か月で済むと思うと、Tomcat は「まだ先」に見える。実際は、あと 95 日しかない。' : n === 1 ? '色の付いた所が、準備の期間。今日の線が、もう中に入っているものは、期限が先でも、始めていないと遅れる。' : '予算を取る所から数えると、1 年半かかることも多い。それでも AlmaLinux と Java は、まだ先。急ぐ 3 つに集中できる。' }}</p>
  </div>
</template>
