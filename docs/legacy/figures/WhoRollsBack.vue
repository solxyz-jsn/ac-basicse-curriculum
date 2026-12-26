<script setup lang="ts">
// legacy/03 全体像:例外の種類と DB。結果は samples/legacy/03/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '失敗なし', ex: '最後まで進んだ', did: '確定する', db: ['受注 A1', '明細 A1'], cls: 'good', say: 'そろっている', n: '終わったところで、外側が確定する。' },
  { b: '業務の例外', ex: 'StockShortException(throws に書いた)', did: '確定する', db: ['受注 A2'], cls: 'bad', say: '明細のない受注が残った', n: '「想定した結果の 1 つ」と見なされる。取り消してほしいなら、そう伝える必要がある。' },
  { b: '想定外の例外', ex: 'IllegalStateException(RuntimeException)', did: '取り消す', db: [], cls: 'good', say: '何も残らない', n: '予想していない失敗なので、外側が、始める前に戻す。' }
]
const n = ref(1)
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
    <svg class="fx" viewBox="0 0 680 196" role="img" :aria-label="`${c.b}。外側は${c.did}。${c.say}`">
      <rect class="box dash" x="12" y="10" width="420" height="176" rx="8" />
      <text class="t-strong" x="26" y="28">外側(コンテナー)</text>
      <text class="t-sub" x="26" y="52">トランザクションを始める</text>
      <rect class="box" x="26" y="66" width="392" height="70" rx="6" />
      <text class="t-strong" x="40" y="84">save()(書いたのは、ここだけ)</text>
      <text class="t-mono t-sub" style="font-size: 12px" x="40" y="104">INSERT 受注</text>
      <text class="t-mono" :class="n === 0 ? 't-good' : 't-bad'" style="font-size: 12px" x="40" y="123">{{ n === 0 ? 'INSERT 明細 → ' : '× ' }}{{ c.ex }}</text>
      <text class="t-strong" :class="'t-' + c.cls" x="26" y="162">{{ c.did }}</text>
      <path class="line" :class="c.cls" d="M110 162 H 466 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" x="472" y="10" width="196" height="176" rx="8" />
      <text class="t-strong" x="488" y="28">DB に残ったもの</text>
      <g v-for="(r, i) in c.db" :key="r">
        <rect class="box" :class="c.cls" x="488" :y="46 + i * 36" width="164" height="30" rx="4" />
        <text class="t-mid" :class="'t-' + c.cls" x="570" :y="61 + i * 36">{{ r }}</text>
      </g>
      <text v-if="!c.db.length" class="t-mid t-sub" x="570" y="76">(なし)</text>
      <text class="t-mid t-strong" :class="'t-' + c.cls" style="font-size: 12px" x="570" y="162">{{ c.say }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
