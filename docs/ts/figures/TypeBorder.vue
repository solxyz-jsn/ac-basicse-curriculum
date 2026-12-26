<script setup lang="ts">
// ts/03 全体像:外から来た値と、入口。結果は samples/ts/03/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'as Order', gate: 'as Order', sub: '調べていない', ok: false, scr: "Cannot read properties of undefined", where: '画面で失敗', n: '入口を素通りし、金額を表示しようとした所で失敗する。エラーの文には、原因の返事が出てこない。' },
  { b: '調べてから使う', gate: 'isOrder で調べる', sub: '受注の形ではない', ok: true, scr: '「見つかりません」と出せる', where: '入口で失敗', n: '入口で止まり、届いた中身が記録に残る。画面のコードは、正しい受注だけを相手にすればよい。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>入口の書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="入口の書き方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="外から届いた返事が、入口を通って画面へ進む流れ">
      <text class="t-sub" x="12" y="14">外(型の検査は、見ていない)</text>
      <text class="t-sub" x="252" y="14">自分のコード(型の検査が見ている)</text>
      <path class="line dash" d="M236 6 V 170" />
      <rect class="box bad" x="12" y="40" width="200" height="76" rx="6" />
      <text class="t-strong" x="26" y="58">404 の返事</text>
      <text class="t-mono t-sub" style="font-size: 12px" x="26" y="80">{ title, status, code }</text>
      <text class="t-sub" style="font-size: 12px" x="26" y="100">orderNo も amount もない</text>
      <path class="line" d="M216 78 H 252 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="258" y="50" width="150" height="56" rx="6" />
      <text class="t-mid t-strong" :class="c.ok ? 't-good' : 't-bad'" x="333" y="69">{{ c.gate }}</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="333" y="90">{{ c.sub }}</text>
      <template v-if="!c.ok">
        <path class="line bad" d="M412 78 H 442 m -8 -6 l 8 6 l -8 6" />
        <text class="t-mid t-bad" style="font-size: 12px" x="427" y="60">通す</text>
      </template>
      <path v-else class="line good" d="M418 68 l 18 20 m 0 -20 l -18 20" />
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="448" y="50" width="220" height="56" rx="6" />
      <text class="t-strong" x="455" y="69">画面</text>
      <text :class="c.ok ? 't-good' : 't-bad'" style="font-size: 12px" x="455" y="90">{{ c.scr }}</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="258" y="132" width="410" height="34" rx="6" />
      <text class="t-mid t-strong" :class="c.ok ? 't-good' : 't-bad'" x="463" y="149">{{ c.where }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
