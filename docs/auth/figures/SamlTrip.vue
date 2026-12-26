<script setup lang="ts">
// auth/04 全体像:こちら(SP)から始まる SAML のやり取り。確認の結果は samples/auth/04/expected.txt
import { computed, ref } from 'vue'

const P = { br: 340, sp: 110, idp: 570 }
const steps = [
  { b: '1 開く', f: 'br', t: 'sp', m: '受注システムを開く', n: 'まだログインしていない。こちらのシステムは、IdP へ行くように返す。' },
  { b: '2 IdP へ', f: 'br', t: 'idp', m: '認証してほしい(SP の名前)', n: 'ブラウザーが、頼む内容を運ぶ。IdP にログイン済みなら、次のパスワードの入力は出ない。これが SSO。' },
  { b: '3 ログイン', f: 'br', t: 'idp', m: '社員番号とパスワード', n: 'パスワードを見るのは、顧客の IdP だけ。こちらのシステムには届かない。' },
  { b: '4 証明をもらう', f: 'idp', t: 'br', m: 'アサーション(署名付き)', n: '「佐藤さんです。受注システム宛て。9:05 まで」と書いて、署名したもの。' },
  { b: '5 届ける', f: 'br', t: 'sp', m: 'アサーションをフォームで送る', n: 'こちらは、先に受け取ってある証明書で署名を確かめ、宛先、期限、使い回しを見る。' }
] as const
const n = ref(3)
const s = computed(() => steps[n.value])
const geo = computed(() => {
  const a = P[s.value.f], b = P[s.value.t], d = Math.sign(b - a)
  return { path: `M${a + d * 6} 98 H ${b - d * 6} m ${-d * 9} -6 l ${d * 9} 6 l ${-d * 9} 6`, mid: (a + b) / 2 }
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>手順</span>
      <div class="fx-seg" role="radiogroup" aria-label="手順">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="ブラウザーをはさんだ、受注システムと顧客の IdP のやり取り">
      <g v-for="[k, t, u] in [['sp', '受注システム', 'SP(こちら)'], ['br', 'ブラウザー', '運ぶ人'], ['idp', '認証サーバー', 'IdP(顧客)']]" :key="k">
        <rect class="box" :class="s.f === k || s.t === k ? 'accent' : ''" :x="P[k as 'sp'] - 80" y="10" width="160" height="50" rx="6" />
        <text class="t-strong t-mid" :x="P[k as 'sp']" y="26">{{ t }}</text>
        <text class="t-sub t-mid" style="font-size: 12px" :x="P[k as 'sp']" y="46">{{ u }}</text>
        <path class="line dash" :d="`M${P[k as 'sp']} 64 V 124`" />
      </g>
      <path class="line accent" :d="geo.path" />
      <text class="t-accent t-mid" :x="geo.mid" y="82" style="font-size: 13px">{{ s.m }}</text>
      <rect class="box dash" x="30" y="132" width="620" height="36" rx="6" />
      <text class="t-sub t-mid" x="340" y="150">受注システムと IdP の間は、直接つながっていなくてよい。先に交換した証明書だけ</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
