<script setup lang="ts">
// java-basic/04 全体像:HashSet は hashCode で入れる場所(バケット)を決め、同じ場所の要素とだけ equals で比べる
import { computed, ref } from 'vue'

const both = ref(true)
// Objects.hash("001", "C0001") = 64832116。HashMap の既定 16 バケットでは 9 番(Java 21 で計算)
// hashCode がないときはオブジェクトごとの値になり、実行のたびに変わる。図の 3 番と 12 番は一例
const v = computed(() => both.value
  ? { ha: '64832116', hb: '64832116', ba: 9, bb: 9, eq: 'equals → true:同じ値なので入れない', size: 1 }
  : { ha: '実行ごとに違う', hb: '実行ごとに違う', ba: 3, bb: 12, eq: '別のバケットなので equals は呼ばれない', size: 2 })
const bx = (i: number) => 20 + i * 40
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>CustomerKey がオーバーライドしているもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="CustomerKey がオーバーライドしているもの">
        <button role="radio" :aria-checked="both" @click="both = true">equals と hashCode</button>
        <button role="radio" :aria-checked="!both" @click="both = false">equals だけ</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 260" role="img" aria-label="同じ値の CustomerKey を 2 回 add したとき、hashCode で選ばれるバケットと、Set の要素数">
      <defs>
        <marker id="hb-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <rect class="box" x="20" y="14" width="300" height="50" rx="8" />
      <text class="t-mono" x="32" y="32">1 回目 new CustomerKey("001", "C0001")</text>
      <text class="t-sub" x="32" y="52">hashCode = {{ v.ha }}</text>
      <rect class="box" x="360" y="14" width="300" height="50" rx="8" />
      <text class="t-mono" x="372" y="32">2 回目 new CustomerKey("001", "C0001")</text>
      <text class="t-sub" x="372" y="52">hashCode = {{ v.hb }}</text>

      <path class="line" :d="`M170 64 C170 100, ${bx(v.ba) + 18} 100, ${bx(v.ba) + 18} 128`" marker-end="url(#hb-a)" />
      <path class="line" :class="both ? 'good' : 'bad'" :d="`M510 64 C510 100, ${bx(v.bb) + 18} 100, ${bx(v.bb) + 18} 128`" marker-end="url(#hb-a)" />

      <g v-for="i in 16" :key="i">
        <rect class="box" :class="(i - 1 === v.ba || i - 1 === v.bb) ? 'accent' : ''" :x="bx(i - 1)" y="134" width="36" height="36" rx="4" />
        <text class="t-sub t-mid" :x="bx(i - 1) + 18" y="152">{{ i - 1 }}</text>
      </g>
      <text class="t-sub" x="20" y="186">HashSet のバケット(既定は 16 個)</text>

      <text :class="both ? 't-good' : 't-bad'" x="20" y="214">{{ v.eq }}</text>
      <text class="t-strong" :class="both ? 't-good' : 't-bad'" x="20" y="242">keys.size() = {{ v.size }}</text>
    </svg>
    <p class="fx-note">
      HashSet は equals をすべての要素と比べるわけではない。hashCode が違えば別のバケットを探すので、
      equals だけをオーバーライドしても「同じ値」は見つからない。
    </p>
  </div>
</template>
