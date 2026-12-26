<script setup lang="ts">
// docker/04 全体像:DB が止まったときの 3 つの Pod。動きは samples/docker/04/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: 'どちらも見ない', cls: 'good', pod: '動いている', to: '届く', msg: '「ただいま使えません」と返せる', back: 'DB が戻れば、すぐ使える', n: 'アプリは元気なので、そのまま。画面には、アプリが作った案内を出せる。' },
  { b: 'readiness で DB を見る', cls: 'accent', pod: '外された', to: '届かない', msg: '入口から、何も返せない', back: 'DB が戻れば、自動で入る', n: '3 つとも同時に外れるので、送り先がなくなる。壊れてはいないが、案内も出せない。' },
  { b: 'liveness で DB を見る', cls: 'bad', pod: '作り直し', to: '届かない', msg: '入口から、何も返せない', back: '始まるまで、もっとかかる', n: '元気な箱を、3 つとも壊して作り直す。DB が戻った後も、アプリが始まるのを待つことになる。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>確認の作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="確認の作り方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 216" role="img" aria-label="入口、3 つの Pod、止まった DB">
      <rect class="box" x="12" y="54" width="110" height="50" rx="6" />
      <text class="t-mid t-strong" x="67" y="79">入口</text>
      <rect class="box bad" x="558" y="54" width="110" height="50" rx="6" />
      <text class="t-mid t-strong" x="613" y="71">DB</text>
      <text class="t-mid t-bad" style="font-size: 12px" x="613" y="90">停止</text>
      <g v-for="i in 3" :key="i">
        <path class="line" :class="n === 0 ? 'good' : 'dash'" :d="`M126 79 L 224 ${27 + (i - 1) * 52}`" />
        <path class="line dash" :d="`M446 ${27 + (i - 1) * 52} L 552 79`" />
        <rect class="box" :class="c.cls" x="230" :y="8 + (i - 1) * 52" width="212" height="38" rx="6" />
        <text class="t-strong" x="246" :y="27 + (i - 1) * 52">Pod {{ i }}</text>
        <text class="t-end" :class="'t-' + c.cls" x="428" :y="27 + (i - 1) * 52">{{ c.pod }}</text>
      </g>
      <rect class="box" :class="c.cls" x="12" y="172" width="322" height="36" rx="6" />
      <text :class="'t-' + c.cls" x="28" y="190">{{ c.msg }}</text>
      <rect class="box" :class="c.cls" x="346" y="172" width="322" height="36" rx="6" />
      <text :class="'t-' + c.cls" x="362" y="190">{{ c.back }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
