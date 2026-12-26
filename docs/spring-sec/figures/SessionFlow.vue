<script setup lang="ts">
// spring-sec/01 全体像:セッションの番号の変化。samples/spring-sec/01 の login.out と logout.out
import { computed, ref } from 'vue'

const steps = [
  { b: 'はじめて開く', br: 'ID-1', sv: [{ id: 'ID-1', t: 'だれか分からない', c: '' }], r: '/orders は見られない。ログインの画面へ', c: 'accent', n: '行きたかった場所(/orders)を、ID-1 のセッションに覚えておく。' },
  { b: 'ログインした', br: 'ID-2', sv: [{ id: 'ID-1', t: '無効になった', c: 'dash' }, { id: 'ID-2', t: '佐藤、担当者', c: 'good' }], r: 'sato さんの受注の一覧', c: 'good', n: '番号が新しくなった。ログインの前の ID-1 を知っている人がいても、もう使えない。' },
  { b: '番号を盗まれた', br: 'ID-2(別の人)', sv: [{ id: 'ID-2', t: '佐藤、担当者', c: 'bad' }], r: '別の人に、佐藤さんの受注が見える', c: 'bad', n: 'サーバーは、番号しか見ていない。だから、番号を盗まれないように、クッキーに印を付ける。' },
  { b: 'ログアウトした', br: 'ID-2(控えていた)', sv: [{ id: 'ID-2', t: '無効になった', c: 'dash' }], r: 'ログインの画面へ', c: 'good', n: 'サーバーの側で無効にしたので、番号を控えていた人も入れない。' }
]
const n = ref(0)
const s = computed(() => steps[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインからログアウトまでの場面">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="ブラウザーが持つ番号と、サーバーのセッションの中身、返ってくる画面">
      <text class="t-strong" x="20" y="14">ブラウザー</text>
      <rect class="box" x="20" y="28" width="200" height="104" rx="8" />
      <text class="t-sub" x="36" y="50">クッキー JSESSIONID</text>
      <rect class="box accent" x="36" y="66" width="168" height="38" rx="6" />
      <text class="t-mono t-mid t-accent" x="120" y="85">{{ s.br }}</text>
      <path class="line" d="M226 80 H 318 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-mid" x="272" y="64">番号だけを送る</text>
      <text class="t-strong" x="330" y="14">サーバーのセッション</text>
      <rect class="box" x="330" y="28" width="330" height="104" rx="8" />
      <g v-for="(v, i) in s.sv" :key="v.id + i">
        <rect class="box" :class="v.c" x="346" :y="40 + i * 44" width="298" height="36" rx="6" />
        <text class="t-mono" :class="v.c === 'dash' ? 't-sub' : ''" x="360" :y="58 + i * 44">{{ v.id }}</text>
        <text :class="v.c === 'dash' ? 't-sub' : v.c ? 't-' + v.c : ''" x="430" :y="58 + i * 44">{{ v.t }}</text>
      </g>
      <rect class="box" :class="s.c" x="20" y="154" width="640" height="42" rx="6" />
      <text class="t-sub" x="36" y="175">返ってくる画面</text>
      <text class="t-strong" :class="'t-' + s.c" x="150" y="175">{{ s.r }}</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
