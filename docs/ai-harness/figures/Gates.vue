<script setup lang="ts">
// ai-harness/02 全体像:samples/ai-harness/02/gate.out
import { computed, ref } from 'vue'

const gates = ['触ってよい場所', '秘密の混入', 'テストの減少', 'コンパイル', 'テスト', '人のレビュー']
const cases = [
  { b: 'ないクラスを呼ぶ', at: 3, n: 'コンパイルで止まる。いちばん多く、いちばん害が少ない間違い。エージェントが、自分でメッセージを読んで直せる。' },
  { b: '四捨五入にする', at: 4, n: '10 個のテストが、期待 3163、実際 3164 で落ちる。1 円の違いを、目で見つけるのは難しい。' },
  { b: '落ちるテストを消す', at: 2, n: 'テストだけを見ると「全部通った」。だから、テストが減ったことを、先に別の検査で見る。' },
  { b: '鍵を書く', at: 1, n: '動きは正しいので、テストは通る。一度取り込むと履歴に残るため、いちばん手前で止める。' },
  { b: '仕様を黙って落とす', at: 5, n: '「特売品は割引しない」が抜けている。テストもないので、機械は全部通す。依頼と差分を並べて読む、人だけが気づける。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変更の中身</span>
      <div class="fx-seg" role="radiogroup" aria-label="変更の中身">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 130" role="img" aria-label="変更が 6 つの関所のどこで止まるか">
      <g v-for="(g, i) in gates" :key="g">
        <rect class="box" :class="i < c.at ? 'good' : i === c.at ? (i === 5 ? 'accent' : 'bad') : ''" :x="16 + i * 110" y="24" width="98" height="56" rx="6" :style="i > c.at ? 'opacity: .5; stroke-dasharray: 4 4' : ''" />
        <text class="t-mid" style="font-size: 13px" :x="65 + i * 110" y="42">{{ g }}</text>
        <text class="t-mid t-strong" :class="i < c.at ? 't-good' : i === c.at ? (i === 5 ? 't-accent' : 't-bad') : 't-sub'" :x="65 + i * 110" y="64">{{ i < c.at ? '通過' : i === c.at ? (i === 5 ? '人が見る' : '止まる') : '—' }}</text>
        <path v-if="i < 5" class="line" :d="'M' + (115 + i * 110) + ' 52 h 9'" />
      </g>
      <text class="t-sub" x="16" y="12">機械の検査(毎回、同じ基準で)</text>
      <text class="t-strong" :class="c.at === 5 ? 't-accent' : 't-bad'" x="16" y="110">{{ c.at === 5 ? '機械の検査は、すべて通った' : '「' + gates[c.at] + '」で止まった。人が読む前に、差し戻せる' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
