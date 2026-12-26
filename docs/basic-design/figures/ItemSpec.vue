<script setup lang="ts">
// basic-design/01:数量の欄 1 つについて決めること。内容は samples/basic-design/01/screen.txt の項目 3
import { computed, ref } from 'vue'

const qs = [
  { b: '形式と範囲', v: '1', e: '', t: '1〜999 の整数', w: '全角の「5」や「1.5」「-1」を入れた人に、何が起きるか' },
  { b: 'はじめの値', v: '1', e: '', t: '1', w: '空にすると、電話をしながらの入力で、手間が 1 回増える' },
  { b: '必須か', v: '', e: '数量を入れてください', t: '必須', w: '空のまま押したときの文と、出す場所' },
  { b: '見え方', v: '1', e: '', t: '右にそろえる。単位「個」を付ける', w: '1 ケースと 1 個を、間違えて入れないか' },
  { b: '入れる先', v: '1', e: '', t: 'order_lines.quantity', w: 'DB の列の範囲と合っているか' },
  { b: '変わる条件', v: '1', e: '', t: '出荷済の受注では、変えられない', w: '状態や、使う人によって、入力できなくなるか' }
]
const n = ref(0)
const q = computed(() => qs[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>決めること</span>
      <div class="fx-seg" role="radiogroup" aria-label="入力欄について決めること">
        <button v-for="(x, i) in qs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 120" role="img" aria-label="数量の入力欄と、選んだことについての決まり">
      <rect class="box" x="20" y="10" width="220" height="100" rx="8" />
      <text x="36" y="32">数量 <tspan :class="n === 2 ? 't-bad' : 't-sub'">{{ n === 2 ? '必須' : '*' }}</tspan></text>
      <rect class="box" :class="q.e ? 'bad' : n === 1 || n === 3 || n === 0 ? 'accent' : n === 5 ? 'dash' : ''" x="36" y="46" width="110" height="32" rx="4" />
      <text class="t-end" :class="n === 5 ? 't-sub' : ''" x="136" y="62">{{ q.v }}</text>
      <text :class="n === 3 ? 't-accent' : 't-sub'" x="156" y="62">個</text>
      <text v-if="q.e" class="t-bad" x="36" y="94">{{ q.e }}</text>
      <path class="line" d="M246 60 H 280 m -8 -6 l 8 6 l -8 6" />
      <rect class="box accent" x="290" y="10" width="370" height="44" rx="6" />
      <text class="t-accent" x="304" y="32">{{ q.t }}</text>
      <text class="t-sub" x="290" y="76">書いていないと、後で聞かれること</text>
      <text x="290" y="100" style="font-size: 13px">{{ q.w }}</text>
    </svg>
  </div>
</template>
