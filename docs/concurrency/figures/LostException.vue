<script setup lang="ts">
// concurrency/02 全体像:請求書 6 件のうち C003 が失敗。結果は samples/concurrency/02/expected.txt
import { ref } from 'vue'

const get = ref(false)
const customers = ['C001', 'C002', 'C003', 'C004', 'C005', 'C006']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>渡した仕事の結果を</span>
      <div class="fx-seg" role="radiogroup" aria-label="結果の扱い">
        <button role="radio" :aria-checked="!get" @click="get = false">見ない</button>
        <button role="radio" :aria-checked="get" @click="get = true">get で受け取る</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" aria-label="プールに渡した 6 件の結果が、Future に入り、呼び出し側に届くまで">
      <text class="t-sub" x="16" y="18">渡した仕事</text>
      <text class="t-sub" x="250" y="18">Future の中身</text>
      <text class="t-sub" x="500" y="18">呼び出し側</text>
      <g v-for="(c, i) in customers" :key="c">
        <rect class="box" x="16" :y="32 + i * 32" width="110" height="26" rx="5" />
        <text class="t-mid t-mono" x="71" :y="45 + i * 32">{{ c }}</text>
        <path class="line" :d="`M130 ${45 + i * 32} H 242 m -7 -5 l 7 5 l -7 5`" />
        <rect class="box" :class="c === 'C003' ? 'bad' : 'good'" x="250" :y="32 + i * 32" width="150" height="26" rx="5" />
        <text class="t-mid" :class="c === 'C003' ? 't-bad' : 't-good'" x="325" :y="45 + i * 32">{{ c === 'C003' ? '例外: 締め日が未登録' : c + '.pdf' }}</text>
        <path v-if="get" class="line" :class="c === 'C003' ? 'bad' : ''" :d="`M404 ${45 + i * 32} H 492 m -7 -5 l 7 5 l -7 5`" />
      </g>
      <rect class="box" :class="get ? 'good' : 'bad'" x="500" y="32" width="164" height="186" rx="8" />
      <template v-if="get">
        <text class="t-mid" x="582" y="92">作成 5 件</text>
        <text class="t-mid t-bad" x="582" y="118">失敗 1 件(C003)</text>
        <text class="t-strong t-mid" x="582" y="152">異常終了</text>
      </template>
      <template v-else>
        <text class="t-mid" x="582" y="105">何も届かない</text>
        <text class="t-strong t-mid t-bad" x="582" y="139">正常終了</text>
      </template>
    </svg>
    <p class="fx-note">{{ get ? 'get を呼ぶと、仕事の中で起きた例外が ExecutionException に包まれて出てくる。どの得意先が失敗したかを記録できる。' : '例外は Future に入ったまま捨てられる。ログにも出ない。C003 の請求書がないことに、得意先からの電話で気づく。' }}</p>
  </div>
</template>
