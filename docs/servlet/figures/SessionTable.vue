<script setup lang="ts">
// servlet/02 全体像:Cookie にあるのは番号だけ。中身はサーバーのメモリーにある
// 結果は samples/servlet/02/session.out と lost.out(セッション ID は短くした例)
import { computed, ref } from 'vue'

const cases = [
  { b: '青葉さん', id: '7C1E…', row: 0, boot: false, out: '200 aoba さん', ok: true, note: 'Cookie の番号で表を引き、だれかを思い出す。HTTP は毎回が初対面なので、毎回これをする。' },
  { b: '若松さん', id: 'A93F…', row: 1, boot: false, out: '200 wakamatsu さん', ok: true, note: '番号が違えば、別の行が使われる。番号を盗まれると、その人になりすまされる。' },
  { b: 'Cookie なし', id: '(なし)', row: -1, boot: false, out: '401 ログインしていません', ok: false, note: '番号がなければ、だれだか分からない。' },
  { b: '再起動の後', id: '7C1E…', row: -1, boot: true, out: '401 ログインしていません', ok: false, note: 'ブラウザーは同じ番号を送っているのに、表のほうが消えた。「急にログアウトされた」の原因の 1 つ。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
const rows = [{ id: '7C1E…', u: 'aoba' }, { id: 'A93F…', u: 'wakamatsu' }]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>送る人</span>
      <div class="fx-seg" role="radiogroup" aria-label="リクエストを送る人と状況">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="Cookie の番号で、サーバーのセッションの表を引いた結果">
      <text class="t-strong" x="20" y="14">ブラウザー</text>
      <rect class="box" x="20" y="28" width="230" height="96" rx="8" />
      <text class="t-mono" x="36" y="54">GET /me</text>
      <text class="t-mono" :class="c.id === '(なし)' ? 't-bad' : 't-accent'" x="36" y="82">Cookie: {{ c.id === '(なし)' ? c.id : 'JSESSIONID=' }}</text>
      <text v-if="c.id !== '(なし)'" class="t-mono t-accent" x="100" y="104">{{ c.id }}</text>
      <path class="line" :class="c.ok ? 'good' : 'bad'" d="M254 76 H 334 m -7 -5 l 7 5 l -7 5" />
      <text class="t-strong" x="344" y="14">サーバーのメモリー</text>
      <rect class="box" x="344" y="28" width="316" height="96" rx="8" style="fill: none" />
      <template v-if="!c.boot">
        <g v-for="(r, i) in rows" :key="r.id">
          <rect class="box" :class="c.row === i ? 'good' : ''" x="356" :y="38 + i * 40" width="292" height="34" rx="4" />
          <text class="t-mono" x="370" :y="55 + i * 40">{{ r.id }}</text>
          <text class="t-mono" x="450" :y="55 + i * 40">user = {{ r.u }}</text>
        </g>
      </template>
      <text v-else class="t-mid t-bad" x="502" y="76">空(起動し直したので消えた)</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="20" y="144" width="640" height="40" rx="6" />
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="36" y="164">返事: {{ c.out }}</text>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
