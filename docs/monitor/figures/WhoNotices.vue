<script setup lang="ts">
// monitor/01 全体像:samples/monitor/01/expected.txt の結果
import { computed, ref } from 'vue'

const cases = [
  { b: 'プロセスが落ちた', ok: [0, 0, 0, 0, 0], n: 'これは、どの監視でも気づける。監視がこの場合しか試されていないと、「監視は動いている」と思い込む。' },
  { b: 'DB につながらない', ok: [1, 1, 0, 1, 0], n: 'アプリが例外を捕まえて「混み合っています」を 200 で返した。画面の番号だけを見る監視は、正常だと言い続ける。' },
  { b: '画面が固まった', ok: [1, 1, 1, 0, 0], n: '軽い /health は、返事ができる。止まっているのは、業務の画面だけ。' },
  { b: '検索結果が空', ok: [1, 1, 1, 1, 0], n: '部品はどれも正常。業務だけが壊れている。画面の中身まで見て、初めて気づける。' }
]
const checks = ['ポート', '/health', '/health/ready', '画面の番号(200)', '画面の中身']
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きた障害">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 128" role="img" aria-label="5 種類の監視が、障害に気づいたかどうか">
      <text class="t-sub" x="16" y="14">機械に近い</text>
      <text class="t-sub t-end" x="664" y="14">利用者に近い</text>
      <path class="line" d="M88 14 H 578 m -7 -5 l 7 5 l -7 5" />
      <g v-for="(k, i) in checks" :key="k">
        <rect class="box" :class="c.ok[i] ? '' : 'good'" :x="16 + i * 131" y="34" width="124" height="80" rx="8" />
        <text class="t-mid" :x="78 + i * 131" y="58">{{ k }}</text>
        <text class="t-strong t-mid" :class="c.ok[i] ? 't-bad' : 't-good'" :x="78 + i * 131" y="90">{{ c.ok[i] ? '気づかない' : '気づく' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
