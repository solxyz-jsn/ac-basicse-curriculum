<script setup lang="ts">
// async/02 全体像:samples/async/02/expected.txt(2 番目の手順の前で落ちたとき)
import { computed, ref } from 'vue'

const ways = [
  { b: 'DB → キュー', a: '受注を確定', z: 'キューへ送る', order: true, msg: false, r: '受注はあるのに、出荷されない', ok: false, n: '利用者には「受け付けました」と出ている。倉庫は何も知らない。気づくのは、お客様からの電話。' },
  { b: 'キュー → DB', a: 'キューへ送る', z: '受注を確定', order: false, msg: true, r: '受注がないのに、出荷される', ok: false, n: '順番を逆にしても、食い違いの向きが変わるだけ。' },
  { b: '送る予定を一緒に書く', a: '受注 + 送る予定を確定', z: '別の処理が送る', order: true, msg: true, r: '両方ある(再起動の後に送られる)', ok: true, n: '予定は DB に残っているので、再起動の後に続きから送れる。送った印を付ける前に落ちると、もう一度送る。だから、受け取る側は 2 回目に備える。' }
]
const n = ref(0)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書き方</span>
      <div class="fx-seg" role="radiogroup" aria-label="DB とキューの順番">
        <button v-for="(k, i) in ways" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="2 つの手順の間で落ちたときに、DB とキューに残るもの">
      <rect class="box good" x="16" y="16" width="220" height="44" rx="6" /><text class="t-mid" x="126" y="38">1. {{ w.a }}</text>
      <path class="line" d="M242 38 H 300" />
      <rect class="box bad" x="304" y="20" width="92" height="36" rx="18" /><text class="t-mid t-bad" x="350" y="38">ここで停止</text>
      <path class="line dash" d="M400 38 H 436" />
      <rect class="box" x="444" y="16" width="220" height="44" rx="6" style="stroke-dasharray: 4 4" /><text class="t-mid t-sub" x="554" y="38">2. {{ w.z }}</text>
      <text class="t-sub" x="16" y="92">再起動の後</text>
      <rect class="box" :class="w.order ? 'good' : 'bad'" x="110" y="78" width="180" height="30" rx="5" /><text class="t-mid" x="200" y="93">DB の受注: {{ w.order ? 'ある' : 'ない' }}</text>
      <rect class="box" :class="w.msg ? 'good' : 'bad'" x="304" y="78" width="180" height="30" rx="5" /><text class="t-mid" x="394" y="93">キューの知らせ: {{ w.msg ? 'ある' : 'ない' }}</text>
      <text class="t-strong" :class="w.ok ? 't-good' : 't-bad'" x="16" y="146">{{ w.r }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
