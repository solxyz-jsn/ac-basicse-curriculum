<script setup lang="ts">
// cicd/02 全体像:まちがいの種類と、止まる関所。結果は samples/cicd/02/run.out
import { computed, ref } from 'vue'

const gates = ['コンパイル', 'テスト', '静的解析', '配るものを作る']
const cases = [
  { b: 'まちがいなし', code: 'area.equals("離島")', stop: 9, msg: '4 つとも通った。main に取り込めば、検証の環境に進む', n: '通ったものだけが、配るもの(app.jar)になる。作るのは、この 1 回だけ。' },
  { b: '; を忘れた', code: 'return fee', stop: 0, msg: "ShippingFee.java:[8,19] ';'がありません", n: 'いちばん早く、いちばん安く見つかる。後ろの関所は、動かす必要もない。' },
  { b: '計算ちがい', code: 'fee += 50', stop: 1, msg: 'expected: <1100> but was: <650>', n: '文法は正しいので、コンパイルは通る。正しい答えを知っているのは、テストだけ。' },
  { b: '== で比べた', code: 'area == "離島"', stop: 2, msg: 'String パラメータを == や != を使用して比較しています', n: 'テストも通ってしまった。本番では、外から来た文字と比べるので、いつも「違う」になる。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const st = (i: number) => (i < c.value.stop ? 'good' : i === c.value.stop ? 'bad' : 'dash')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書いたもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="書いたもの">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="4 つの関所と、止まった所">
      <text class="t-sub" x="12" y="18">コード</text>
      <text class="t-mono" :class="n ? 't-bad' : ''" x="72" y="18">{{ c.code }}</text>
      <g v-for="(g, i) in gates" :key="g">
        <path v-if="i > 0" class="line" :class="i <= c.stop ? 'good' : 'dash'" :d="`M${154 + (i - 1) * 171} 70 h 23 m -7 -5 l 7 5 l -7 5`" />
        <rect class="box" :class="st(i)" :x="12 + i * 171" y="42" width="136" height="56" rx="6" />
        <text class="t-mid t-strong" :class="i > c.stop ? 't-sub' : ''" style="font-size: 13px" :x="80 + i * 171" y="60">{{ g }}</text>
        <text class="t-mid" :class="i < c.stop ? 't-good' : i === c.stop ? 't-bad' : 't-sub'" style="font-size: 12px" :x="80 + i * 171" y="81">{{ i < c.stop ? '通った' : i === c.stop ? '止まった' : '動かない' }}</text>
      </g>
      <rect class="box" :class="n ? 'bad' : 'good'" x="12" y="122" width="649" height="52" rx="6" />
      <text class="t-sub" style="font-size: 12px" x="28" y="138">{{ n ? '書いた人に返るもの' : '結果' }}</text>
      <text :class="n ? 't-bad' : 't-good'" style="font-size: 13px" x="28" y="159">{{ c.msg }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
