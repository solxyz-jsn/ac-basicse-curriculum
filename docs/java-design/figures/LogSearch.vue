<script setup lang="ts">
// java-design/05 全体像:同じ出来事の 2 つの書き方。右の形は samples/java-design/05/run.out(LEVEL=DEBUG)
import { computed, ref } from 'vue'

const opts = ['文だけ', '番号を付ける', 'A002 で探す', 'r-102 でつなげる']
const plain = ['INFO   処理開始', 'INFO   処理開始', 'INFO   登録しました', 'ERROR  エラー発生']
const good = [
  'DEBUG [r-101] 在庫を調べた order=A001 stock=10',
  'DEBUG [r-102] 在庫を調べた order=A002 stock=2',
  'INFO  [r-101] 受注を登録した order=A001 quantity=3',
  'WARN  [r-102] 在庫が足りない order=A002 quantity=5 stock=2'
]
const notes = [
  '2 人の操作が混ざっている。エラーが、どちらの受注のものかは、だれにも分からない。',
  '1 行ごとに、だれのリクエストか、どの受注か、判断に使った値が入っている。',
  '電話で聞いた受注番号で絞れた。5 個ほしいのに、2 個しかなかった。',
  '受注番号の入っていない行も、同じ番号のリクエストとしてつなげられる。長い処理ほど、差が出る。'
]
const n = ref(0)
const lines = computed(() => (n.value === 0 ? plain : good))
const on = (l: string) => n.value < 2 || l.includes(n.value === 2 ? 'A002' : 'r-102')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ログ</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログの書き方と探し方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="2 人の受注が混ざったログと、探した結果">
      <g v-for="(l, i) in lines" :key="l + i" :opacity="on(l) ? 1 : 0.3">
        <rect class="box" :class="n > 1 && on(l) ? 'accent' : ''" x="20" :y="8 + i * 36" width="640" height="30" rx="4" />
        <text class="t-mono" style="font-size: 13px; white-space: pre" x="34" :y="23 + i * 36">{{ l }}</text>
      </g>
      <rect class="box" :class="n === 0 ? 'bad' : 'good'" x="20" y="162" width="640" height="36" rx="6" />
      <text class="t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="36" y="180">{{ n === 0 ? 'A002 に何が起きたか: 分からない' : n === 1 ? 'A002 に何が起きたか: 探せる' : 'A002: 5 個に対して、在庫が 2 個' }}</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
