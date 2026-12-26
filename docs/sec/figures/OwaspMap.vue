<script setup lang="ts">
// sec/01 全体像:OWASP Top 10:2025 の 10 分類を、リクエストの道の上に置く。分類名は公式の一覧(2026-12-20 に確認)
import { computed, ref } from 'vue'

const places = [
  { b: '入口', x: 20, items: ['A07 認証の失敗', 'A02 設定の間違い'], n: 'パスワードを何回でも試せる。管理画面が、外に開いたまま。初期のパスワードが、そのまま。' },
  { b: '処理', x: 184, items: ['A01 アクセス制御の不備', 'A10 例外の扱いの誤り'], n: '番号を変えると、他人の受注が見える。確かめられないときに、許可してしまう。いちばん多いのは、ここ。' },
  { b: 'データ', x: 348, items: ['A05 インジェクション', 'A04 暗号の失敗'], n: '入力が、SQL や HTML の一部になる。守るべきものを、暗号化していないか、古い方式で守っている。' },
  { b: '部品と配布', x: 512, items: ['A03 供給網の失敗', 'A08 正しさの未確認'], n: '自分が書いていないコードのほうが、ずっと多い。更新やデータが、正しい相手から来たかを確かめる。' }
]
const n = ref(1)
const p = computed(() => places[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場所</span>
      <div class="fx-seg" role="radiogroup" aria-label="リクエストの道の場所">
        <button v-for="(x, i) in places" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" aria-label="リクエストが通る 4 つの場所と、そこで起きる脆弱性の分類">
      <rect class="box dash" x="20" y="6" width="640" height="32" rx="6" />
      <text class="t-mid" x="340" y="22">A06 安全でない設計(作る前に、決め方に穴がある)</text>
      <g v-for="(q, i) in places" :key="q.b">
        <rect class="box" :class="n === i ? 'accent' : ''" :x="q.x" y="54" width="148" height="44" rx="6" />
        <text class="t-strong t-mid" :class="n === i ? 't-accent' : ''" :x="q.x + 74" y="76">{{ q.b }}</text>
        <path v-if="i < 3" class="line" :d="`M${q.x + 151} 76 h 10 m -5 -4 l 5 4 l -5 4`" />
        <g v-for="(t, k) in q.items" :key="t">
          <rect class="box" :class="n === i ? 'bad' : ''" :x="q.x" :y="106 + k * 34" width="148" height="28" rx="4" :opacity="n === i ? 1 : 0.6" />
          <text class="t-mid" style="font-size: 12px" :class="n === i ? 't-bad' : 't-sub'" :x="q.x + 74" :y="120 + k * 34">{{ t }}</text>
        </g>
      </g>
      <rect class="box dash" x="20" y="186" width="640" height="32" rx="6" />
      <text class="t-mid" x="340" y="202">A09 記録と通知の失敗(どこで起きても、気づけない)</text>
    </svg>
    <p class="fx-note">{{ p.n }}</p>
  </div>
</template>
