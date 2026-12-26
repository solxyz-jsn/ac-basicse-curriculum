<script setup lang="ts">
// net/04 全体像:ステータスコードを見れば、どこまで届いたかが分かる
// 応答は samples/net/04/status.sh の出力
import { computed, ref } from 'vue'

type C = 'ok' | 'nf' | 'bad' | 'none'
const c = ref<C>('ok')
const d = computed(() => ({
  ok: { path: '/orders', st: '200 OK', by: 'app が作った画面を、web が返した', web: 'good', app: 'good', note: '要求は AP サーバーまで届き、結果が戻ってきた。' },
  nf: { path: '/nothing', st: '404 Not Found', by: 'web が返した', web: 'accent', app: '', note: 'web までは正しく届いている。ネットワークの問題ではなく、URL の間違いか、配置漏れを疑う。' },
  bad: { path: '/orders', st: '502 Bad Gateway', by: 'app から返事がないので、web が返した', web: 'accent', app: 'bad', note: 'web は動いている。止まっているのは、その奥の AP サーバー。web を再起動しても直らない。' },
  none: { path: '/orders', st: 'なし(接続できない)', by: '誰も返していない', web: 'bad', app: '', note: 'ステータスコードがないのは、HTTP のやりとりが始まる前に失敗した印。名前解決、接続、FW の順に調べる(レッスン 01〜03)。' }
}[c.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>返ってきたもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="返ってきたステータス">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">200</button>
        <button role="radio" :aria-checked="c === 'nf'" @click="c = 'nf'">404</button>
        <button role="radio" :aria-checked="c === 'bad'" @click="c = 'bad'">502</button>
        <button role="radio" :aria-checked="c === 'none'" @click="c = 'none'">何も返らない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 180" role="img" aria-label="ブラウザ、Web サーバー、AP サーバーのうち、要求がどこまで届き、誰が応答を返したか">
      <rect class="box accent" x="20" y="20" width="160" height="76" rx="6" />
      <text class="t-strong t-mid" x="100" y="44">ブラウザ</text>
      <text class="t-mono t-mid" x="100" y="72">GET {{ d.path }}</text>
      <path v-if="c !== 'none'" class="line good" d="M180 48 H 258 m -8 -5 l 8 5 l -8 5 M260 72 H 182 m 8 -5 l -8 5 l 8 5" />
      <path v-else class="line bad" d="M180 58 H 220 M212 48 l 18 20 M230 48 l -18 20" />
      <rect class="box" :class="d.web" x="260" y="20" width="160" height="76" rx="6" />
      <text class="t-strong t-mid" x="340" y="44">Web サーバー</text>
      <text class="t-mono t-mid" x="340" y="72">web:80</text>
      <path v-if="c === 'ok'" class="line good" d="M420 48 H 498 m -8 -5 l 8 5 l -8 5 M500 72 H 422 m 8 -5 l -8 5 l 8 5" />
      <path v-else-if="c === 'bad'" class="line bad" d="M420 58 H 460 M452 48 l 18 20 M470 48 l -18 20" />
      <path v-else class="line dash" d="M420 58 H 500" />
      <rect class="box" :class="d.app" x="500" y="20" width="160" height="76" rx="6" />
      <text class="t-strong t-mid" x="580" y="44">AP サーバー</text>
      <text class="t-mono t-mid" x="580" y="72">app:8080</text>
      <rect class="box" :class="c === 'ok' ? 'good' : 'bad'" x="20" y="120" width="640" height="46" rx="6" />
      <text class="t-strong" :class="c === 'ok' ? 't-good' : 't-bad'" x="34" y="143">{{ d.st }}</text>
      <text class="t-end" x="646" y="143">{{ d.by }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
