<script setup lang="ts">
// tx/05 全体像:7 つの場合に残ったもの。すべて samples/tx/05/propagation.out の件数
import { computed, ref } from 'vue'

const cases = [
  { b: '記録も一緒', tx: 1, ex: '実行時例外', o: 0, a: 0, ok: true, n: '記録は、呼んだ側のトランザクションに入った。だから、一緒に取り消された。' },
  { b: '記録は別', tx: 2, ex: '実行時例外', o: 0, a: 1, ok: true, n: '記録は先に、別に確定している。受注が取り消されても残る。' },
  { b: '検査例外', tx: 1, ex: '検査例外', o: 1, a: 0, ok: false, n: '失敗したのに、受注が残った。rollbackFor を書けば 0 件になる。' },
  { b: '中から呼ぶ', tx: 0, ex: '実行時例外', o: 1, a: 0, ok: false, n: '代理を通らないので、トランザクションが始まっていない。INSERT が、その場で確定した。' },
  { b: '捕まえて続ける', tx: 1, ex: '最後に UnexpectedRollback', o: 0, a: 0, ok: false, n: '受注だけは登録したつもりが、全部取り消された。中の失敗で、すでに「確定できない」印が付いていた。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場合</span>
      <div class="fx-seg" role="radiogroup" aria-label="呼び方と例外の組み合わせ">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="トランザクションの範囲と、DB に残った受注と記録の件数">
      <rect class="box" :class="c.tx === 0 ? 'dash' : 'accent'" x="20" y="10" width="440" height="104" rx="8" />
      <text :class="c.tx === 0 ? 't-bad' : 't-accent'" x="36" y="27">{{ c.tx === 0 ? 'トランザクションが始まっていない' : '受注のトランザクション' }}</text>
      <rect class="box" x="36" y="46" width="170" height="52" rx="6" />
      <text class="t-mid" x="121" y="72">受注を登録する</text>
      <rect v-if="c.tx === 2" class="box good" x="226" y="38" width="222" height="68" rx="8" />
      <rect class="box" :opacity="c.b === '検査例外' || c.tx === 0 ? 0.35 : 1" x="252" y="46" width="170" height="52" rx="6" />
      <text class="t-mid" :opacity="c.b === '検査例外' || c.tx === 0 ? 0.4 : 1" x="337" y="72">記録を書く{{ n === 4 ? ' ×' : '' }}</text>
      <path class="line" :class="c.ok ? '' : 'bad'" d="M464 62 H 496 m -7 -5 l 7 5 l -7 5" />
      <text class="t-sub" x="504" y="50">終わり方</text>
      <text x="504" y="72" style="font-size: 12px">{{ c.ex }}</text>
      <rect class="box" :class="c.o === 1 ? 'bad' : c.ok ? 'good' : 'bad'" x="20" y="132" width="310" height="46" rx="6" />
      <text class="t-strong" :class="c.o === 1 ? 't-bad' : c.ok ? 't-good' : 't-bad'" x="36" y="155">残った受注 {{ c.o }} 件</text>
      <rect class="box" :class="c.a ? 'good' : ''" x="350" y="132" width="310" height="46" rx="6" />
      <text class="t-strong" :class="c.a ? 't-good' : ''" x="366" y="155">残った記録 {{ c.a }} 件</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
