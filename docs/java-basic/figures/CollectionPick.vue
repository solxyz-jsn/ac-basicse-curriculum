<script setup lang="ts">
// java-basic/03 全体像:同じ順で同じ値を入れても、実装によって重複と順序の扱いが変わる
import { computed, ref } from 'vue'

type Impl = 'ArrayList' | 'HashSet' | 'LinkedHashSet' | 'TreeSet'
const impl = ref<Impl>('ArrayList')
const input = ['B002', 'A001', 'B002', 'A010']
// 結果は Java 25 で、この順に add して出力した値
const result: Record<Impl, string[]> = {
  ArrayList: ['B002', 'A001', 'B002', 'A010'],
  HashSet: ['A010', 'B002', 'A001'],
  LinkedHashSet: ['B002', 'A001', 'A010'],
  TreeSet: ['A001', 'A010', 'B002']
}
const note: Record<Impl, string> = {
  ArrayList: 'List:重複もそのまま、入れた順に並ぶ。',
  HashSet: 'Set:重複は入らない。順序は保証されない(この並びは Java 25 で実行した結果で、変わりうる)。',
  LinkedHashSet: 'Set:重複は入らず、最初に入れた順を保つ。',
  TreeSet: 'Set:重複は入らず、値の昇順に並ぶ。'
}
const out = computed(() => result[impl.value])
const dup = (i: number) => impl.value !== 'ArrayList' && i === 2
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実装</span>
      <div class="fx-seg" role="radiogroup" aria-label="コレクションの実装">
        <button v-for="k in (['ArrayList', 'HashSet', 'LinkedHashSet', 'TreeSet'] as Impl[])" :key="k" role="radio" :aria-checked="impl === k" @click="impl = k">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 210" role="img" aria-label="4 つの値を add した順と、選んだ実装から取り出したときの順">
      <defs>
        <marker id="cp-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <text class="t-sub" x="20" y="16">add する順</text>
      <g v-for="(v, i) in input" :key="'in' + i">
        <rect class="box" :class="dup(i) ? 'bad' : ''" :x="20 + i * 110" y="28" width="96" height="34" rx="6" />
        <text class="t-mono t-mid" :x="68 + i * 110" y="45">{{ v }}</text>
        <text v-if="dup(i)" class="t-sub t-bad t-mid" :x="68 + i * 110" y="76">重複:入らない</text>
      </g>
      <path class="line" d="M240 92 L240 118" marker-end="url(#cp-a)" />
      <text class="t-mono halo" x="252" y="105">{{ impl }}</text>
      <text class="t-sub" x="20" y="132">for 文で取り出す順</text>
      <g v-for="(v, i) in out" :key="impl + i" class="swap">
        <rect class="box good" :x="20 + i * 110" y="144" width="96" height="34" rx="6" />
        <text class="t-mono t-mid" :x="68 + i * 110" y="161">{{ v }}</text>
      </g>
      <text class="t-sub" x="20" y="200">要素数 {{ out.length }}</text>
    </svg>
    <p class="fx-note">{{ note[impl] }}</p>
  </div>
</template>

<style scoped>
.swap { animation: fade .3s ease }
@keyframes fade { from { opacity: 0 } to { opacity: 1 } }
@media (prefers-reduced-motion: reduce) { .swap { animation: none } }
</style>
