<script setup lang="ts">
// monitor/02 全体像:samples/monitor/02 のログと expected.txt
import { ref } from 'vue'

const merged = ref(true)
const rows = [
  { t: '09:00:01.180', s: 'ap1', m: '在庫 API を呼ぶ', c: '' },
  { t: '09:00:01.215', s: 'stock', m: '行のロックを待つ(持ち主: 棚卸しバッチ)', c: 'bad' },
  { t: '09:00:04.190', s: 'ap1', m: '在庫 API の返事が 3 秒以内に来ない', c: '' },
  { t: '09:00:04.200', s: 'ap1', m: 'POST /orders 終了 500', c: '' },
  { t: '09:00:11.300', s: 'stock', m: '引き当て完了 P001', c: 'accent' }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ログの見方</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログの見方">
        <button role="radio" :aria-checked="!merged" @click="merged = false">AP サーバーだけ</button>
        <button role="radio" :aria-checked="merged" @click="merged = true">集めて、要求 r-101 で絞る</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="要求 r-101 に関するログの行を、時刻の順に並べたもの">
      <g v-for="(r, i) in rows" :key="r.t">
        <template v-if="merged || r.s === 'ap1'">
          <rect class="box" :class="r.c" x="16" :y="6 + i * 40" width="648" height="32" rx="6" />
          <text class="t-mono" x="30" :y="22 + i * 40">{{ r.t }}</text>
          <text class="t-mono" x="150" :y="22 + i * 40">{{ r.s }}</text>
          <text x="220" :y="22 + i * 40">{{ r.m }}</text>
        </template>
        <text v-else class="t-sub" x="30" :y="22 + i * 40">(別のサーバーにある。見えていない)</text>
      </g>
    </svg>
    <p class="fx-note">{{ merged ? '遅い理由は、棚卸しバッチが持つロックだった。さらに、画面にはエラーを返したのに、7 秒後に在庫が引き当てられている。在庫だけが減ったまま残る。' : '分かるのは「在庫の返事が遅かった」まで。在庫サーバーの担当者に問い合わせ、返事を待つことになる。' }}</p>
  </div>
</template>
