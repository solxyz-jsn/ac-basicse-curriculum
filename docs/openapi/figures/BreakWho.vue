<script setup lang="ts">
// openapi/02 全体像:変更の向きと、壊れる相手。判定は samples/openapi/02/diff.mjs と同じ決まり
import { computed, ref } from 'vue'

const cases = [
  { b: '必須の項目を増やす', q: false, r: true, qt: '送っていない人は、全部断られる', rt: '知らない項目は、無視すればよい', n: '送るものに必須を足すのが、いちばん多い事故。まず省略できる形で足す。' },
  { b: '項目をなくす', q: true, r: false, qt: '送られてきても、読まなければよい', rt: 'あるはずの値がない', n: '返すものから項目を消すと、画面は「undefined」を表示したり、計算で失敗したりする。' },
  { b: '値を増やす', q: true, r: false, qt: '選べるものが増えただけ', rt: '知らない HOLD が来て、分岐に入れない', n: '増やすだけなのに、返す側では壊れることがある。見落としやすい。' },
  { b: '上限を縮める', q: false, r: true, qt: '昨日まで通った長さが、断られる', rt: '用意した幅に、必ず収まる', n: '返すものを狭くするのは安全。送るものを狭くすると壊れる。向きが逆になる。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変更</span>
      <div class="fx-seg" role="radiogroup" aria-label="変更">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" :aria-label="`送るものは${c.q ? '壊れない' : '壊れる'}。返すものは${c.r ? '壊れない' : '壊れる'}`">
      <rect class="box" x="12" y="12" width="120" height="166" rx="8" />
      <text class="t-mid t-strong" x="72" y="84">使う側</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="72" y="106">前の版のまま</text>
      <rect class="box accent" x="548" y="12" width="120" height="166" rx="8" />
      <text class="t-mid t-strong" x="608" y="84">サーバー</text>
      <text class="t-mid t-accent" style="font-size: 12px" x="608" y="106">新しい版</text>
      <text class="t-strong" x="146" y="24">送るもの</text>
      <text class="t-end t-strong" :class="c.q ? 't-good' : 't-bad'" x="534" y="24">{{ c.q ? '壊れない' : '壊れる' }}</text>
      <path class="line" :class="c.q ? 'good' : 'bad'" d="M140 44 H 540 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" :class="c.q ? 't-good' : 't-bad'" x="340" y="66">{{ c.qt }}</text>
      <text class="t-strong" x="146" y="118">返すもの</text>
      <text class="t-end t-strong" :class="c.r ? 't-good' : 't-bad'" x="534" y="118">{{ c.r ? '壊れない' : '壊れる' }}</text>
      <path class="line" :class="c.r ? 'good' : 'bad'" d="M540 138 H 140 m 8 -6 l -8 6 l 8 6" />
      <text class="t-mid" :class="c.r ? 't-good' : 't-bad'" x="340" y="160">{{ c.rt }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
