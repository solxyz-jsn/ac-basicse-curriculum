<script setup lang="ts">
// monitor/04 全体像:CPU の値と通知は samples/monitor/04/Main.java と expected.txt
import { computed, ref } from 'vue'

const cpu = [60, 79, 82, 78, 83, 77, 81, 76, 60, 58, 85, 91, 94, 96, 79, 88, 86, 84, 72, 65]
const rules = [
  { b: '80% を超えたら', on: [2, 4, 6, 10, 15], off: [3, 5, 7, 14, 18], c: 'bad', n: '20 分間に 10 通。はじめの 6 通は、放っておいてよい揺れだった。これが毎晩続くと、本物の 1 通も読まれなくなる。' },
  { b: '3 分続いたら', on: [12, 17], off: [14, 18], c: 'accent', n: '短い揺れでは鳴らなくなった。ただし、途中で 1 分だけ下がったので、1 つの出来事が 2 回分の知らせになった。' },
  { b: '3 分続いたら + 70% で復旧', on: [12], off: [19], c: 'good', n: '鳴る線と、止む線を分けた。1 つの出来事に、発生と復旧が 1 通ずつ。気づくのは 2 分遅くなる。その 2 分を待てるかどうかは、業務で決める。' }
]
const n = ref(0)
const r = computed(() => rules[n.value])
const x = (i: number) => 60 + i * 31
const y = (v: number) => 170 - (v - 50) * 3
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>知らせる決まり</span>
      <div class="fx-seg" role="radiogroup" aria-label="アラートの決まり">
        <button v-for="(k, i) in rules" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 212" role="img" aria-label="20 分間の CPU 使用率と、通知が出た時刻">
      <line class="line bad dash" x1="56" x2="664" :y1="y(80)" :y2="y(80)" />
      <text class="t-sub t-end" x="50" :y="y(80)">80%</text>
      <template v-if="n === 2">
        <line class="line good dash" x1="56" x2="664" :y1="y(70)" :y2="y(70)" />
        <text class="t-sub t-end" x="50" :y="y(70)">70%</text>
      </template>
      <path class="line" :d="'M' + cpu.map((v, i) => `${x(i)} ${y(v)}`).join(' L ')" />
      <circle v-for="i in r.on" :key="'a' + i" class="box bad" :cx="x(i)" :cy="y(cpu[i])" r="7" />
      <circle v-for="i in r.off" :key="'b' + i" class="box good" :cx="x(i)" :cy="y(cpu[i])" r="7" />
      <line class="line" x1="56" x2="664" y1="176" y2="176" />
      <text v-for="t in [0, 5, 10, 15]" :key="t" class="t-sub t-mid" :x="x(t)" y="190">{{ t }} 分</text>
      <circle class="box bad" cx="420" cy="202" r="6" /><text class="t-sub" x="432" y="202">発生の通知</text>
      <circle class="box good" cx="530" cy="202" r="6" /><text class="t-sub" x="542" y="202">復旧の通知</text>
      <text class="t-strong" :class="'t-' + r.c" x="60" y="12">通知 {{ r.on.length + r.off.length }} 通</text>
    </svg>
    <p class="fx-note">{{ r.n }}</p>
  </div>
</template>
