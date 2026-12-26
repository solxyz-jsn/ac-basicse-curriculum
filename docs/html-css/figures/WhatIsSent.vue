<script setup lang="ts">
// html-css/01:入力欄の状態によって、サーバーに送られるかどうかが変わる
// 結果は samples/html-css/01/send.html を送信した check.out の「normal=1&readonly=1&checked=1」
import { computed, ref } from 'vue'

const kinds = [
  { b: 'ふつう', code: '<input name="amount" value="1">', edit: true, sent: true, note: 'name と値の組が送られる。' },
  { b: 'readonly', code: '<input name="amount" value="1" readonly>', edit: false, sent: true, note: '書き換えられないが、送られる。ただし、ブラウザーの開発者ツールを使えば誰でも書き換えられる。' },
  { b: 'disabled', code: '<input name="amount" value="1" disabled>', edit: false, sent: false, note: '画面では readonly と似ているが、送られない。サーバーでは「項目がない」になる。' },
  { b: 'name なし', code: '<input id="amount" value="1">', edit: true, sent: false, note: 'id はあっても、name がなければ送られない。エラーも出ない。' }
]
const n = ref(2)
const k = computed(() => kinds[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>入力欄の状態</span>
      <div class="fx-seg" role="radiogroup" aria-label="入力欄の状態">
        <button v-for="(x, i) in kinds" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 130" role="img" aria-label="入力欄の状態ごとに、値を書き換えられるか、送信されるか">
      <text class="t-mono" x="20" y="14">{{ k.code }}</text>
      <rect class="box" x="20" y="34" width="250" height="84" rx="8" />
      <text class="t-sub" x="34" y="52">ブラウザー</text>
      <rect class="box" :class="k.edit ? 'accent' : ''" x="34" y="66" width="60" height="32" rx="4" />
      <text class="t-mono t-mid" x="64" y="82">1</text>
      <text x="108" y="82">{{ k.edit ? '書き換えられる' : '書き換えられない' }}</text>
      <path class="line" :class="k.sent ? 'good' : 'bad dash'" :d="k.sent ? 'M276 82 H 402 m -7 -5 l 7 5 l -7 5' : 'M276 82 H 330'" />
      <path v-if="!k.sent" class="line bad" d="M334 76 l 12 12 m 0 -12 l -12 12" />
      <rect class="box" x="410" y="34" width="250" height="84" rx="8" />
      <text class="t-sub" x="424" y="52">サーバーに届くもの</text>
      <text class="t-strong" :class="k.sent ? 't-good' : 't-bad'" x="424" y="82">{{ k.sent ? 'amount=1' : '(何も届かない)' }}</text>
    </svg>
    <p class="fx-note">{{ k.note }}</p>
  </div>
</template>
