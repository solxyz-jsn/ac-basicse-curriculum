<script setup lang="ts">
// test/02 解説:テストの 1 回の実行で、誰が誰を呼ぶか(準備 → 実行 → 確認)を 1 手ずつ追う
import { computed, ref } from 'vue'

const lanes = [
  { x: 90, title: 'テスト', sub: 'DunningServiceTest' },
  { x: 260, title: 'DunningService', sub: 'テスト対象(本物)' },
  { x: 430, title: 'InvoiceRepository', sub: '@Mock' },
  { x: 590, title: 'Notifier', sub: '@Mock' }
]
type Step = { from: number; to: number; label: string; dash?: boolean; phase: string; text: string }
const steps: Step[] = [
  { from: 0, to: 2, label: 'when(findOverdue(2025-04-01))', dash: true, phase: '準備',
    text: '「2025-04-01 で検索されたら INV-001 を返せ」とモックに教える。まだ何も実行されていない。' },
  { from: 0, to: 1, label: 'remindOverdue()', phase: '実行',
    text: 'テスト対象のメソッドを呼ぶ。ここからは本物の DunningService のコードが動く。' },
  { from: 1, to: 2, label: 'findOverdue(2025-04-01)', phase: '実行',
    text: 'DunningService が Clock から今日の日付を取り、リポジトリを呼ぶ。相手はモックなので DB には行かない。' },
  { from: 2, to: 1, label: '[INV-001]', dash: true, phase: '実行',
    text: '準備で教えたとおりの値が返る。引数が 2025-04-01 でなければ、Mockito が「準備と違う引数で呼ばれた」としてテストを止める。' },
  { from: 1, to: 3, label: 'send("taro@…", "請求書 INV-001 …")', phase: '実行',
    text: 'DunningService が通知を送る。相手はモックなので、メールは送られず、呼ばれたことだけが記録される。' },
  { from: 0, to: 3, label: 'verify(notifier).send(…)', dash: true, phase: '確認',
    text: '記録を調べ、期待どおりの宛先と本文で 1 回呼ばれたかを確かめる。違えばテストが失敗する。' }
]
const cur = ref(0)
const all = ref(false)
const y = (i: number) => 112 + i * 42
const state = (i: number) => (all.value || i === cur.value ? 'now' : i < cur.value ? 'past' : 'future')
const s = computed(() => steps[cur.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <div class="fx-seg">
        <button :disabled="cur === 0 && !all" @click="all = false; cur = Math.max(0, cur - 1)">前へ</button>
        <button :disabled="cur === steps.length - 1 && !all" @click="all = false; cur = Math.min(steps.length - 1, cur + 1)">次へ</button>
        <button :aria-pressed="all" @click="all = !all">すべて表示</button>
      </div>
      <span v-if="!all">{{ cur + 1 }} / {{ steps.length }}({{ s.phase }})</span>
    </div>
    <svg class="fx" viewBox="0 0 680 370" role="img" aria-label="テスト、DunningService、2 つのモックの間の呼び出し順">
      <defs>
        <marker id="sq-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <g v-for="l in lanes" :key="l.x">
        <rect class="box" :class="{ good: l.sub === '@Mock' }" :x="l.x - 75" y="16" width="150" height="50" rx="8" />
        <text class="t-strong t-mid" :x="l.x" y="34">{{ l.title }}</text>
        <text class="t-sub t-mid" :x="l.x" y="53">{{ l.sub }}</text>
        <line class="line dash" :x1="l.x" y1="66" :x2="l.x" y2="350" />
      </g>
      <g v-for="(st, i) in steps" :key="i" :class="['step', state(i)]">
        <line class="line" :class="{ dash: st.dash, accent: state(i) === 'now' }"
          :x1="lanes[st.from].x + (st.to > st.from ? 4 : -4)" :y1="y(i)"
          :x2="lanes[st.to].x + (st.to > st.from ? -6 : 6)" :y2="y(i)" marker-end="url(#sq-a)" />
        <text class="t-mono t-mid halo" :class="{ 't-accent': state(i) === 'now' }"
          :x="(lanes[st.from].x + lanes[st.to].x) / 2" :y="y(i) - 11">{{ i + 1 }}. {{ st.label }}</text>
      </g>
    </svg>
    <p v-if="!all" class="fx-note"><b>{{ s.phase }}:</b>{{ s.text }}</p>
  </div>
</template>

<style scoped>
.step { transition: opacity .2s }
.step.future { opacity: .15 }
.step.past { opacity: .55 }
button:disabled { opacity: .4; cursor: default }
</style>
