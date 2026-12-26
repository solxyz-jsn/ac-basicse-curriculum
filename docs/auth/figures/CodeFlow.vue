<script setup lang="ts">
// auth/02 全体像:認可コードの流れと、攻撃が止まる場所。結果は samples/auth/02/expected.txt
import { computed, ref } from 'vue'

const steps = ['ログインを頼む', '引換券を渡す', 'アプリに戻る', '引き換える']
const subs = ['合言葉の変換後を渡す', '登録した戻り先だけ', 'state を比べる', '合言葉の元を見せる']
const cases = [
  { b: '攻撃なし', at: -1, t: '', r: 'トークンを受け取る', n: '引換券はブラウザーを通るが、トークンは、アプリと認可サーバーの間だけを通る。' },
  { b: '戻り先を偽サイトに', at: 1, t: '登録のない戻り先', r: '認可サーバーが断る', n: '引換券を渡す先を、先に登録しておく。URL を書き換えても、登録にない所へは渡さない。' },
  { b: '攻撃者の引換券を踏ませる', at: 2, t: '自分が始めたものではない', r: 'アプリが断る', n: '止めないと、気づかないまま攻撃者の ID でログインし、入力したものが攻撃者のアカウントに残る。' },
  { b: '引換券を盗む', at: 3, t: '合言葉の元が違う', r: '認可サーバーが断る', n: '盗めるのは引換券だけ。合言葉の元は、はじめのアプリしか知らない。これが PKCE。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const cls = (i: number) => (c.value.at < 0 ? 'good' : i < c.value.at ? 'good' : i === c.value.at ? 'bad' : '')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>攻撃</span>
      <div class="fx-seg" role="radiogroup" aria-label="攻撃の種類">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="4 つの段階と、選んだ攻撃が止まる場所">
      <g v-for="(s, i) in steps" :key="s" :opacity="c.at >= 0 && i > c.at ? 0.4 : 1">
        <rect class="box" :class="cls(i)" :x="14 + i * 167" y="14" width="151" height="66" rx="6" />
        <text class="t-strong t-mid" :class="cls(i) ? 't-' + cls(i) : ''" :x="89 + i * 167" y="36">{{ s }}</text>
        <text class="t-sub t-mid" style="font-size: 12px" :x="89 + i * 167" y="60">{{ subs[i] }}</text>
        <path v-if="i < 3" class="line" :d="`M${167 + i * 167} 47 h 11 m -5 -4 l 5 4 l -5 4`" />
      </g>
      <text v-if="c.at >= 0" class="t-bad t-mid" :x="Math.min(580, 89 + c.at * 167)" y="98">× {{ c.t }}</text>
      <rect class="box" :class="c.at < 0 ? 'good' : 'accent'" x="14" y="118" width="652" height="40" rx="6" />
      <text class="t-strong" :class="c.at < 0 ? 't-good' : 't-accent'" x="30" y="138">{{ c.r }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
