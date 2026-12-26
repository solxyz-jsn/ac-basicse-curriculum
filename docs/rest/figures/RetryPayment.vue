<script setup lang="ts">
// rest/05 全体像:返事が届かなかったときの再送。結果は samples/rest/05/retry.out
import { ref } from 'vue'

const key = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>送るとき</span>
      <div class="fx-seg" role="radiogroup" aria-label="番号を付けるかどうか">
        <button role="radio" :aria-checked="!key" @click="key = false">番号なし</button>
        <button role="radio" :aria-checked="key" @click="key = true">番号 7f3a を付ける</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="呼ぶ側とサーバーのやり取りと、登録された支払いの件数">
      <text class="t-strong t-mid" x="90" y="14">呼ぶ側</text>
      <text class="t-strong t-mid" x="440" y="14">サーバー</text>
      <path class="line dash" d="M90 26 V 184" />
      <path class="line dash" d="M440 26 V 184" />
      <path class="line" d="M94 46 H 432 m -8 -5 l 8 5 l -8 5" />
      <text class="t-mid halo" x="260" y="34">500 円を支払う{{ key ? '(7f3a)' : '' }}</text>
      <rect class="box accent" x="450" y="32" width="210" height="30" rx="5" />
      <text x="462" y="47">登録する → 支払い 1</text>
      <path class="line bad" d="M436 82 H 280" />
      <text class="t-bad t-mid" x="262" y="82">×</text>
      <text class="t-sub t-end halo" x="244" y="82">届かない</text>
      <path class="line" d="M94 122 H 432 m -8 -5 l 8 5 l -8 5" />
      <text class="t-mid halo" x="260" y="110">もう一度、500 円を支払う{{ key ? '(7f3a)' : '' }}</text>
      <rect class="box" :class="key ? 'good' : 'bad'" x="450" y="108" width="210" height="30" rx="5" />
      <text :class="key ? 't-good' : 't-bad'" x="462" y="123">{{ key ? '7f3a は、済んでいる' : '登録する → 支払い 2' }}</text>
      <path class="line" :class="key ? 'good' : ''" d="M436 162 H 98 m 8 -5 l -8 5 l 8 5" />
      <text class="t-mid halo" :class="key ? 't-good' : ''" x="260" y="150">{{ key ? '支払い 1 の結果を返す' : '支払い 2 ができた' }}</text>
      <rect class="box" :class="key ? 'good' : 'bad'" x="20" y="192" width="640" height="38" rx="6" />
      <text class="t-strong" :class="key ? 't-good' : 't-bad'" x="36" y="211">{{ key ? '支払いは 1 件、500 円' : '支払いは 2 件、1,000 円' }}</text>
    </svg>
    <p class="fx-note">{{ key ? '呼ぶ側は、届かなかった理由を考えなくてよい。届くまで、同じ番号で送ればよい。' : 'サーバーから見ると、2 回目が「やり直し」なのか「本当にもう 1 件」なのかを、区別できない。' }}</p>
  </div>
</template>
