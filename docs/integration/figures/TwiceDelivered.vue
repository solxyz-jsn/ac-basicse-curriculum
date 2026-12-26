<script setup lang="ts">
// integration/04 全体像:m2 の処理のどこで落ちるか。残りの数は samples/integration/04(減らした後に落ちる場合)と、100-10-20-30 の計算
import { computed, ref } from 'vue'

const cases = [
  { b: '落ちない', at: -1, tries: 1, bad: 40, n: '3 つとも 1 回ずつ。どちらの作り方でも、残りは 40 個。' },
  { b: '減らす前に落ちる', at: 0, tries: 2, bad: 40, n: '在庫は、まだ減っていない。もう一度渡してもらえるので、用事はなくならない。' },
  { b: '「済んだ」の前に落ちる', at: 1, tries: 2, bad: 20, n: '在庫は減ったのに、箱の側は知らない。もう一度渡され、20 個を 2 回減らした。番号を覚えていれば、2 回目に気づける。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>2 つ目の用事で</span>
      <div class="fx-seg" role="radiogroup" aria-label="落ちる場所">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 208" role="img" aria-label="キューから用事を受け取り、在庫を減らし、済んだと伝える流れと、落ちた場所">
      <rect class="box" x="20" y="24" width="120" height="50" rx="6" />
      <text class="t-strong t-mid" x="80" y="40">キュー</text>
      <text class="t-sub t-mid" style="font-size: 12px" x="80" y="60">m2: 20 個</text>
      <path class="line" d="M146 49 H 216 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" :class="c.tries === 2 ? 't-bad' : 't-sub'" style="font-size: 12px" x="180" y="32">渡す {{ c.tries }} 回</text>
      <rect class="box" x="222" y="24" width="130" height="50" rx="6" :class="c.at === 1 ? 'accent' : ''" />
      <text class="t-mid" x="287" y="49">在庫を減らす</text>
      <path class="line" d="M358 49 H 516 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" x="522" y="24" width="138" height="50" rx="6" />
      <text class="t-mid" x="591" y="49">「済んだ」と伝える</text>
      <template v-if="c.at >= 0">
        <path class="line bad" :d="c.at ? 'M424 36 l 26 26 m 0 -26 l -26 26' : 'M168 40 l 18 18 m 0 -18 l -18 18'" />
        <text class="t-mid t-bad" :x="c.at ? 437 : 177" y="86">1 回目はここで落ちた</text>
      </template>
      <text class="t-sub" x="20" y="116">3 つの用事が終わった後の在庫(正しくは 40 個)</text>
      <rect class="box" :class="c.bad === 40 ? 'good' : 'bad'" x="20" y="130" width="640" height="32" rx="6" />
      <text x="36" y="146">届くたびに減らす</text>
      <text class="t-strong t-end" :class="c.bad === 40 ? 't-good' : 't-bad'" x="644" y="146">残り {{ c.bad }} 個</text>
      <rect class="box good" x="20" y="170" width="640" height="32" rx="6" />
      <text x="36" y="186">済んだ番号を、在庫と一緒に覚える</text>
      <text class="t-strong t-end t-good" x="644" y="186">残り 40 個</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
