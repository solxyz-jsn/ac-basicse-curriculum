<script setup lang="ts">
// pm/04 全体像:samples/pm/04/expected.txt(目安の範囲は、教材用に作ったもの)
import { computed, ref } from 'vue'

const mods = [
  { b: '受注', t: 100, g: 3, r: '両方とも範囲内', c: 'accent', n: '数字の上では問題なし。しかし、30 件のうち 19 件が「締め日の境目」に集まっていた。範囲内でも、中身の偏りを見る。' },
  { b: '在庫', t: 50, g: 1, r: 'テストが少なく、バグも少ない', c: 'bad', n: 'バグが少ないのは、よくできているからではなく、探していないからかもしれない。いちばん見落としやすい場所。' },
  { b: '請求', t: 110, g: 9, r: 'テストは十分で、バグが多い', c: 'bad', n: 'テストを増やしても、また出る。設計か、作り方に原因がある。直す前に、見直す範囲を決める。' },
  { b: 'マスタ', t: 110, g: 0.5, r: 'テストは十分で、バグが少ない', c: 'accent', n: '作りがよいのか、正常なケースばかりのテストなのか。数字では分からない。10 件抜き出して読む。' },
  { b: '帳票', t: 160, g: 3, r: 'テストが多く、バグは範囲内', c: 'accent', n: '悪いこととは限らない。難しい帳票なら自然。同じ確認を、値だけ変えて増やしていないかを聞く。' }
]
const n = ref(1)
const c = computed(() => mods[n.value])
const x = (t: number) => 70 + t * 2.2
const y = (g: number) => 196 - g * 18
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>機能</span>
      <div class="fx-seg" role="radiogroup" aria-label="機能">
        <button v-for="(k, i) in mods" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="横がテスト密度、縦がバグ密度。5 つの機能の位置">
      <line class="line" :x1="x(0)" :x2="x(180)" y1="196" y2="196" />
      <line class="line" :x1="x(0)" :x2="x(0)" y1="16" y2="196" />
      <rect class="box good" :x="x(80)" :y="y(4)" :width="88" :height="36" style="stroke-dasharray: 4 4" />
      <text class="t-sub t-mid" :x="x(100)" :y="y(4) - 10">目安の範囲</text>
      <text class="t-sub t-mid" :x="x(80)" y="210">80</text>
      <text class="t-sub t-mid" :x="x(120)" y="210">120</text>
      <text class="t-sub t-end" :x="x(180)" y="228">テスト密度(件 / KL)</text>
      <text class="t-sub t-end" x="64" :y="y(2)">2</text>
      <text class="t-sub t-end" x="64" :y="y(4)">4</text>
      <text class="t-sub" x="78" y="20">バグ密度(件 / KL)</text>
      <g v-for="(m, i) in mods" :key="m.b">
        <circle class="box" :class="n === i ? m.c : ''" :cx="x(m.t)" :cy="y(m.g)" :r="n === i ? 9 : 6" />
        <text class="halo" :class="n === i ? 't-strong' : 't-sub'" :x="x(m.t) + 14" :y="y(m.g) - (m.g < 1 ? 5 : 0)">{{ m.b }}</text>
      </g>
      <text class="t-strong" x="478" y="60">{{ c.b }}</text>
      <text :class="c.c === 'bad' ? 't-bad' : 't-accent'" x="478" y="86">{{ c.r }}</text>
      <text class="t-sub" x="478" y="110">テスト {{ c.t }}、バグ {{ c.g }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
