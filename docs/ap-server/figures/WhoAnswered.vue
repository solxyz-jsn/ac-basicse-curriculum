<script setup lang="ts">
// ap-server/01 全体像:だれが返事をしたか。番号は samples/ap-server/01/proxy.out(nginx 1.30)
import { computed, ref } from 'vue'

const cases = [
  { b: '画像やページ', url: 'GET /', by: 0, ap: '頼まない', code: '200', bad: false, log: 'access.log', n: '決まったファイルは、Web サーバーが自分で返す。AP が止まっていても、ここは出る。' },
  { b: '注文の一覧', url: 'GET /order/list', by: 1, ap: '返事をした', code: '200', bad: false, log: 'アプリのログ', n: 'AP の返事を、Web サーバーが取り次ぐ。利用者から見ると、相手は Web サーバーだけ。' },
  { b: 'AP が遅い', url: 'GET /order/slow', by: 0, ap: 'まだ処理中', code: '504', bad: true, log: 'error.log: timed out', n: '2 秒待って、Web サーバーが諦めた。AP は、それを知らずに処理を続けている。' },
  { b: 'AP が停止', url: 'GET /order/list', by: 0, ap: '止まっている', code: '502', bad: true, log: 'error.log: refused', n: 'つながらなかった。アプリまで届いていないので、アプリのログをいくら見ても、何もない。' },
  { b: '大きすぎる', url: 'POST(1.1 MB)', by: 0, ap: '届いていない', code: '413', bad: true, log: 'error.log: too large', n: '上限の 1 MB を超えたので、AP に頼む前に断った。アプリの上限を増やしても、直らない。' }
]
const n = ref(3)
const c = computed(() => cases[n.value])
const reach = computed(() => n.value >= 1 && n.value <= 3)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="場面">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="利用者、Web サーバー、AP サーバーの間のやり取りと、返事をしたサーバー">
      <rect class="box" x="20" y="24" width="110" height="60" rx="6" />
      <text class="t-strong t-mid" x="75" y="54">利用者</text>
      <path class="line" d="M136 42 H 268 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mono t-mid" style="font-size: 12px" x="202" y="28">{{ c.url }}</text>
      <path class="line" :class="c.bad ? 'bad' : 'good'" d="M268 68 H 136 m 8 -6 l -8 6 l 8 6" />
      <text class="t-strong t-mid" :class="c.bad ? 't-bad' : 't-good'" x="202" y="86">{{ c.code }}</text>
      <rect class="box" :class="c.by === 0 ? (c.bad ? 'bad' : 'good') : ''" x="274" y="24" width="140" height="60" rx="6" />
      <text class="t-strong t-mid" x="344" y="44">Web サーバー</text>
      <text class="t-mid" :class="c.by === 0 ? (c.bad ? 't-bad' : 't-good') : 't-sub'" style="font-size: 12px" x="344" y="66">{{ c.by === 0 ? '自分で返事をした' : '取り次いだ' }}</text>
      <path v-if="reach" class="line" :class="n === 3 ? 'bad' : ''" d="M420 42 H 512 m -8 -6 l 8 6 l -8 6" />
      <path v-if="n === 1" class="line good" d="M512 68 H 420 m 8 -6 l -8 6 l 8 6" />
      <text v-if="n === 3" class="t-mid t-bad" style="font-size: 12px" x="466" y="28">つながらない</text>
      <text v-if="n === 2" class="t-mid t-sub" style="font-size: 12px" x="466" y="68">返事がない</text>
      <rect class="box" :class="c.by === 1 ? 'good' : n === 3 ? 'dash' : ''" x="518" y="24" width="142" height="60" rx="6" />
      <text class="t-strong t-mid" x="589" y="44">AP サーバー</text>
      <text class="t-mid" :class="c.by === 1 ? 't-good' : 't-sub'" style="font-size: 12px" x="589" y="66">{{ c.ap }}</text>
      <rect class="box accent" x="20" y="116" width="640" height="46" rx="6" />
      <text class="t-sub" x="36" y="139">はじめに見る所</text>
      <text class="t-strong t-accent" x="160" y="139">{{ c.by === 0 ? 'Web サーバーの ' : 'AP サーバーの ' }}{{ c.log }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
