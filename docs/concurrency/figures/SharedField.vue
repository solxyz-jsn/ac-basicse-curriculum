<script setup lang="ts">
// concurrency/04 全体像:1 つしかない OrderService に、2 人の要求が重なる。samples/concurrency/04/expected.txt
import { computed, ref } from 'vue'

const steps = [
  { user: '(なし)', sato: '', suzuki: '', n: 'サーバーの起動時に、OrderService が 1 つだけ作られる。' },
  { user: '佐藤', sato: '自分の名前を入れる', suzuki: '', n: '佐藤さんの要求が来て、フィールドに「佐藤」を入れる。このあと DB の返事を待つ。' },
  { user: '鈴木', sato: 'DB の返事を待つ', suzuki: '自分の名前を入れる', n: '待っている間に鈴木さんの要求が来て、同じフィールドを「鈴木」に書き換える。' },
  { user: '鈴木', sato: '「鈴木」と記録する', suzuki: '「鈴木」と記録する', n: '佐藤さんの注文の登録者が、鈴木になった。1 人ずつ試すテストでは、決して起きない。' }
]
const n = ref(3)
const s = computed(() => steps[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>時間</span>
      <div class="fx-seg" role="radiogroup" aria-label="時間の進み">
        <button v-for="(x, i) in ['起動', '佐藤が来た', '鈴木が来た', '記録']" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 164" role="img" aria-label="佐藤と鈴木の 2 つの要求が、1 つの OrderService のフィールドを共有する様子">
      <g v-for="(p, i) in [{ w: '佐藤の要求', d: s.sato }, { w: '鈴木の要求', d: s.suzuki }]" :key="p.w">
        <rect class="box" :class="n === 3 && i === 0 ? 'bad' : ''" x="16" :y="16 + i * 76" width="230" height="58" rx="8" :style="p.d ? '' : 'stroke-dasharray: 4 4'" />
        <text class="t-strong" x="30" :y="34 + i * 76">{{ p.w }}</text>
        <text class="t-sub" x="30" :y="56 + i * 76">{{ p.d || 'まだ来ていない' }}</text>
        <path v-if="p.d" class="line" :class="n === 3 && i === 0 ? 'bad' : ''" :d="`M250 ${45 + i * 76} L 386 ${66 + i * 34}`" />
      </g>
      <rect class="box" x="390" y="26" width="274" height="116" rx="8" />
      <text class="t-strong t-mid" x="527" y="48">OrderService(全員で 1 つ)</text>
      <rect class="box" :class="n === 3 ? 'bad' : 'accent'" x="412" y="72" width="230" height="46" rx="6" />
      <text class="t-mid t-mono" x="527" y="95">loginUser = {{ s.user }}</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
