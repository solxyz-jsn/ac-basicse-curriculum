<script setup lang="ts">
// git/01 全体像:変更は、作業フォルダ → ステージ → 手元の履歴 → 共有リポジトリの順に進む
import { ref } from 'vue'

const places = [
  { t: '作業フォルダ', d: '編集するファイル' },
  { t: 'ステージ', d: '次のコミットに入れる分' },
  { t: '手元の履歴', d: '自分の PC の中' },
  { t: '共有リポジトリ', d: '同僚から見える' }
]
const ops = [
  { cmd: '編集した', readme: 0, note: 'ファイルを保存しただけ。履歴には何も残っていない。' },
  { cmd: 'git add README.md', readme: 1, note: 'README.md だけを、次のコミットに入れると決めた。memo.txt は選んでいないので、作業フォルダに残る。' },
  { cmd: 'git commit', readme: 2, note: 'ステージにあるものだけが 1 つのコミットになった。まだ自分の PC の中なので、同僚には見えない。' },
  { cmd: 'git push', readme: 3, note: 'コミットを共有リポジトリに送った。ここで初めて同僚が取り込める。' }
]
const s = ref(1)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>どこまで進めたか</span>
      <div class="fx-seg" role="radiogroup" aria-label="実行した操作">
        <button v-for="(o, i) in ops" :key="o.cmd" role="radio" :aria-checked="s === i" @click="s = i">{{ o.cmd }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="作業フォルダ、ステージ、手元の履歴、共有リポジトリの 4 つの場所と、README.md と memo.txt の変更がどこまで進んだか">
      <g v-for="(p, i) in places" :key="p.t">
        <rect class="box" :class="i === ops[s].readme ? 'accent' : ''" :x="10 + i * 168" y="10" width="156" height="150" rx="8" />
        <text class="t-strong t-mid" :x="88 + i * 168" y="30">{{ p.t }}</text>
        <text class="t-sub t-mid" :x="88 + i * 168" y="50">{{ p.d }}</text>
        <path v-if="i > 0" class="line" :class="i <= ops[s].readme ? 'good' : 'dash'" :d="`M${-2 + i * 168} 86 h 12`" />
      </g>
      <g class="mv" :style="{ transform: `translateX(${ops[s].readme * 168}px)` }">
        <rect class="box good" x="24" y="70" width="128" height="32" rx="5" />
        <text class="t-mono t-mid" x="88" y="86">README.md</text>
      </g>
      <rect class="box" x="24" y="114" width="128" height="32" rx="5" />
      <text class="t-mono t-mid" x="88" y="130">memo.txt</text>
    </svg>
    <p class="fx-note">{{ ops[s].note }}</p>
  </div>
</template>

<style scoped>
.mv { transition: transform 0.35s }
@media (prefers-reduced-motion: reduce) { .mv { transition: none } }
</style>
