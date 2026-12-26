<script setup lang="ts">
// aws/01 全体像:IAM の判定の順番。結果は samples/aws/01/evaluate.out
import { computed, ref } from 'vue'

const cases = [
  { b: '注文を読む', op: 's3:GetObject', to: 'order-dev/2026/12/order.csv', stop: 1, why: 'ReadWriteOrders が合う', n: '禁止はなく、許可が 1 つ見つかった。' },
  { b: '請求書を消す', op: 's3:DeleteObject', to: 'order-dev/invoice/0001.pdf', stop: 0, why: 'KeepInvoices が合う', n: '削除の許可もあるが、先に禁止を見る。管理者の許可を足しても、結果は同じ。' },
  { b: '本番を読む', op: 's3:GetObject', to: 'order-prod/2026/12/order.csv', stop: 2, why: '合うものがない', n: '「本番は見てはいけない」とは、どこにも書いていない。書いていないから、できない。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const steps = [
  { t: '1 禁止(Deny)に合うか', yes: '拒否' },
  { t: '2 許可(Allow)に合うか', yes: '許可' },
  { t: '3 どちらもない', yes: '拒否' }
]
const cls = (i: number) => (i !== c.value.stop ? (i < c.value.stop ? '' : 'dash') : i === 1 ? 'good' : 'bad')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>開発者の操作</span>
      <div class="fx-seg" role="radiogroup" aria-label="開発者の操作">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="操作を、禁止、許可、どちらもない、の順に判定する流れ">
      <rect class="box accent" x="12" y="12" width="656" height="34" rx="6" />
      <text class="t-mono" x="28" y="29">{{ c.op }}</text>
      <text class="t-mono t-end" x="652" y="29">{{ c.to }}</text>
      <g v-for="(s, i) in steps" :key="s.t">
        <rect class="box" :class="cls(i)" x="12" :y="62 + i * 48" width="240" height="36" rx="6" />
        <text :class="i > c.stop ? 't-sub' : 't-strong'" x="28" :y="80 + i * 48">{{ s.t }}</text>
        <path v-if="i < c.stop" class="line" :d="`M132 ${98 + i * 48} v 11 m -5 -6 l 5 6 l 5 -6`" />
        <text v-if="i < c.stop" class="t-sub" x="272" :y="80 + i * 48">合わない。次へ</text>
        <text v-if="i > c.stop" class="t-sub" x="272" :y="80 + i * 48">もう見ない</text>
        <template v-if="i === c.stop">
          <path class="line" :class="i === 1 ? 'good' : 'bad'" :d="`M256 ${80 + i * 48} h 22 m -8 -6 l 8 6 l -8 6`" />
          <text x="292" :y="80 + i * 48">{{ c.why }}</text>
          <rect class="box" :class="i === 1 ? 'good' : 'bad'" x="548" :y="62 + i * 48" width="120" height="36" rx="6" />
          <text class="t-mid t-strong" :class="i === 1 ? 't-good' : 't-bad'" x="608" :y="80 + i * 48">{{ s.yes }}</text>
        </template>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
