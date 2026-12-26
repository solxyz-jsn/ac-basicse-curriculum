<script setup lang="ts">
// test-process/01 全体像:不具合の種類ごとに、最初に見つけられるテスト。1 つ目と 2 つ目は samples/test-process/01 の題材
import { computed, ref } from 'vue'

const bugs = [
  { b: '境目の間違い', t: '10,000 円ちょうどで、送料が無料にならない', lv: 0, n: '部品 1 つで確かめられる。ここで見つければ、直すのは数分。画面から試すと、10,000 円の明細を作るだけで手間がかかる。' },
  { b: 'つなぎ目の間違い', t: '税込の合計を、税抜のつもりで受け取っていた', lv: 1, n: 'どちらの部品も単体テストに通る。間の約束が食い違っているので、つないで初めて分かる。' },
  { b: '量の問題', t: '締め日に 200 人が使うと、登録に 30 秒かかる', lv: 2, n: '1 人で 1 件を試している限り、起きない。本番に近い件数と人数で試す。' },
  { b: '頼んだものとの違い', t: '電話を受けながら入力するには、画面の移動が多すぎる', lv: 3, n: 'どの設計書とも合っている。実際の仕事の中で使う人だけが気づける。' }
]
const levels = [
  { t: 'UT', s: '部品 1 つ' }, { t: 'IT', s: 'つないだ部品' }, { t: 'ST', s: '本番に近い全体' }, { t: 'UAT', s: '実際の業務' }
]
const n = ref(1)
const c = computed(() => bugs[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>不具合</span>
      <div class="fx-seg" role="radiogroup" aria-label="不具合の種類">
        <button v-for="(x, i) in bugs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="選んだ不具合が、4 つのテストのどこを通り抜け、どこで見つかるか">
      <rect class="box bad" x="20" y="10" width="640" height="36" rx="6" />
      <text x="36" y="28">{{ c.t }}</text>
      <g v-for="(l, i) in levels" :key="l.t">
        <path class="line" :class="i <= c.lv ? 'bad' : 'dash'" :opacity="i <= c.lv ? 1 : 0.4" :d="i === 0 ? 'M94 50 V 70 m -5 -7 l 5 7 l 5 -7' : `M${i * 164 + 6} 98 H ${i * 164 + 16} m -5 -5 l 5 5 l -5 5`" />
        <rect class="box" :class="i === c.lv ? 'good' : ''" :opacity="i > c.lv ? 0.4 : 1" :x="20 + i * 164" y="74" width="148" height="64" rx="6" />
        <text class="t-strong t-mid" :class="i === c.lv ? 't-good' : ''" :x="94 + i * 164" y="92">{{ l.t }}</text>
        <text class="t-sub t-mid" :x="94 + i * 164" y="110">{{ l.s }}</text>
        <text v-if="i <= c.lv" class="t-mid" :class="i === c.lv ? 't-good t-strong' : 't-sub'" :x="94 + i * 164" y="127">{{ i === c.lv ? '見つかる' : '通り抜ける' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
