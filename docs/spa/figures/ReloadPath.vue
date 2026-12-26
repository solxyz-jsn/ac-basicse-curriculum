<script setup lang="ts">
// spa/03 全体像:リンクと再読み込みの違い。結果は samples/spa/03/check.out
import { computed, ref } from 'vue'

const cases = [
  { b: '画面の中のリンク', ask: false, ans: '', cls: 'good', scr: '詳細が出る', n: 'JavaScript がアドレスの表示を書き換え、部品を替えるだけ。サーバーに /orders/A001 を聞いていない。' },
  { b: '再読み込み(設定なし)', ask: true, ans: '404 そんなファイルはない', cls: 'bad', scr: '404 の画面', n: 'JavaScript は、まだ動いてもいない。サーバーは、ファイルを探して、ないと答える。メールのリンクから開いたときも同じ。' },
  { b: '再読み込み(設定あり)', ask: true, ans: 'なければ index.html を返す', cls: 'good', scr: '詳細が出る', n: 'index.html が届けば、JavaScript が動き出し、アドレスを見て詳細の画面を出す。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>開き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="開き方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="ブラウザーとサーバーのやり取り">
      <rect class="box" x="12" y="10" width="250" height="166" rx="8" />
      <text class="t-strong" x="28" y="30">ブラウザー</text>
      <text class="t-mono t-sub" x="28" y="54">/orders/A001</text>
      <rect class="box" :class="c.cls === 'bad' ? 'dash' : 'good'" x="28" y="72" width="218" height="38" rx="6" />
      <text class="t-mid" :class="c.cls === 'bad' ? 't-sub' : 't-good'" x="137" y="91">{{ c.cls === 'bad' ? 'ルーターは動いていない' : 'ルーターが画面を選ぶ' }}</text>
      <rect class="box" :class="c.cls" x="28" y="124" width="218" height="38" rx="6" />
      <text class="t-mid t-strong" :class="'t-' + c.cls" x="137" y="143">{{ c.scr }}</text>
      <rect class="box" :class="c.ask ? c.cls : 'dash'" x="468" y="10" width="200" height="166" rx="8" />
      <text class="t-strong" :class="c.ask ? '' : 't-sub'" x="484" y="30">Web サーバー</text>
      <text class="t-sub" style="font-size: 12px" x="484" y="60">持っているファイル</text>
      <text class="t-mono" style="font-size: 12px" x="484" y="82">index.html</text>
      <text class="t-mono" style="font-size: 12px" x="484" y="102">assets/….js</text>
      <template v-if="c.ask">
        <path class="line" d="M268 66 H 462 m -8 -6 l 8 6 l -8 6" />
        <text class="t-mid t-sub" style="font-size: 12px" x="365" y="50">/orders/A001 をください</text>
        <path class="line" :class="c.cls" d="M462 122 H 268 m 8 -6 l -8 6 l 8 6" />
        <text class="t-mid" :class="'t-' + c.cls" style="font-size: 12px" x="365" y="142">{{ c.ans }}</text>
      </template>
      <text v-else class="t-mid t-sub" x="365" y="93">聞いていない</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
