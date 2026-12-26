<script setup lang="ts">
// ai-assist/03 全体像:入力する前の 3 つの確認。ある案件を想定した例で、答えは案件ごとに違う
import { computed, ref } from 'vue'

const gates = ['顧客との約束', '会社の決まり', 'サービスの条件']
const items = [
  { b: '文法の質問', t: '「Java の record とは何ですか」', r: ['○', '○', '○'], v: '入力してよい', ok: 'good', n: '公開されている知識の質問で、顧客のものを何も含まない。個人の契約ではなく、会社が認めた製品を使う。' },
  { b: '顧客のコード', t: '受注登録の Java のコード', r: ['?', '○', '○'], v: '止まって確かめる', ok: 'accent', n: '契約に書かれているかが分からない。「分からない」は「いいえ」と同じに扱い、リーダーに聞く。' },
  { b: '本番のログ', t: '得意先名と電話番号を含むログ', r: ['×', '×', '?'], v: '入力しない', ok: 'bad', n: '個人情報と、顧客の取引先が含まれる。例外の名前だけを使って、一般的な質問に直す。' },
  { b: '接続の設定', t: 'DB のパスワードを含む設定ファイル', r: ['×', '×', '×'], v: '入力しない', ok: 'bad', n: '鍵は、どんな条件でも入力しない。もし入力してしまったら、すぐに報告し、鍵を作り直す。' },
  { b: '架空の再現', t: '同じエラーが出る、架空の 10 行', r: ['○', '○', '○'], v: '入力してよい', ok: 'good', n: '顧客の名前も、業務の決まりも含まないように作り直した。多くの質問は、これで足りる。' }
]
const n = ref(1)
const it = computed(() => items[n.value])
const cls = (r: string) => r === '○' ? 'good' : r === '×' ? 'bad' : 'accent'
const stop = computed(() => { const i = it.value.r.findIndex(r => r !== '○'); return i < 0 ? 3 : i })
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>入力するもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="AI に入力するもの">
        <button v-for="(x, i) in items" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="選んだ情報が、3 つの確認を通れるか">
      <text x="20" y="18">{{ it.t }}</text>
      <g v-for="(g, i) in gates" :key="g">
        <path class="line" :class="i <= stop ? 'accent' : 'dash'" :d="`M${20 + i * 170} 74 H ${36 + i * 170}`" />
        <rect class="box" :class="cls(it.r[i])" :x="40 + i * 170" y="42" width="146" height="64" rx="6" />
        <text class="t-mid" :x="113 + i * 170" y="62">{{ g }}</text>
        <text class="t-strong t-mid" :class="it.r[i] === '○' ? 't-good' : it.r[i] === '×' ? 't-bad' : 't-accent'" :x="113 + i * 170" y="88">{{ it.r[i] === '?' ? '分からない' : it.r[i] }}</text>
      </g>
      <path class="line" :class="stop === 3 ? 'accent' : 'dash'" d="M530 74 H 552 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="stop === 3 ? 'good' : ''" x="558" y="42" width="102" height="64" rx="6" />
      <text class="t-mid" :class="stop === 3 ? 't-good' : 't-sub'" x="609" y="74">AI に送る</text>
      <rect class="box" :class="it.ok" x="20" y="126" width="640" height="36" rx="6" />
      <text class="t-strong" :class="it.ok === 'good' ? 't-good' : it.ok === 'bad' ? 't-bad' : 't-accent'" x="36" y="144">{{ it.v }}</text>
    </svg>
    <p class="fx-note">{{ it.n }}</p>
  </div>
</template>
