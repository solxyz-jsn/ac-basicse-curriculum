<script setup lang="ts">
// sec/02 全体像:入力が命令になるか、値のままか。結果は samples/sec/02/sql.out と xss.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'SQL: つなぐ', i: "' OR '1'='1", pre: "customer = '", mid: "' OR '1'='1", post: "'", ok: false, r: '3 件。ほかの人の受注まで出た', n: '入力の「\'」が、文字の終わりの印になった。その後ろは、SQL の続きとして読まれる。' },
  { b: 'SQL: ? で渡す', i: "' OR '1'='1", pre: 'customer = ', mid: '?', post: '', ok: true, r: '0 件。そういう名前の得意先は、いない', n: 'SQL の形は、入力が届く前に決まっている。入力は、比べる相手の文字としてだけ使われる。' },
  { b: 'HTML: つなぐ', i: '<script>…<\/script>', pre: '<p>「', mid: '<script>…<\/script>', post: '」の検索結果</p>', ok: false, r: 'スクリプトとして動く', n: 'ブラウザーには、サイトが書いたものか、入力されたものかの区別が付かない。' },
  { b: 'HTML: 変えて出す', i: '<script>…<\/script>', pre: '<p>「', mid: '&lt;script&gt;…', post: '」の検索結果</p>', ok: true, r: '画面に、文字のまま出る', n: '「<」が、タグの始まりではなく、ただの文字になる。Thymeleaf の th:text は、これを自動で行う。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="入力の扱い方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="入力と、できあがった文、その結果">
      <text class="t-sub" x="20" y="12">利用者の入力</text>
      <rect class="box accent" x="20" y="24" width="180" height="36" rx="6" />
      <text class="t-mono t-accent t-mid" style="font-size: 13px" x="110" y="42">{{ c.i }}</text>
      <path class="line" d="M110 66 V 88 m -6 -8 l 6 8 l 6 -8" />
      <text class="t-sub" x="130" y="80">できあがった文</text>
      <rect class="box" x="20" y="94" width="640" height="36" rx="6" />
      <foreignObject x="32" y="96" width="620" height="32">
        <div class="made"><span>{{ c.pre }}</span><b :class="c.ok ? 'ok' : 'ng'">{{ c.mid }}</b><span>{{ c.post }}</span></div>
      </foreignObject>
      <text class="t-sub" x="300" y="42">{{ c.ok ? (n === 1 ? '値として、別に渡す →' : '文字を変えてから入れる') : 'そのまま、文の中に入れる' }}</text>
      <text v-if="n === 1" class="t-mono t-accent" style="font-size: 13px" x="460" y="42">1 番目の値 = ' OR '1'='1</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="20" y="144" width="640" height="36" rx="6" />
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="36" y="162">{{ c.r }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>

<style scoped>
.made { font-family: var(--vp-font-family-mono); font-size: 13px; line-height: 32px; white-space: pre; color: var(--vp-c-text-1) }
.ok { color: var(--fx-good-text) }
.ng { color: var(--fx-bad-text) }
</style>
