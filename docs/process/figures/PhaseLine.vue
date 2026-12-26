<script setup lang="ts">
// process/01 全体像:1 つの要望が、工程ごとにどんな言葉になるか
// 内容は samples/process/01、02 の例と同じ
import { computed, ref } from 'vue'

const phases = [
  { t: '要件定義', by: '顧客と開発', text: '一定額以上の注文は、送料を無料にしたい', sub: '少額の注文が多く、配送費が利益を圧迫しているから', next: '要件定義書' },
  { t: '基本設計', by: '開発(顧客が承認)', text: '商品合計(税抜)が 10,000 円以上なら送料 0 円、未満なら 800 円', sub: '受注登録画面の「送料」欄に出す。商品を変えるたびに計算し直す', next: '基本設計書' },
  { t: '詳細設計', by: '開発', text: 'ShippingFee.of(商品合計)。0 以下なら例外にする', sub: '境目の金額と送料は、定数にする', next: '詳細設計書' },
  { t: '製造', by: '開発', text: 'return itemsTotal >= FREE_FROM ? 0 : FEE;', sub: 'ここで新しく決めることは、ほとんどない', next: 'ソースコード' },
  { t: 'UT', by: '作った人', text: '9,999 円なら 800 円、10,000 円なら 0 円', sub: '詳細設計どおりかを、部品 1 つで確かめる', next: 'テスト結果' },
  { t: 'IT', by: '開発チーム', text: '画面で明細を足すと、送料の欄が 800 から 0 に変わる', sub: '基本設計どおりかを、つないで確かめる', next: 'テスト結果' },
  { t: 'ST', by: '開発と基盤', text: '締め日の件数を流しても、登録が遅くならない', sub: '本番に近い環境で、全体を確かめる', next: '総合テスト報告書' },
  { t: 'UAT', by: '顧客', text: '先月の注文 20 件を入力し、送料の合計が試算と合う', sub: '業務で使えるかを、使う人が確かめる', next: '受け入れの合意' },
  { t: '移行', by: '開発と顧客', text: '得意先のデータを移し、月曜の朝から新しい画面に切り替える', sub: '失敗したら元に戻す手順も、用意しておく', next: '移行の結果報告' },
  { t: '保守', by: '保守チーム', text: '「配送会社の値上げで、送料を 900 円にしたい」', sub: '新しい要望は、また要件定義から始まる', next: '次の要件' }
]
const n = ref(0)
const p = computed(() => phases[n.value])
const X = (i: number) => 20 + i * 64.5
</script>

<template>
  <div>
    <div class="fx-controls">
      <div class="fx-seg" role="radiogroup" aria-label="工程">
        <button v-for="(x, i) in phases" :key="x.t" role="radio" :aria-checked="n === i" @click="n = i">{{ x.t }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="選んだ工程で、送料の要望がどんな内容になっているか">
      <g v-for="(x, i) in phases" :key="x.t">
        <rect class="box" :class="i === n ? 'accent' : i < n ? 'good' : ''" :x="X(i)" y="10" width="58" height="30" rx="4" />
        <text class="t-sub t-mid" :x="X(i) + 29" y="25">{{ x.t }}</text>
      </g>
      <path class="line" :d="`M${X(n) + 29} 44 V 62`" />
      <rect class="box accent" x="20" y="64" width="640" height="74" rx="8" />
      <text class="t-strong" x="36" y="90">{{ p.text }}</text>
      <text class="t-sub" x="36" y="116">{{ p.sub }}</text>
      <text class="t-sub" x="20" y="164">だれが: {{ p.by }}</text>
      <text class="t-sub t-end" x="660" y="164">次に渡すもの: {{ p.next }}</text>
    </svg>
    <p class="fx-note">{{ n < 4 ? '左から右へ、あいまいさが減っていく。' : n < 8 ? '小さな部品から全体へ、確かめる範囲が広がっていく。' : '使い始めてからのほうが、長く続く。' }}</p>
  </div>
</template>
