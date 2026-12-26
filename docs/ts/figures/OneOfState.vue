<script setup lang="ts">
// ts/02 全体像:状態の持ち方と、作れる組み合わせ。3 つの印なら 2×2×2 = 8 通り
import { computed, ref } from 'vue'

const opts = ['ばらばらの印', 'どれか 1 つの形']
const n = ref(0)
const all = [0, 1, 2, 3, 4, 5, 6, 7].map((v) => ({ l: !!(v & 1), e: !!(v & 2), o: !!(v & 4) }))
const name = (s: { l: boolean; e: boolean; o: boolean }) => {
  const k = [s.l && '読み込み中', s.e && 'エラー', s.o && '一覧'].filter(Boolean)
  return k.length ? k.join('+') : '何もない'
}
const good = (s: { l: boolean; e: boolean; o: boolean }) => Number(s.l) + Number(s.e) + Number(s.o) === 1
const shown = computed(() => (n.value === 0 ? all : all.filter(good)))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>状態の持ち方</span>
      <div class="fx-seg" role="radiogroup" aria-label="状態の持ち方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" :aria-label="`作れる状態は ${shown.length} 通り。意味があるのは 3 通り`">
      <text class="t-mono" x="12" y="14">{{ n === 0 ? '{ loading: boolean; error?: …; orders?: … }' : "'loading' | 'error' + message | 'ok' + orders" }}</text>
      <g v-for="(s, i) in shown" :key="name(s)">
        <rect class="box" :class="good(s) ? 'good' : 'bad'" :x="12 + (i % 4) * 166" :y="34 + Math.floor(i / 4) * 62" width="158" height="54" rx="6" />
        <text class="t-mid" :class="good(s) ? 't-good' : 't-bad'" style="font-size: 12px" :x="91 + (i % 4) * 166" :y="52 + Math.floor(i / 4) * 62">{{ name(s) }}</text>
        <text class="t-mid t-sub" style="font-size: 12px" :x="91 + (i % 4) * 166" :y="72 + Math.floor(i / 4) * 62">{{ good(s) ? '意味がある' : 'どう見せる?' }}</text>
      </g>
      <text class="t-end t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="668" y="180">作れる状態 {{ shown.length }} 通り、意味があるのは 3 通り</text>
    </svg>
    <p class="fx-note">{{ n === 0 ? '赤い 5 つは、書き間違いで生まれる。「前のエラーを消し忘れて、一覧と両方出た」が、よくある例。' : '3 つしか作れないので、画面も 3 つ書けば終わり。消し忘れようがない。' }}</p>
  </div>
</template>
