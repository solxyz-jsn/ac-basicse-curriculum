<script setup lang="ts">
// basic-design/01 全体像:画面遷移。画面と道は samples/basic-design/01/transitions.csv と screen.txt
import { computed, ref } from 'vue'

const P: Record<string, [number, number]> = { ログイン: [75, 84], 受注一覧: [225, 84], 受注登録: [400, 34], 受注詳細: [590, 84], 取消確認: [400, 134] }
const modes = [
  { b: 'ふつうの道', on: ['a', 'b', 'c', 'j'], n: '打ち合わせで最初に出てくるのは、この道だけ。' },
  { b: '戻る・やめる', on: ['d', 'e', 'f'], n: '入力の途中で戻ったとき、入れた内容を捨ててよいかを聞くか。戻った一覧は、前と同じ条件と位置か。' },
  { b: 'うまくいかない', on: ['g', 'h'], n: '同じ画面に戻り、理由を出す。入力した内容は残す。「在庫が足りない」のように、入力は正しいのに進めない場合もある。' },
  { b: '時間切れ', on: ['i'], n: 'どの画面からも起きる。電話で 40 分話した後に登録を押すと、入力した内容が消えてもよいか。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
const c = computed(() => ['good', 'accent', 'bad', 'bad'][n.value])
const ways = [
  { id: 'a', d: 'M129 84 H 167 m -7 -5 l 7 5 l -7 5' }, { id: 'b', d: 'M279 70 L 342 44 m -9 -1 l 9 1 l -5 8' },
  { id: 'c', d: 'M456 42 L 534 70 m -5 -8 l 5 8 l -9 2' }, { id: 'd', d: 'M342 54 L 283 78 m 9 2 l -9 -2 l 5 -8' },
  { id: 'e', d: 'M534 92 H 283 m 8 -5 l -8 5 l 8 5' }, { id: 'f', d: 'M456 128 L 540 108 m -9 -4 l 9 4 l -6 7' },
  { id: 'g', d: 'M376 14 C 376 -6 424 -6 424 12 m -7 -5 l 7 6 l 4 -8' }, { id: 'h', d: 'M56 64 C 56 42 94 42 94 62 m -7 -5 l 7 6 l 4 -8' },
  { id: 'j', d: 'M540 108 L 460 128 m 9 3 l -9 -3 l 6 -7' },
  { id: 'i', d: 'M346 34 H 310 V 176 M225 104 V 176 M590 104 V 176 H 75 V 108 m -5 8 l 5 -8 l 5 8 M400 154 V 176' }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>見る道</span>
      <div class="fx-seg" role="radiogroup" aria-label="見たい画面遷移の種類">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 -12 680 220" role="img" aria-label="5 つの画面と、選んだ種類の道">
      <path v-for="w in ways" v-show="m.on.includes(w.id)" :key="w.id" class="line" :class="c" :d="w.d" />
      <g v-for="([x, y], s) in P" :key="s">
        <rect class="box" :x="x - 54" :y="y - 20" width="108" height="40" rx="6" />
        <text class="t-strong t-mid" :x="x" :y="y">{{ s }}</text>
      </g>
      <text v-if="n === 2" class="t-bad" x="438" y="4">入力の誤り、在庫不足</text>
      <text v-if="n === 2" class="t-bad" x="106" y="46">パスワード違い</text>
      <text v-if="n === 3" class="t-bad t-mid" x="330" y="194">どこからでも、ログインへ</text>
      <text v-if="n === 1" class="t-accent t-mid halo" x="300" y="52">戻る</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
