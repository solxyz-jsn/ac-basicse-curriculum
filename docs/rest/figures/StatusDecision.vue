<script setup lang="ts">
// rest/02 全体像:番号と、呼ぶ側の行動。201、400、409 は samples/rest/02/status.out で確かめた
import { computed, ref } from 'vue'

const acts = ['先に進む', '利用者に直してもらう', 'ログインし直す', '待ってから、やり直す']
const cases = [
  { b: '201', t: '登録できた', a: 0, c: 'good', n: 'Location に、できたものの場所が入っている。' },
  { b: '400', t: '数量が 0', a: 1, c: 'accent', n: '同じものを送り直しても、必ず同じ結果になる。自動でやり直してはいけない。' },
  { b: '401', t: 'ログインが切れた', a: 2, c: 'accent', n: 'だれか分からない、という意味。送ったものは正しい。' },
  { b: '409', t: '出荷済だった', a: 1, c: 'accent', n: '入力は正しいが、今の状態とぶつかる。最新の状態を見せて、選び直してもらう。' },
  { b: '503', t: '混んでいる', a: 3, c: 'bad', n: 'Retry-After があれば、その秒数だけ待つ。全員が同時にやり直さないように、間隔をずらす。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>返ってきた番号</span>
      <div class="fx-seg" role="radiogroup" aria-label="返ってきた番号">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 180" role="img" aria-label="番号から、呼ぶ側のプログラムが選ぶ行動">
      <rect class="box" :class="c.c" x="20" y="52" width="170" height="72" rx="8" />
      <text class="t-strong t-mid" :class="'t-' + c.c" x="105" y="76">{{ c.b }}</text>
      <text class="t-mid" x="105" y="102">{{ c.t }}</text>
      <path class="line" d="M194 88 H 236 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-mid" x="306" y="62">番号を見て選ぶ</text>
      <rect class="box" x="244" y="72" width="124" height="34" rx="6" />
      <text class="t-mid" x="306" y="89">プログラム</text>
      <g v-for="(a, i) in acts" :key="a">
        <path class="line" :class="c.a === i ? c.c : 'dash'" :d="`M372 89 L 430 ${23 + i * 44}`" />
        <rect class="box" :class="c.a === i ? c.c : ''" :opacity="c.a === i ? 1 : 0.45" x="434" :y="5 + i * 44" width="226" height="36" rx="6" />
        <text class="t-mid" :class="c.a === i ? 't-strong t-' + c.c : ''" :opacity="c.a === i ? 1 : 0.55" x="547" :y="23 + i * 44">{{ a }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
