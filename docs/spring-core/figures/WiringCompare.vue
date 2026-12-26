<script setup lang="ts">
// spring-core/01 全体像:相手を自分で作る場合と、渡してもらう場合。クラスは samples/spring-core/01
import { computed, ref } from 'vue'

const modes = [
  { b: '自分で new する', code: 'stock = new JdbcStockRepository();', who: 'OrderService が自分で決める', to: 'JdbcStockRepository', sub: '本番の DB', ok: 'bad', n: 'テストでも本番でも、DB につながる。「在庫が 3 個のとき」を試すには、DB の中身を 3 個にするしかない。' },
  { b: '渡してもらう(本番)', code: 'OrderService(StockRepository stock)', who: 'Spring が渡す', to: 'JdbcStockRepository', sub: '本番の DB', ok: 'accent', n: 'OrderService は、StockRepository という役割しか知らない。どの実装が来るかは、外で決まる。' },
  { b: '渡してもらう(テスト)', code: 'OrderService(StockRepository stock)', who: 'テストが渡す', to: 'product -> 3', sub: 'いつも 3 個と答える', ok: 'good', n: 'OrderService のコードは 1 文字も変えていない。DB なしで、好きな在庫の数を試せる。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>相手の決め方</span>
      <div class="fx-seg" role="radiogroup" aria-label="使う相手の決め方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="OrderService と、在庫を調べる相手が、どうつながるか">
      <rect class="box" x="20" y="42" width="320" height="84" rx="8" />
      <text class="t-strong" x="36" y="64">OrderService</text>
      <rect class="box" :class="n === 0 ? 'bad' : ''" x="32" y="82" width="296" height="32" rx="4" />
      <text class="t-mono" :class="n === 0 ? 't-bad' : ''" x="42" y="98">{{ m.code }}</text>
      <path class="line" :class="m.ok" d="M344 84 H 432 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-mid halo" x="388" y="26">{{ m.who }}</text>
      <rect class="box" :class="m.ok" x="440" y="42" width="220" height="84" rx="8" />
      <text class="t-strong t-mid" x="550" y="72">{{ m.to }}</text>
      <text class="t-sub t-mid" x="550" y="98">{{ m.sub }}</text>
      <text class="t-sub" x="20" y="152">{{ n === 0 ? '矢印の先を、外から変えられない' : '矢印の先を、外から変えられる' }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
