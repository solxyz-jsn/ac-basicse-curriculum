<script setup lang="ts">
// net/04:HTTP は前のやりとりを覚えていない。Cookie を毎回送ることで、同じ人だと分かる
// 応答は samples/net/04/cookie.sh の出力
import { ref } from 'vue'

const steps = [
  { b: '1. ログイン前', jar: 'なし', req: 'GET /mypage', cookie: '', res: '401 Unauthorized', set: '', ok: false, note: 'サーバーには、誰からの要求か分からない。' },
  { b: '2. ログイン', jar: 'SESSION=abc123', req: 'POST /login', cookie: '', res: '200 OK', set: 'Set-Cookie: SESSION=abc123; HttpOnly', ok: true, note: 'サーバーが番号札(Cookie)を渡し、ブラウザが保存する。' },
  { b: '3. ログイン後', jar: 'SESSION=abc123', req: 'GET /mypage', cookie: 'Cookie: SESSION=abc123', res: '200 OK', set: '', ok: true, note: 'ブラウザは、同じ相手への要求に番号札を自動で付ける。サーバーは番号を見て、佐藤さんだと分かる。番号札を盗まれると、他人が佐藤さんになりすませる。' }
]
const s = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインの場面">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="s === i" @click="s = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="ブラウザとサーバーのやりとりと、ブラウザが保存している Cookie">
      <rect class="box accent" x="20" y="14" width="160" height="132" rx="6" />
      <text class="t-strong t-mid" x="100" y="36">ブラウザ</text>
      <text class="t-sub t-mid" x="100" y="80">保存している Cookie</text>
      <text class="t-mono t-mid" x="100" y="102">{{ steps[s].jar }}</text>
      <rect class="box" x="540" y="14" width="120" height="132" rx="6" />
      <text class="t-strong t-mid" x="600" y="36">サーバー</text>
      <text class="t-mono" x="200" y="26">{{ steps[s].req }}</text>
      <text class="t-mono t-accent" x="200" y="44">{{ steps[s].cookie }}</text>
      <path class="line" d="M180 60 H 534 m -8 -5 l 8 5 l -8 5" />
      <path class="line" :class="steps[s].ok ? 'good' : 'bad'" d="M540 90 H 186 m 8 -5 l -8 5 l 8 5" />
      <text class="t-mono" :class="steps[s].ok ? 't-good' : 't-bad'" x="200" y="108">{{ steps[s].res }}</text>
      <text class="t-mono t-accent" x="200" y="126">{{ steps[s].set }}</text>
    </svg>
    <p class="fx-note">{{ steps[s].note }}</p>
  </div>
</template>
