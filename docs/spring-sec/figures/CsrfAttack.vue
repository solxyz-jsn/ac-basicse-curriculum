<script setup lang="ts">
// spring-sec/03 全体像:罠のページからの POST。対策あり/なしとも、Chrome で samples/spring-sec/03/evil.html を開いて確かめた
import { ref } from 'vue'

const guard = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>CSRF の対策</span>
      <div class="fx-seg" role="radiogroup" aria-label="CSRF の対策の有無">
        <button role="radio" :aria-checked="!guard" @click="guard = false">外した</button>
        <button role="radio" :aria-checked="guard" @click="guard = true">有効(はじめの設定)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 240" role="img" aria-label="佐藤さんのブラウザーの 2 つのタブから、社内システムに送られるもの">
      <rect class="box" x="20" y="10" width="300" height="172" rx="8" />
      <text class="t-strong" x="34" y="28">佐藤さんのブラウザー</text>
      <rect class="box good" x="34" y="44" width="272" height="56" rx="6" />
      <text class="t-good" x="48" y="62">タブ 1: 社内システムの画面</text>
      <text class="t-sub" x="48" y="84">{{ guard ? 'トークン TOKEN-1 が入っている' : '自分で、連絡先を変える' }}</text>
      <rect class="box bad" x="34" y="112" width="272" height="56" rx="6" />
      <text class="t-bad" x="48" y="130">タブ 2: 罠のページ(開いただけ)</text>
      <text class="t-sub" x="48" y="152">タブ 1 の中身は、読めない</text>
      <rect class="box" x="500" y="10" width="160" height="172" rx="8" />
      <text class="t-strong t-mid" x="580" y="28">社内システム</text>
      <path class="line good" d="M310 72 H 494 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-mid halo" x="402" y="60">クッキー{{ guard ? ' + TOKEN-1' : '' }}</text>
      <text class="t-good t-mid" x="580" y="72">受け付ける</text>
      <path class="line bad" d="M310 140 H 494 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-mid halo" x="402" y="128">クッキー(自動で付く)</text>
      <text class="t-mid" :class="guard ? 't-good' : 't-bad'" x="580" y="140">{{ guard ? '断る(403)' : '受け付ける' }}</text>
      <rect class="box" :class="guard ? 'good' : 'bad'" x="20" y="194" width="640" height="40" rx="6" />
      <text class="t-strong" :class="guard ? 't-good' : 't-bad'" x="36" y="214">{{ guard ? '連絡先は変わらない。トークンがないので、罠のページからだと分かる' : '連絡先が、evil@example.com に変わった' }}</text>
    </svg>
    <p class="fx-note">{{ guard ? '罠のページは、送らせることはできても、佐藤さんの画面を読むことはできない。だから、トークンを知りようがない。' : 'サーバーに届いた 2 つは、まったく同じ形をしている。クッキーも本物なので、区別できない。' }}</p>
  </div>
</template>
