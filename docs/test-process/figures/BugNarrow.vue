<script setup lang="ts">
// test-process/04 全体像:条件を 1 つずつ変えた結果から、原因の範囲が狭まる。例は samples/test-process/04/ok.txt と同じ不具合
import { computed, ref } from 'vue'

const tries = [
  { t: '髙橋工業 / P001 / 数量 1', r: 'エラー', ch: '最初に見つけた' },
  { t: '髙橋工業 / P001 / 数量 5', r: 'エラー', ch: '数量を変えた' },
  { t: '髙橋工業 / P002 / 数量 1', r: 'エラー', ch: '商品を変えた' },
  { t: '高橋工業 / P001 / 数量 1', r: '登録できた', ch: '得意先を変えた' }
]
const left = [
  ['得意先', '商品', '数量', '利用者', 'ネットワーク'],
  ['得意先', '商品', '利用者', 'ネットワーク'],
  ['得意先', '利用者', 'ネットワーク'],
  ['得意先の「髙」']
]
const n = ref(0)
const all = ['得意先', '商品', '数量', '利用者', 'ネットワーク']
const on = computed(() => left[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>試した回数</span>
      <div class="fx-seg" role="radiogroup" aria-label="試した回数">
        <button v-for="i in 4" :key="i" role="radio" :aria-checked="n === i - 1" @click="n = i - 1">{{ i }} 回</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 224" role="img" aria-label="条件を変えて試した結果と、残っている原因の候補">
      <g v-for="(t, i) in tries" :key="t.t">
        <rect class="box" :class="i > n ? '' : t.r === 'エラー' ? 'bad' : 'good'" :opacity="i > n ? 0.35 : 1" x="20" :y="8 + i * 36" width="640" height="30" rx="4" />
        <text v-if="i <= n" class="t-sub" x="34" :y="23 + i * 36">{{ t.ch }}</text>
        <text v-if="i <= n" x="170" :y="23 + i * 36">{{ t.t }}</text>
        <text v-if="i <= n" class="t-strong t-end" :class="t.r === 'エラー' ? 't-bad' : 't-good'" x="646" :y="23 + i * 36">{{ t.r }}</text>
      </g>
      <text class="t-strong" x="20" y="172">原因の候補</text>
      <template v-if="n < 3">
        <g v-for="(a, i) in all" :key="a">
          <rect class="box" :class="on.includes(a) ? 'accent' : ''" :opacity="on.includes(a) ? 1 : 0.35" :x="20 + i * 129" y="184" width="122" height="32" rx="16" />
          <text class="t-mid" :opacity="on.includes(a) ? 1 : 0.35" :x="81 + i * 129" y="200">{{ a }}</text>
        </g>
      </template>
      <template v-else>
        <rect class="box accent" x="20" y="184" width="200" height="32" rx="16" />
        <text class="t-strong t-mid t-accent" x="120" y="200">{{ on[0] }}</text>
      </template>
    </svg>
    <p class="fx-note">{{ ['1 回だけでは、何が原因でもおかしくない。この状態で報告すると、直す人が同じことを一から試す。', '数量を変えても起きた。数量は関係なさそうだ。', '商品を変えても起きた。候補が 1 つ減った。', '一度に 1 つだけ変えてきたので、得意先の違いが原因だと言い切れる。ここまで 10 分もかからない。'][n] }}</p>
  </div>
</template>
