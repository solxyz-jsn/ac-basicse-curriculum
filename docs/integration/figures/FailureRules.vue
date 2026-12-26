<script setup lang="ts">
// integration/05 全体像:異常のときの決まり。決まりは samples/integration/05/spec.txt、動きは expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '届かない', sign: '1:30 になっても、ファイルがない', no: '0 件の日だと思い、そのまま締める', how: '0 件でも必ず置く約束なので、異常と分かる', yes: '1:30 に知らせ、2:30 に電話する', n: '「ない」が異常だと言えるのは、0 件の日にもファイルを置くと決めたから。' },
  { b: '途中で切れた', sign: '最後の数行がない', no: '読めた分だけ取り込む。売上が少ない', how: '最後の行(T)がない', yes: '1 件も取り込まず、次の連番で送り直し', n: '途中で切れた CSV も、CSV としては読める。終わりの印がないと、気づけない。' },
  { b: '1 行抜けた', sign: '2 件のはずが、1 件', no: 'だれも気づかず、月末に合わない', how: '数えた 1 件と、T の 2 件を比べる', yes: '1 件も取り込まず、次の連番で送り直し', n: '件数だけでなく、金額の合計も比べる。値が変わってしまったときにも気づける。' },
  { b: '2 回届いた', sign: '同じ名前が、もう一度来た', no: '売上が 2 倍になる', how: '取り込んだ名前を覚えている', yes: '取り込まない。中の番号が同じなら上書き', n: '送り直しは、必ず起きる。2 回届いても困らない形なら、相手に気軽に頼める。' },
  { b: '1 本飛んだ', sign: '001 の次に、003 が来た', no: '003 だけを取り込み、002 を忘れる', how: '連番が続いていない', yes: '002 を待つ', n: '後から 002 が来ると、古い値で上書きすることになる。順番を守って取り込む。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きたこと">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="決めていないときと、決めてあるときの違い">
      <rect class="box accent" x="180" y="6" width="320" height="36" rx="6" />
      <text class="t-strong t-mid t-accent" x="340" y="24">{{ c.sign }}</text>
      <path class="line bad" d="M250 46 L 172 72 m 4 -8 l -4 8 l 9 2" />
      <path class="line good" d="M430 46 L 508 72 m -9 2 l 9 -2 l -4 -8" />
      <text class="t-strong" x="20" y="66">決めていない</text>
      <text class="t-strong t-end" x="660" y="66">決めてある</text>
      <rect class="box bad" x="20" y="82" width="300" height="106" rx="6" />
      <text class="t-sub" x="36" y="104">気づく方法</text>
      <text class="t-bad" x="36" y="124" style="font-size: 13px">ない</text>
      <text class="t-sub" x="36" y="150">その夜</text>
      <text class="t-bad" x="36" y="170" style="font-size: 13px">{{ c.no }}</text>
      <rect class="box good" x="340" y="82" width="320" height="106" rx="6" />
      <text class="t-sub" x="356" y="104">気づく方法</text>
      <text class="t-good" x="356" y="124" style="font-size: 13px">{{ c.how }}</text>
      <text class="t-sub" x="356" y="150">その夜</text>
      <text class="t-good" x="356" y="170" style="font-size: 13px">{{ c.yes }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
