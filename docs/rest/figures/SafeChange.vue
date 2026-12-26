<script setup lang="ts">
// rest/05:返事の形の変更と、tel を読んでいる相手への影響
import { computed, ref } from 'vue'

const cs = [
  { b: '項目を足す', j: ['"name": "青葉商事"', '"tel": "03-0000-0001"', '"contacts": […]'], mark: 2, read: '"03-0000-0001"', ok: true, n: '相手は、知らない contacts を読み飛ばす。「知らない項目で落ちる」設定の相手だけは、先に直してもらう。' },
  { b: '項目を消す', j: ['"name": "青葉商事"', '"contacts": […]'], mark: 1, read: '値がない', ok: false, n: '相手の画面が空になるか、エラーになる。足してから、しばらくして消す、の 2 回に分ける。' },
  { b: '名前を変える', j: ['"name": "青葉商事"', '"phone": "03-0000-0001"'], mark: 1, read: '値がない', ok: false, n: '消すのと、足すのを、同時にしている。値が同じでも、相手には見つけられない。' },
  { b: '意味を変える', j: ['"name": "青葉商事"', '"tel": "+81-3-0000-0001"'], mark: 1, read: '"+81-3-0000-0001"', ok: false, n: '読めるので、エラーにならない。そのまま帳票に印字され、後で気づく。いちばん見つけにくい。' }
]
const n = ref(0)
const c = computed(() => cs[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変更</span>
      <div class="fx-seg" role="radiogroup" aria-label="返事への変更の種類">
        <button v-for="(x, i) in cs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 130" role="img" aria-label="変更した返事と、tel を読んでいる相手に見えるもの">
      <text class="t-sub" x="20" y="12">新しい返事</text>
      <rect class="box" x="20" y="24" width="280" height="96" rx="6" />
      <text v-for="(l, i) in c.j" :key="l" class="t-mono" :class="i === c.mark ? 't-accent' : ''" x="36" :y="44 + i * 26">{{ l }}</text>
      <path class="line" d="M306 72 H 362 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub" x="372" y="12">相手のコード: customer.tel</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="372" y="24" width="288" height="96" rx="6" />
      <text class="t-mono" :class="c.ok ? 't-good' : 't-bad'" x="388" y="54">{{ c.read }}</text>
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="388" y="90">{{ c.ok ? '今までどおり動く' : '壊れる' }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
