<script setup lang="ts">
// はじめに:段階ごとの本数と目安時間。各 index.md の hours を足した値
import { LEVELS, nodes } from './nodes'
const sum = (xs: typeof nodes) => xs.reduce((a, n) => a + n.hours, 0)
const rows = LEVELS.map(l => {
  const all = nodes.filter(n => n.level === l.v)
  const must = all.filter(n => n.kind === 'must')
  return { t: l.t, all: all.length, must: must.length, h: sum(all), mh: sum(must) }
})
</script>

<template>
  <table>
    <thead><tr><th>段階</th><th>本数</th><th>うち必須</th><th>目安の時間</th><th>うち必須</th></tr></thead>
    <tbody>
      <tr v-for="r in rows" :key="r.t"><td>{{ r.t }}</td><td>{{ r.all }} 本</td><td>{{ r.must }} 本</td><td>{{ r.h }} 時間</td><td>{{ r.mh }} 時間</td></tr>
      <tr><td>合計</td><td>{{ nodes.length }} 本</td><td>{{ rows.reduce((a, r) => a + r.must, 0) }} 本</td><td>{{ sum(nodes) }} 時間</td><td>{{ rows.reduce((a, r) => a + r.mh, 0) }} 時間</td></tr>
    </tbody>
  </table>
</template>
