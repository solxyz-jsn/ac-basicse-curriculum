<script setup lang="ts">
// concurrency/01 全体像:在庫 10 個に 3 個と 2 個の注文が同時に来る。結果は samples/concurrency/01/expected.txt
// 鍵なしのときに残る 7 と 8 は、どちらが後に書くかで変わる。図は 2 個の注文が後に書いた場合
import { ref } from 'vue'

const lock = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>在庫を守る鍵</span>
      <div class="fx-seg" role="radiogroup" aria-label="鍵の有無">
        <button role="radio" :aria-checked="!lock" @click="lock = false">なし</button>
        <button role="radio" :aria-checked="lock" @click="lock = true">全員が同じ鍵</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" aria-label="2 本のスレッドが在庫を読んで書くまでの時間の流れ">
      <text class="t-strong" x="16" y="42">A(3 個)</text>
      <text class="t-strong" x="16" y="162">B(2 個)</text>
      <line class="line dash" x1="110" x2="664" y1="102" y2="102" />
      <text class="t-sub" x="16" y="102">残りの数</text>
      <rect class="box" x="110" y="24" width="80" height="36" rx="6" />
      <text class="t-mid" x="150" y="42">10 を読む</text>
      <rect class="box" x="196" y="24" width="64" height="36" rx="6" />
      <text class="t-sub t-mid" x="228" y="42">確認</text>
      <rect class="box accent" x="266" y="24" width="80" height="36" rx="6" />
      <text class="t-mid" x="306" y="42">7 を書く</text>
      <template v-if="lock">
        <rect class="box" x="124" y="144" width="222" height="36" rx="6" style="stroke-dasharray: 4 4" />
        <text class="t-sub t-mid" x="235" y="162">鍵が空くのを待つ</text>
        <rect class="box" x="358" y="144" width="80" height="36" rx="6" />
        <text class="t-mid" x="398" y="162">7 を読む</text>
        <rect class="box" x="444" y="144" width="64" height="36" rx="6" />
        <text class="t-sub t-mid" x="476" y="162">確認</text>
        <rect class="box accent" x="514" y="144" width="80" height="36" rx="6" />
        <text class="t-mid" x="554" y="162">5 を書く</text>
      </template>
      <template v-else>
        <rect class="box" x="124" y="144" width="80" height="36" rx="6" />
        <text class="t-mid" x="164" y="162">10 を読む</text>
        <rect class="box" x="210" y="144" width="100" height="36" rx="6" />
        <text class="t-sub t-mid" x="260" y="162">確認</text>
        <rect class="box bad" x="358" y="144" width="80" height="36" rx="6" />
        <text class="t-mid t-bad" x="398" y="162">8 を書く</text>
      </template>
      <text class="t-strong halo" x="116" y="102">10</text>
      <path class="line" d="M306 62 V 90" />
      <text class="t-strong t-mid halo" x="306" y="102">7</text>
      <path class="line" :class="lock ? 'good' : 'bad'" :d="lock ? 'M554 142 V 114' : 'M398 142 V 114'" />
      <text class="t-strong t-mid halo" :class="lock ? 't-good' : 't-bad'" :x="lock ? 554 : 398" y="102">{{ lock ? 5 : 8 }}</text>
      <rect class="box" :class="lock ? 'good' : 'bad'" x="16" y="192" width="648" height="34" rx="6" />
      <text class="t-strong" :class="lock ? 't-good' : 't-bad'" x="32" y="209">{{ lock ? '残り 5 個。2 つの注文が、両方とも引かれた' : '残り 8 個。A が引いた 3 個が、なかったことになった' }}</text>
    </svg>
    <p class="fx-note">{{ lock ? 'B は、A が書き終わるまで読めない。読む・確かめる・書くの 3 つが、途中で割り込まれない 1 つのまとまりになる。' : 'B が読んだ 10 は、書くときにはもう古い。B は A の 7 を見ないまま、10 − 2 を書いて上書きする。どこにもエラーは出ない。' }}</p>
  </div>
</template>
