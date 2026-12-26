<script setup lang="ts">
// spa/02 全体像:登録した後の件数。結果は samples/spa/02/check.out
import { ref } from 'vue'

const opts = ['別々に持つ', '1 つを見る']
const n = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>件数の持ち方</span>
      <div class="fx-seg" role="radiogroup" aria-label="件数の持ち方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" :aria-label="n === 0 ? '見出しは 3 件、一覧は 4 件' : '見出しも一覧も 4 件'">
      <rect class="box" :class="n ? 'good' : 'bad'" x="12" y="12" width="250" height="60" rx="6" />
      <text class="t-strong" x="28" y="42">見出し</text>
      <text class="t-end t-strong" :class="n ? 't-good' : 't-bad'" x="246" y="42">全 {{ n ? 4 : 3 }} 件</text>
      <rect class="box good" x="12" y="122" width="250" height="60" rx="6" />
      <text class="t-strong" x="28" y="152">一覧</text>
      <text class="t-end t-strong t-good" x="246" y="152">4 件</text>
      <template v-if="n === 0">
        <rect class="box bad" x="330" y="22" width="130" height="40" rx="6" />
        <text class="t-mid t-bad" x="395" y="42">件数 3(古い)</text>
        <rect class="box good" x="330" y="132" width="130" height="40" rx="6" />
        <text class="t-mid t-good" x="395" y="152">件数 4</text>
        <path class="line" d="M324 42 H 268 m 8 -6 l -8 6 l 8 6 M 324 152 H 268 m 8 -6 l -8 6 l 8 6" />
        <path class="line good" d="M532 152 H 466 m 8 -6 l -8 6 l 8 6" />
        <text class="t-mid t-bad" style="font-size: 12px" x="395" y="80">だれも直していない</text>
      </template>
      <template v-else>
        <rect class="box good" x="330" y="77" width="130" height="40" rx="6" />
        <text class="t-mid t-good t-strong" x="395" y="97">件数 4</text>
        <path class="line good" d="M326 88 L 268 52 m 10 0 l -10 0 l 5 9 M 326 106 L 268 142 m 5 -9 l -5 9 l 10 0" />
        <path class="line good" d="M532 97 H 466 m 8 -6 l -8 6 l 8 6" />
      </template>
      <rect class="box accent" x="538" :y="n ? 72 : 127" width="130" height="50" rx="6" />
      <text class="t-mid t-strong" x="603" :y="n ? 89 : 144">登録の処理</text>
      <text class="t-mid t-accent" style="font-size: 12px" x="603" :y="n ? 109 : 164">1 件足した</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '登録の処理は、一覧だけを取り直した。見出しのほうにも件数があることを、書いた人は知らなかった。' : '直す所が 1 つしかない。見る部品が増えても、登録の処理は変えなくてよい。' }}</p>
  </div>
</template>
