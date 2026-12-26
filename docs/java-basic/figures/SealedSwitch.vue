<script setup lang="ts">
// java-basic/01:支払方法に PayLater を足したとき、sealed + switch 式はコンパイルエラーで知らせ、instanceof + else は黙って空文字を返す
import { computed, ref } from 'vue'

const added = ref(false)
const kinds = computed(() => added.value
  ? ['CreditCard', 'BankTransfer', 'ConvenienceStore', 'PayLater']
  : ['CreditCard', 'BankTransfer', 'ConvenienceStore'])
// 左:sealed + switch 式。case がない種類があるとコンパイルエラー
const sw = (k: string) => k === 'PayLater' ? { ok: false, text: 'case がない → コンパイルエラー' } : { ok: true, text: `case ${k}` }
// 右:よくある間違いの instanceof の連鎖。CreditCard と BankTransfer だけ判定し、残りは else で ""
const ifs = (k: string) => k === 'CreditCard' || k === 'BankTransfer'
  ? { ok: true, text: `instanceof ${k}` }
  : { ok: false, text: 'else → ""(案内なしで送られる)' }
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>支払方法の種類</span>
      <div class="fx-seg" role="radiogroup" aria-label="支払方法の種類">
        <button role="radio" :aria-checked="!added" @click="added = false">3 種類</button>
        <button role="radio" :aria-checked="added" @click="added = true">PayLater を追加</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="支払方法の各種類が、switch 式と instanceof の連鎖でそれぞれどう処理されるか">
      <text class="t-strong" x="140" y="18">sealed + switch 式</text>
      <text class="t-strong" x="420" y="18">instanceof + else</text>
      <g v-for="(k, i) in kinds" :key="k">
        <text class="t-mono" x="20" :y="52 + i * 44">{{ k }}</text>
        <rect class="box" :class="sw(k).ok ? 'good' : 'bad'" x="140" :y="36 + i * 44" width="260" height="32" rx="6" />
        <text :class="sw(k).ok ? 't-mono' : 't-bad'" x="152" :y="52 + i * 44">{{ sw(k).text }}</text>
        <rect class="box" :class="ifs(k).ok ? 'good' : 'bad'" x="420" :y="36 + i * 44" width="240" height="32" rx="6" />
        <text :class="ifs(k).ok ? 't-mono' : 't-bad'" x="432" :y="52 + i * 44">{{ ifs(k).text }}</text>
      </g>
      <text class="t-sub" x="140" y="232">{{ added ? 'javac が止める。直す場所がエラーで分かる' : '全種類に case がある。default は不要' }}</text>
      <text class="t-sub" x="420" y="232">{{ added ? 'コンパイルは通り、本番で初めて気づく' : 'コンビニ払いはすでに else に落ちている' }}</text>
    </svg>
    <p class="fx-note">
      sealed interface で種類を閉じると、switch 式は「すべての種類を処理しているか」をコンパイラが検査する。
      else に頼る書き方では、増えた種類はエラーにならずに else に落ちる。
    </p>
  </div>
</template>
