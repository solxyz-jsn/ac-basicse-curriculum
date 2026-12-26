<script setup lang="ts">
// spring-sec/05 全体像:OIDC のログインの流れ。samples/spring-sec/05/oidc.out の 1〜7 を 5 つにまとめた
import { computed, ref } from 'vue'

const X = [100, 340, 580]
const steps = [
  { b: '1 開く', f: 0, t: 1, l: '/me を見たい', k: ['何も持っていない', 'だれか分からない', '—'], n: 'アプリは、state という合言葉を作って覚え、認証サーバーへ移るように返す。' },
  { b: '2 ログイン', f: 0, t: 2, l: 'sato / sato-pass', k: ['パスワード', 'パスワードは届かない', 'パスワードを確かめた'], n: 'ブラウザーのアドレス欄は、認証サーバーになっている。入力した文字は、アプリを通らない。' },
  { b: '3 戻る', f: 0, t: 1, l: 'code と state', k: ['引換券(code)', '引換券を受け取った', 'だれに渡したかを覚えている'], n: 'アプリは、state が自分の覚えているものと同じかを確かめる。違えば、別の人の引換券なので断る。' },
  { b: '4 引き換える', f: 1, t: 2, l: 'code + アプリの合言葉', k: ['何も知らされない', 'ID トークンを受け取った', '引換券を使用済みにした'], n: 'ここは、サーバーどうしの通信。ブラウザーを通らないので、トークンが URL や履歴に残らない。' },
  { b: '5 見える', f: 1, t: 0, l: 'sub = sato の画面', k: ['アプリのセッション', '署名を確かめた。佐藤さんだ', '—'], n: 'この後は、ふつうのログインと同じ。アプリのセッションで覚えている。' }
]
const n = ref(1)
const s = computed(() => steps[n.value])
const dir = computed(() => s.value.t > s.value.f ? 1 : -1)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>手順</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインの手順">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="ブラウザー、アプリ、認証サーバーの間のやり取りと、それぞれが知っていること">
      <g v-for="(t, i) in ['ブラウザー', 'アプリ', '認証サーバー']" :key="t">
        <rect class="box" :class="i === s.f || i === s.t ? 'accent' : ''" :x="X[i] - 80" y="8" width="160" height="40" rx="8" />
        <text class="t-strong t-mid" :x="X[i]" y="28">{{ t }}</text>
        <path class="line dash" :d="`M${X[i]} 52 V 126`" />
      </g>
      <path class="line accent" :d="`M${X[s.f] + dir * 6} 100 H ${X[s.t] - dir * 8} m ${-dir * 8} -6 l ${dir * 8} 6 l ${-dir * 8} 6`" />
      <text class="t-accent t-mid halo" :x="(X[s.f] + X[s.t]) / 2" y="80">{{ s.l }}</text>
      <g v-for="(k, i) in s.k" :key="i">
        <rect class="box" :class="n === 1 && i === 1 ? 'good' : ''" :x="X[i] - 100" y="134" width="200" height="54" rx="6" />
        <text class="t-sub t-mid" :x="X[i]" y="150" style="font-size: 12px">持っているもの、知ったこと</text>
        <text class="t-mid" :class="n === 1 && i === 1 ? 't-good' : ''" :x="X[i]" y="172" style="font-size: 13px">{{ k }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
