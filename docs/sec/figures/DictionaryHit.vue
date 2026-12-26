<script setup lang="ts">
// sec/04 全体像:漏れた表と、よくあるパスワードの一覧。値は samples/sec/04/expected.txt
import { computed, ref } from 'vue'

const users = ['佐藤', '鈴木', '田中', '伊藤']
const plain = ['sakura', 'summer2026', 'sakura', 'kV8-tea-window-43']
const sha = ['d41dc6385e80…', '6a0436eecdad…', 'd41dc6385e80…', '4d3b57ac7719…']
const modes = [
  { b: 'そのまま保存', v: plain, f: [1, 1, 1, 1], work: 'いらない。見れば分かる', n: '全員の、ほかのサイトのログインまで危なくなる。同じものを使い回す人が多いから。' },
  { b: 'SHA-256', v: sha, f: [1, 1, 1, 0], work: '一覧を 1 回ハッシュにするだけ。全員に使える', n: '佐藤さんと田中さんの値が同じ。よくある言葉は、すぐに見つかる。長い言葉だけが残った。' },
  { b: '人ごとの値 + 遅い計算', v: ['716d2e0db64e…', '(人ごとに違う)', 'c0e664519c4d…', '(人ごとに違う)'], f: [2, 2, 2, 0], work: '一覧の全部を、1 人ずつ、遅い計算でやり直す', n: 'よくある言葉は、時間をかければ見つかる。なくなるのではなく、知らせて変えてもらう時間ができる。' }
]
const n = ref(1)
const m = computed(() => modes[n.value])
const label = (k: number) => ['見つからない', 'すぐに見つかる', '時間がかかる'][k]
const cls = (k: number) => ['good', 'bad', 'accent'][k]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>保存の仕方</span>
      <div class="fx-seg" role="radiogroup" aria-label="パスワードの保存の仕方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 216" role="img" aria-label="4 人分の保存された値と、元のパスワードが見つかるか">
      <text class="t-sub" x="130" y="12">漏れた表</text>
      <text class="t-sub t-mid" x="560" y="12">元のパスワード</text>
      <g v-for="(u, i) in users" :key="u">
        <text class="t-strong" x="20" :y="42 + i * 36">{{ u }}</text>
        <rect class="box" x="120" :y="27 + i * 36" width="300" height="30" rx="4" />
        <text class="t-mono" style="font-size: 13px" x="134" :y="42 + i * 36">{{ m.v[i] }}</text>
        <path class="line" :d="`M428 ${42 + i * 36} h 30 m -8 -6 l 8 6 l -8 6`" />
        <rect class="box" :class="cls(m.f[i])" x="466" :y="27 + i * 36" width="194" height="30" rx="4" />
        <text class="t-mid" :class="'t-' + cls(m.f[i])" x="563" :y="42 + i * 36">{{ label(m.f[i]) }}</text>
      </g>
      <rect class="box" x="20" y="176" width="640" height="34" rx="6" />
      <text class="t-sub" x="36" y="193">攻撃する人の手間</text>
      <text x="170" y="193">{{ m.work }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
