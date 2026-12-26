<script setup lang="ts">
// html-css/01 全体像:見た目が同じ 2 つの画面で、ブラウザーと読み上げソフトに伝わる内容が違う
// 値は samples/html-css/01/check.out(Chrome で実際に動かした結果)
import { computed, ref } from 'vue'

const semantic = ref(false)
const rows = computed(() => semantic.value
  ? [
      { q: '読み上げソフトに伝わる入力欄の名前', a: '得意先コード(必須)' },
      { q: '「得意先コード」の文字を押す', a: '入力欄に移る' },
      { q: '読み上げソフトに伝わるボタン', a: 'ボタン「登録」' },
      { q: '空のまま「登録」を押す', a: '止まり、入力を求める' }
    ]
  : [
      { q: '読み上げソフトに伝わる入力欄の名前', a: '(名前なし)' },
      { q: '「得意先コード」の文字を押す', a: '何も起きない' },
      { q: '読み上げソフトに伝わるボタン', a: '(ボタンがない)' },
      { q: '空のまま「登録」を押す', a: '空のまま送られる' }
    ])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>HTML の書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="HTML の書き方">
        <button role="radio" :aria-checked="!semantic" @click="semantic = false">div で見た目だけ</button>
        <button role="radio" :aria-checked="semantic" @click="semantic = true">label と button</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="同じ見た目の登録画面について、書き方ごとに、操作したときに起きること">
      <text class="t-sub" x="20" y="14">画面の見た目(どちらも同じ)</text>
      <rect class="box" x="20" y="28" width="190" height="196" rx="6" />
      <text class="t-strong" x="34" y="52">受注登録</text>
      <text x="34" y="84">得意先コード(必須)</text>
      <rect class="box" x="34" y="98" width="150" height="28" rx="2" style="fill: var(--vp-c-bg)" />
      <rect class="box" x="34" y="146" width="60" height="30" rx="2" />
      <text class="t-mid" x="64" y="161">登録</text>
      <text class="t-mono t-accent" x="34" y="204">{{ semantic ? '<button>登録</button>' : '<div>登録</div>' }}</text>
      <g v-for="(r, i) in rows" :key="r.q">
        <text class="t-sub" x="236" :y="36 + i * 52">{{ r.q }}</text>
        <rect class="box" :class="semantic ? 'good' : 'bad'" x="236" :y="46 + i * 52" width="424" height="28" rx="4" />
        <text class="t-strong" :class="semantic ? 't-good' : 't-bad'" x="248" :y="60 + i * 52">{{ r.a }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ semantic ? 'ブラウザーは「これは名前」「これは登録のボタン」と分かるので、必要な動きを用意してくれる。JavaScript は 1 行も書いていない。' : '人には登録画面に見える。ブラウザーには、文字と四角があるだけに見えている。' }}</p>
  </div>
</template>
