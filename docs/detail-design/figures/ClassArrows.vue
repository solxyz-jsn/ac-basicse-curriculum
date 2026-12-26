<script setup lang="ts">
// detail-design/02:クラス図の線の種類と、Java のコード(samples/detail-design/02)の対応
import { computed, ref } from 'vue'

const kinds = [
  { b: '関連', a: 'OrderService', z: 'StockService', code: 'private final StockService stock;', dash: false, head: 'open', n: 'フィールドに持って、使い続ける。実線の矢印。' },
  { b: '実現', a: 'JdbcOrderRepository', z: '«interface» OrderRepository', code: 'class JdbcOrderRepository implements OrderRepository', dash: true, head: 'tri', n: 'インタフェースを実装する。破線と白い三角。継承(extends)なら、実線と白い三角になる。' },
  { b: 'コンポジション', a: 'Order', z: 'OrderLine', code: 'private final List<OrderLine> lines = new ArrayList<>();', dash: false, head: 'diamond', n: '全体と部分。受注がなくなれば、明細もなくなる。持つ側に黒いひし形を付ける。数は「1 つの受注に 1 つ以上」。' },
  { b: '依存', a: 'OrderService', z: 'Order', code: 'String register(Order order) { … }', dash: true, head: 'open', n: '引数や戻り値で、一時的に使うだけ。破線の矢印。' }
]
const n = ref(0)
const k = computed(() => kinds[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>線の種類</span>
      <div class="fx-seg" role="radiogroup" aria-label="クラス図の線の種類">
        <button v-for="(x, i) in kinds" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="選んだ種類の線で結ばれた 2 つのクラスと、対応するコード">
      <rect class="box accent" x="20" y="14" width="220" height="56" rx="4" />
      <text class="t-strong t-mid" x="130" y="42">{{ k.a }}</text>
      <rect class="box" x="440" y="14" width="220" height="56" rx="4" />
      <text class="t-strong t-mid" x="550" y="42">{{ k.z }}</text>
      <path class="line" :class="k.dash ? 'dash' : ''" :d="`M${k.head === 'diamond' ? 268 : 242} 42 H ${k.head === 'tri' ? 422 : 438}`" />
      <path v-if="k.head === 'open'" class="line" d="M428 35 L 438 42 L 428 49" />
      <path v-if="k.head === 'tri'" class="line" d="M438 42 L 422 33 V 51 Z" />
      <path v-if="k.head === 'diamond'" class="line" d="M242 42 L 255 35 L 268 42 L 255 49 Z" style="fill: currentColor" />
      <text v-if="k.head === 'diamond'" class="t-sub" x="274" y="28">1</text>
      <text v-if="k.head === 'diamond'" class="t-sub t-end" x="432" y="28">1..*</text>
      <rect class="box" x="20" y="96" width="640" height="40" rx="6" />
      <text class="t-mono" x="36" y="116">{{ k.code }}</text>
    </svg>
    <p class="fx-note">{{ k.n }}</p>
  </div>
</template>
