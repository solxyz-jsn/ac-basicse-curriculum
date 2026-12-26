<script setup lang="ts">
// java-design/01 全体像:変更の理由と、触る場所。クラスは samples/java-design/01/Main.java
import { computed, ref } from 'vue'

const reasons = [
  { b: '税率が変わる', who: '経理', hit: 0, n: '分けていれば、税のクラスだけを直し、税のテストだけを動かす。' },
  { b: 'DB の表が変わる', who: 'DB の担当', hit: 1, n: '業務の順番を持つ OrderService は、保存の相手が何かを知らない。だから、変わらない。' },
  { b: '通知の文面が変わる', who: '営業', hit: 2, n: '文面を直しただけなのに、全部入りの形では、税の計算まで試し直すことになる。' },
  { b: '手元で試したい', who: '自分', hit: 3, n: '全部入りの形は、本番の DB とメールがないと動かせない。分けた形なら、偽物を渡せる。' }
]
const parts = ['税の計算', '保存', '通知']
const n = ref(0)
const r = computed(() => reasons[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="変更の理由">
        <button v-for="(x, i) in reasons" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 212" role="img" aria-label="全部入りのクラスと、分けたクラスで、直す場所と試し直す場所">
      <text class="t-strong" x="20" y="14">1 つのクラスに全部</text>
      <rect class="box bad" x="20" y="28" width="250" height="140" rx="8" />
      <text class="t-sub" x="36" y="46">OrderServiceBefore</text>
      <g v-for="(p, i) in parts" :key="p">
        <rect class="box" :class="r.hit === i || r.hit === 3 ? 'bad' : ''" x="36" :y="60 + i * 34" width="218" height="28" rx="4" />
        <text class="t-mid" :class="r.hit === i || r.hit === 3 ? 't-bad' : ''" x="145" :y="74 + i * 34">{{ p }}</text>
      </g>
      <text class="t-bad" x="20" y="190">{{ r.hit === 3 ? '本物がないと、動かせない' : '試し直す: 3 つとも' }}</text>
      <text class="t-strong" x="310" y="14">変わる理由で分けた</text>
      <rect class="box" x="310" y="64" width="150" height="56" rx="6" />
      <text class="t-mid" x="385" y="84">OrderService</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="385" y="104">順番だけ</text>
      <g v-for="(p, i) in parts" :key="'a' + p">
        <path class="line" :class="r.hit === 3 && i > 0 ? 'dash' : ''" :d="`M460 92 L 508 ${46 + i * 48}`" />
        <rect class="box" :class="r.hit === i ? 'accent' : r.hit === 3 && i > 0 ? 'good' : ''" x="510" :y="28 + i * 48" width="150" height="36" rx="6" />
        <text class="t-mid" :class="r.hit === i ? 't-accent' : r.hit === 3 && i > 0 ? 't-good' : ''" x="585" :y="46 + i * 48">{{ r.hit === 3 && i > 0 ? '偽物の' + p : p }}</text>
      </g>
      <text class="t-good" x="310" y="190">{{ r.hit === 3 ? '手元で、すぐに動かせる' : `試し直す: ${parts[r.hit]}だけ` }}</text>
      <text class="t-sub t-end" x="660" y="190">言ってくる人: {{ r.who }}</text>
    </svg>
    <p class="fx-note">{{ r.n }}</p>
  </div>
</template>
