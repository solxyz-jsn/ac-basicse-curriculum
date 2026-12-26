<script setup lang="ts">
// java-modern/04:case を上から順に調べ、最初に合ったものだけが動く
// 結果は samples/java-modern/04/Main.java の出力
import { computed, ref } from 'vue'

const values = [
  { b: '振込 30 万円', v: 'BankTransfer[みどり銀行, 300000]', hit: 2, r: '振込: みどり銀行', skip: '金額の条件に合わない' },
  { b: '振込 150 万円', v: 'BankTransfer[みどり銀行, 1500000]', hit: 1, r: '上長の承認が必要: みどり銀行', skip: '' },
  { b: 'カード', v: 'CreditCard[1234, 1500000]', hit: 3, r: 'カード: 末尾 1234', skip: '型が違う' },
  { b: 'null', v: 'null', hit: 0, r: '支払方法が未設定', skip: '' }
]
const n = ref(1)
const d = computed(() => values[n.value])
const cases = [
  'case null',
  'case BankTransfer(String bank, int amount) when amount >= 1_000_000',
  'case BankTransfer(String bank, int amount)',
  'case CreditCard c',
  'case Cash c'
]
const note = computed(() => [
  '2 番目の case は、型は合うが when の条件に合わないので、次へ進む。',
  '型が合い、条件も合う。ここで決まるので、すぐ下の case は調べない。',
  '型が合うのは CreditCard だけ。キャストを書かずに c として使える。',
  'case null がないと、switch に null を渡した時点で NullPointerException になる。'
][n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>渡す値</span>
      <div class="fx-seg" role="radiogroup" aria-label="switch に渡す値">
        <button v-for="(v, i) in values" :key="v.b" role="radio" :aria-checked="n === i" @click="n = i">{{ v.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 278" role="img" aria-label="渡した値が、上から何番目の case に合うか">
      <text class="t-mono" x="20" y="14">switch ({{ d.v }})</text>
      <g v-for="(k, i) in cases" :key="k" :opacity="i > d.hit ? 0.5 : 1">
        <rect class="box" :class="i === d.hit ? 'good' : ''" x="20" :y="30 + i * 40" width="520" height="32" rx="6" />
        <text class="t-mono" x="32" :y="46 + i * 40">{{ k }}</text>
        <text :class="i === d.hit ? 't-strong t-good' : 't-sub'" x="556" :y="46 + i * 40">{{ i === d.hit ? '合う' : i < d.hit ? '合わない' : '調べない' }}</text>
      </g>
      <rect class="box accent" x="20" y="236" width="640" height="34" rx="6" />
      <text class="t-strong" x="34" y="253">{{ d.r }}</text>
    </svg>
    <p class="fx-note">{{ note }}</p>
  </div>
</template>
