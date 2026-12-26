<script setup lang="ts">
// java-design/04 全体像:P003(壊れたデータ「1O」)を読んだとき。画面とログは samples/java-design/04 を 3 通りで動かした結果
import { computed, ref } from 'vue'

const ways = [
  { b: 'その場で 0 を返す', stop: 1, up: '在庫 0 個', ui: '在庫切れ', log: '(何も残らない)', c: 'bad', n: '失敗が、正しい答えに化けた。売れるはずのものが売れず、だれも壊れたことに気づかない。' },
  { b: '変えずに上へ通す', stop: 0, up: 'NumberFormatException', ui: 'その商品はありません', log: '(何も残らない)', c: 'bad', n: 'この例外は IllegalArgumentException の子。境目で「利用者の間違い」と取り違えた。' },
  { b: '言葉を足して投げ直す', stop: 2, up: 'StockException + 元の原因', ui: '今は調べられません', log: '商品 P003 / For input string: "1O"', c: 'good', n: '利用者には、できることだけを伝える。調べる人には、どの商品の、何が悪いかが届く。' }
]
const n = ref(2)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>在庫を調べる所で</span>
      <div class="fx-seg" role="radiogroup" aria-label="例外の扱い方">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 184" role="img" aria-label="ファイルの読み取りの失敗が、在庫の処理と境目を通って、画面とログに届くまで">
      <rect class="box bad" x="20" y="26" width="130" height="50" rx="6" />
      <text class="t-strong t-mid" x="85" y="42">ファイル</text>
      <text class="t-mono t-mid t-bad" style="font-size: 13px" x="85" y="62">"1O"</text>
      <path class="line bad" d="M156 51 H 190 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="n === 0 ? 'bad' : n === 2 ? 'accent' : ''" x="196" y="26" width="130" height="50" rx="6" />
      <text class="t-strong t-mid" x="261" y="42">在庫を調べる</text>
      <text class="t-mid" style="font-size: 12px" :class="n === 0 ? 't-bad' : n === 2 ? 't-accent' : 't-sub'" x="261" y="62">{{ ['捕まえて終わり', '何もしない', '足して投げ直す'][n] }}</text>
      <path class="line" :class="w.c === 'good' ? 'accent' : 'bad'" d="M332 51 H 520 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" style="font-size: 12px" :class="w.c === 'good' ? 't-accent' : 't-bad'" x="426" y="34">{{ w.up }}</text>
      <rect class="box" x="530" y="26" width="130" height="50" rx="6" />
      <text class="t-strong t-mid" x="595" y="42">境目</text>
      <text class="t-sub t-mid" style="font-size: 12px" x="595" y="62">1 回だけ捕まえる</text>
      <text class="t-sub" x="20" y="118">利用者に届く</text>
      <rect class="box" :class="w.c" x="130" y="100" width="530" height="34" rx="6" />
      <text :class="'t-' + w.c" x="146" y="117">{{ w.ui }}</text>
      <text class="t-sub" x="20" y="160">ログに残る</text>
      <rect class="box" :class="w.c" x="130" y="142" width="530" height="34" rx="6" />
      <text :class="'t-' + w.c" x="146" y="159">{{ w.log }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
