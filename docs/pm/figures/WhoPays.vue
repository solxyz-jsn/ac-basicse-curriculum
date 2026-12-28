<script setup lang="ts">
// pm/05 全体像:samples/pm/05/expected.txt(見積もり 400、甘かった分 60、変更 36。単位は人日)
import { computed, ref } from 'vue'

const cases = [
  { b: '請負・変更を記録せず', over: 'v', chg: 'v', paid: 400, loss: 96, n: '「小さいから」と受けた 5 件の合計が、36 人日。見積もりが甘かった分と混ざり、後からは「なぜ増えたのか」を説明できない。' },
  { b: '請負・変更を合意', over: 'v', chg: 'c', paid: 436, loss: 60, n: '変更の 36 は、費用と納期を変えて受けた。残る 60 は、見積もりが甘かった分。請負では、作る側が負担する。' },
  { b: '準委任(時間で支払う)', over: 'c', chg: 'c', paid: 496, loss: 0, n: '増えた分は、顧客が支払う。だから顧客は、何に時間を使ったかを毎週知りたい。報告が、信頼のもとになる。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const w = (v: number) => v * 1.05
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>契約と、変更の扱い</span>
      <div class="fx-seg" role="radiogroup" aria-label="契約と、変更の扱い">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="かかった 496 人日を、顧客と作る側のどちらが負担するか">
      <text class="t-sub" x="16" y="20">かかった量 496 人日</text>
      <rect class="box accent" x="16" y="36" :width="w(400)" height="46" rx="4" />
      <text class="t-mid" :x="16 + w(200)" y="59">見積もり 400</text>
      <rect class="box" :class="c.over === 'c' ? 'accent' : 'bad'" :x="20 + w(400)" y="36" :width="w(60)" height="46" rx="4" />
      <text class="t-mid" :x="20 + w(430)" y="59">60</text>
      <rect class="box" :class="c.chg === 'c' ? 'accent' : 'bad'" :x="24 + w(460)" y="36" :width="w(36) + 4" height="46" rx="4" />
      <text class="t-mid" :x="26 + w(478)" y="59">36</text>
      <text class="t-sub t-mid" :x="20 + w(430)" y="98">甘かった分</text>
      <text class="t-sub" :x="24 + w(462)" y="98">変更 5 件</text>
      <rect class="box accent" x="16" y="122" width="16" height="16" rx="3" /><text x="40" y="130">顧客が支払う {{ c.paid }}</text>
      <rect class="box bad" x="220" y="122" width="16" height="16" rx="3" /><text class="t-strong" :class="c.loss ? 't-bad' : 't-good'" x="244" y="130">作る側の負担 {{ c.loss }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
