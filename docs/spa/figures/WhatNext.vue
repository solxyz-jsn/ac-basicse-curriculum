<script setup lang="ts">
// spa/04 全体像:登録の返事と画面。400 と通信できない場合の文は samples/spa/04/check.out
import { computed, ref } from 'vue'

const cases = [
  { b: '201', cls: 'good', got: '登録した受注', scr: '詳細の画面へ移る', next: '次の仕事へ', n: '移った先に、いま登録したものが見える。「登録しました」だけより、確かめやすい。' },
  { b: '400', cls: 'accent', got: 'amount: 1 以上の整数で…', scr: '金額の欄のすぐ横に出す', next: 'その場で直す', n: '画面の上にまとめて出すと、どの欄のことか探すことになる。' },
  { b: '401', cls: 'accent', got: 'ログインが切れている', scr: 'ログインの画面へ案内する', next: '入り直して、続ける', n: '昼休みの後に、必ず起きる。入力したものが残るかどうかで、利用者の印象が大きく変わる。' },
  { b: '500', cls: 'bad', got: 'サーバーで問題が起きた', scr: '上に出し、問い合わせの番号を付ける', next: '連絡する', n: '利用者が直せるものではない。だれに、何を伝えればよいかを書く。' },
  { b: '返事がない', cls: 'bad', got: '(届かない)', scr: '「登録できたか分かりません」', next: '一覧で確かめる', n: '登録できていて、返事だけが消えたのかもしれない。「失敗しました」と言い切ると、二重に登録される。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>返ってきたもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="返ってきたもの">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="返ってきたもの、画面に出すもの、利用者が次にすること">
      <g v-for="(r, i) in [['返ってきたもの', c.got], ['画面に出すもの', c.scr], ['利用者の次の一手', c.next]]" :key="r[0]">
        <rect class="box" :class="i === 0 ? '' : c.cls" x="12" :y="8 + i * 56" width="470" height="42" rx="6" />
        <text class="t-sub" x="28" :y="29 + i * 56">{{ r[0] }}</text>
        <text class="t-strong" :class="i === 0 ? '' : 't-' + c.cls" x="160" :y="29 + i * 56">{{ r[1] }}</text>
      </g>
      <rect class="box" x="502" y="8" width="166" height="154" rx="6" />
      <text class="t-mid t-sub" x="585" y="28">入力したもの</text>
      <text x="518" y="60">顧客名 港運輸</text>
      <text x="518" y="86">金額  3000</text>
      <text class="t-mid t-strong" :class="n === 0 ? 't-sub' : 't-good'" x="585" y="136">{{ n === 0 ? '役目を終えた' : '消さない' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
