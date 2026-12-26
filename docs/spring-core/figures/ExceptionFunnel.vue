<script setup lang="ts">
// spring-core/06 全体像:例外の種類ごとの返事とログ。文は samples/spring-core/06 の errors.out と unexpected.out
import { computed, ref } from 'vue'

const cases = [
  { b: '入力の誤り', ex: 'MethodArgumentNotValidException', h: '親クラスの処理 + 項目の理由', res: '400', body: 'E001 reason: 空白は許可されていません', log: '(出さない)', cls: 'accent', n: '利用者が直して、送り直せばよい。どの項目がなぜだめかを返す。' },
  { b: '業務の断り', ex: 'OrderException', h: 'handle(OrderException)', res: '409', body: 'E005 この受注は取り消せません', log: 'INFO E005 この受注は取り消せません', cls: 'accent', n: 'システムは正常。利用者に理由を伝え、ログには件数が分かる程度に残す。' },
  { b: '予想外', ex: 'IllegalStateException', h: 'handle(Exception)', res: '500', body: 'E999 システムエラーが発生しました(問い合わせ番号)', log: 'ERROR 問い合わせ番号 … connection refused: jdbc:…', cls: 'bad', n: '利用者には番号だけ。接続先などの詳しいことは、ログだけに残す。番号が 2 つを結び付ける。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きた失敗の種類">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 222" role="img" aria-label="例外が共通の処理に届き、利用者への返事とログに分かれる様子">
      <rect class="box" x="20" y="10" width="280" height="50" rx="6" />
      <text class="t-sub" x="34" y="25">Controller や Service から</text>
      <text class="t-mono" x="34" y="45">{{ c.ex }}</text>
      <path class="line" :class="c.cls" d="M304 35 H 352 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="c.cls" x="360" y="10" width="300" height="50" rx="6" />
      <text class="t-sub" x="374" y="25">ApiExceptionHandler</text>
      <text class="t-mono" x="374" y="45">{{ c.h }}</text>
      <path class="line" d="M510 64 V 84 m -5 -7 l 5 7 l 5 -7" />
      <rect class="box" x="20" y="92" width="640" height="54" rx="6" />
      <text class="t-sub" x="34" y="107">利用者に見えるもの</text>
      <text class="t-strong" x="34" y="130">{{ c.res }}</text>
      <text x="76" y="130">{{ c.body }}</text>
      <rect class="box" x="20" y="158" width="640" height="54" rx="6" />
      <text class="t-sub" x="34" y="173">ログに残るもの(開発と運用だけが見る)</text>
      <text class="t-mono" :class="n === 2 ? 't-bad' : ''" x="34" y="196">{{ c.log }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
