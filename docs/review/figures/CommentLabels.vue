<script setup lang="ts">
// review/02 全体像:指摘の頭の言葉と、受けた人の次の行動
import { computed, ref } from 'vue'

const labels = [
  { b: '付けない', c: 'ログに得意先名が出ていますね', who: '直すべきか、感想なのか、迷う', next: '「直したほうがよいですか?」と聞き返す', ok: 'bad', n: '書いた人は「必ず直して」のつもりかもしれない。読む人は「気づいたことを書いただけ」と受け取るかもしれない。' },
  { b: '[必須]', c: 'ログに得意先名を出さないでください。規約 5.1 です', who: '直さないと、先へ進めない', next: '直して、もう一度見てもらう', ok: 'bad2', n: '必須と書くときは、根拠も書く。根拠を示せないなら、それは提案かもしれない。' },
  { b: '[提案]', c: 'ログに操作した人も出すと、後で調べやすいです', who: '取り入れるかを、自分で決めてよい', next: '入れるか、入れない理由を一言返す', ok: 'accent', n: 'このままでも承認する、という意味になる。よりよくする話が、しやすくなる。' },
  { b: '[質問]', c: 'ログの得意先名は、何かに使いますか?', who: '理由を答えればよい', next: '答える。使わないと気づけば、消す', ok: 'good', n: '自分の理解が足りないだけかもしれないときに使う。遠回しな批判には使わない。' }
]
const n = ref(0)
const l = computed(() => labels[n.value])
const cls = computed(() => l.value.ok === 'good' ? 'good' : l.value.ok === 'accent' ? 'accent' : l.value.ok === 'bad2' ? 'accent' : 'bad')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>頭の言葉</span>
      <div class="fx-seg" role="radiogroup" aria-label="指摘の頭に付ける言葉">
        <button v-for="(x, i) in labels" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="指摘の文と、受けた人が考えること、次にすること">
      <rect class="box" :class="cls" x="20" y="10" width="640" height="46" rx="8" />
      <text class="t-strong" x="36" y="33">{{ n ? l.b + ' ' : '' }}{{ l.c }}</text>
      <path class="line" d="M170 60 V 84 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" x="20" y="90" width="300" height="64" rx="6" />
      <text class="t-sub" x="36" y="108">受けた人が考えること</text>
      <text x="36" y="134">{{ l.who }}</text>
      <path class="line" d="M324 122 H 354 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" x="360" y="90" width="300" height="64" rx="6" />
      <text class="t-sub" x="376" y="108">次にすること</text>
      <text x="376" y="134">{{ l.next }}</text>
    </svg>
    <p class="fx-note">{{ l.n }}</p>
  </div>
</template>
