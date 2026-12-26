<script setup lang="ts">
// servlet/01 全体像:1 件のリクエストが、Tomcat の中をどう通るか
// 送受信の内容は samples/servlet/01/raw.out、呼ばれる順は lifecycle.out
import { computed, ref } from 'vue'

const step = ref(0)
const steps = [
  { b: '届く', on: 0, text: ['POST /orders HTTP/1.1', 'Host: localhost:8080', 'customer=aoba'], note: 'ブラウザーが送るのは、ただの文字。Tomcat がこれを読み取り、HttpServletRequest というオブジェクトにする。' },
  { b: '選ぶ', on: 1, text: ['/hello   → HelloServlet', '/orders  → OrderServlet', '(なし)   → 404'], note: 'URL と Servlet の対応表から、動かす Servlet を決める。なければ 404。このリクエストを担当するスレッドも、ここで 1 本割り当てられる。' },
  { b: '動かす', on: 2, text: ['service() が POST を見て', 'doPost(request, response)', 'を呼ぶ'], note: 'あなたが書くのはここだけ。doPost がなければ、Tomcat の側が 405 を返す。' },
  { b: '返す', on: 3, text: ['HTTP/1.1 302', 'Location: /hello?name=order', '(本文なし)'], note: 'response に書いた内容が、また文字になって送られる。スレッドは次のリクエストに使い回される。' }
]
const s = computed(() => steps[step.value])
const boxes = [
  { t: 'ブラウザー', s: '文字を送る', x: 20 },
  { t: 'Tomcat', s: '読んで、選ぶ', x: 250 },
  { t: 'OrderServlet', s: 'あなたのコード', x: 480 }
]
const active = computed(() => [[0, 1], [1], [1, 2], [0, 1]][step.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>段階</span>
      <div class="fx-seg" role="radiogroup" aria-label="リクエスト処理の段階">
        <button v-for="(x, i) in steps" :key="x.b" role="radio" :aria-checked="step === i" @click="step = i">{{ i + 1 }}. {{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="選んだ段階で、ブラウザー、Tomcat、Servlet のどこが動き、何が渡されるか">
      <g v-for="(b, i) in boxes" :key="b.t">
        <rect class="box" :class="active.includes(i) ? 'accent' : ''" :x="b.x" y="10" width="180" height="64" rx="8" />
        <text class="t-strong t-mid" :x="b.x + 90" y="32">{{ b.t }}</text>
        <text class="t-sub t-mid" :x="b.x + 90" y="54">{{ b.s }}</text>
      </g>
      <path class="line" :class="step === 0 ? 'accent' : 'dash'" d="M204 32 H 244 m -7 -5 l 7 5 l -7 5" />
      <path class="line" :class="step === 3 ? 'accent' : 'dash'" d="M246 54 H 206 m 7 -5 l -7 5 l 7 5" />
      <path class="line" :class="step === 2 ? 'accent' : 'dash'" d="M434 32 H 474 m -7 -5 l 7 5 l -7 5" />
      <path class="line" :class="step === 3 ? 'accent' : 'dash'" d="M476 54 H 436 m 7 -5 l -7 5 l 7 5" />
      <rect class="box" x="20" y="98" width="640" height="96" rx="6" />
      <text v-for="(t, i) in s.text" :key="t" class="t-mono" x="38" :y="122 + i * 24" style="white-space: pre">{{ t }}</text>
    </svg>
    <p class="fx-note">{{ s.note }}</p>
  </div>
</template>
