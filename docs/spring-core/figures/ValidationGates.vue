<script setup lang="ts">
// spring-core/05 全体像:3 つの関門。1 つ目から 3 つ目の入力の結果は samples/spring-core/05/valid.out。在庫の確認は、06 の OrderService と同じ考え方
import { computed, ref } from 'vue'

const gates = [
  { t: '型に変えられるか', s: 'JSON → OrderRequest' }, { t: '決まりに合うか', s: '@Valid' }, { t: '業務として受けられるか', s: 'Service と DB' }
]
const cases = [
  { b: '正しい', v: '"quantity": 3', stop: 3, res: '201', msg: '登録できた', n: 'Service のコードに届くときには、形の確認は済んでいる。' },
  { b: '文字を送った', v: '"quantity": "三"', stop: 0, res: '400', msg: '数に変えられない', n: 'record が作れないので、@Min の確認まで進まない。項目ごとの理由は返せない。' },
  { b: '範囲の外', v: '"quantity": 0', stop: 1, res: '400', msg: 'quantity: 1 以上の値にしてください', n: '項目の名前と理由が分かる。ほかの項目の誤りも、まとめて返せる。' },
  { b: '在庫より多い', v: '"quantity": 500', stop: 2, res: '409 など', msg: '在庫が足りません', n: '値そのものは正しい。DB を見て初めて断れるので、Service に書く。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const cls = (i: number) => i < c.value.stop ? 'good' : i === c.value.stop ? 'bad' : ''
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>送るもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="送る内容">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="送った値が、3 つの関門のどこで止まるか">
      <text class="t-mono" x="20" y="16">{{ c.v }}</text>
      <g v-for="(g, i) in gates" :key="g.t">
        <rect class="box" :class="cls(i)" :opacity="i > c.stop ? 0.4 : 1" :x="20 + i * 222" y="36" width="196" height="66" rx="6" />
        <text class="t-mid" :opacity="i > c.stop ? 0.5 : 1" :x="118 + i * 222" y="58">{{ g.t }}</text>
        <text class="t-sub t-mid" :opacity="i > c.stop ? 0.5 : 1" :x="118 + i * 222" y="82">{{ g.s }}</text>
        <path v-if="i < 2" class="line" :class="i < c.stop ? 'accent' : 'dash'" :d="`M${220 + i * 222} 69 H ${236 + i * 222} m -6 -5 l 6 5 l -6 5`" />
      </g>
      <rect class="box" :class="c.stop === 3 ? 'good' : 'bad'" x="20" y="126" width="640" height="40" rx="6" />
      <text class="t-strong" :class="c.stop === 3 ? 't-good' : 't-bad'" x="36" y="146">{{ c.res }}</text>
      <text x="116" y="146">{{ c.msg }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
