<script setup lang="ts">
// db-design/03 全体像:2 人の同時登録。samples/db-design/03 の max.out、gap.sql、counter.out
import { computed, ref } from 'vue'

type S = { x: number, w: number, t: string, c?: string }
const ways: { b: string, a: S[], bb: S[], r: string, c: string, n: string }[] = [
  { b: '最大値 + 1', a: [{ x: 0, w: 150, t: '最大は 2 → 3' }, { x: 160, w: 120, t: '3 で登録' }, { x: 290, w: 70, t: '確定', c: 'good' }],
    bb: [{ x: 60, w: 150, t: '最大は 2 → 3' }, { x: 220, w: 140, t: '待つ', c: 'dash' }, { x: 370, w: 150, t: '3 は重複', c: 'bad' }],
    r: 'B はエラー。主キーがなければ、3 番が 2 件できる', c: 'bad', n: 'A が確定するまで、B からは 3 番が見えない。だから、同じ番号を選んでしまう。' },
  { b: 'DB に作らせる', a: [{ x: 0, w: 120, t: '3 をもらう' }, { x: 130, w: 110, t: '登録' }, { x: 250, w: 110, t: '取り消す', c: 'bad' }],
    bb: [{ x: 60, w: 120, t: '4 をもらう' }, { x: 190, w: 110, t: '登録' }, { x: 310, w: 70, t: '確定', c: 'good' }],
    r: '重ならず、待たない。A が取り消したので、3 番は欠番になる', c: 'good', n: 'A の結果を待たずに、次の番号を B に渡す。その代わり、飛ぶことがある。' },
  { b: '番号の表', a: [{ x: 0, w: 120, t: '42 を取る' }, { x: 130, w: 110, t: '登録に失敗' }, { x: 250, w: 110, t: '取り消す', c: 'bad' }],
    bb: [{ x: 60, w: 300, t: 'A が終わるまで待つ', c: 'dash' }, { x: 370, w: 120, t: '42 を取る', c: 'good' }],
    r: '重ならず、飛ばない。その代わり、1 人ずつになる', c: 'accent', n: 'A が成功するか失敗するかが決まらないと、B の番号も決まらない。' }
]
const n = ref(0)
const w = computed(() => ways[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>方式</span>
      <div class="fx-seg" role="radiogroup" aria-label="番号の付け方">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="A さんと B さんが同時に登録したときの、時間の流れと結果">
      <g v-for="(p, i) in [{ t: 'A さん', s: w.a }, { t: 'B さん', s: w.bb }]" :key="p.t">
        <text class="t-strong" x="20" :y="28 + i * 48">{{ p.t }}</text>
        <g v-for="s in p.s" :key="s.x + s.t">
          <rect class="box" :class="s.c" :x="110 + s.x" :y="10 + i * 48" :width="s.w" height="36" rx="5" />
          <text class="t-mid" :class="s.c === 'bad' ? 't-bad' : s.c === 'good' ? 't-good' : s.c === 'dash' ? 't-sub' : ''" :x="110 + s.x + s.w / 2" :y="28 + i * 48">{{ s.t }}</text>
        </g>
      </g>
      <path class="line" d="M110 106 H 655 m -8 -5 l 8 5 l -8 5" />
      <text class="t-sub" x="20" y="106">時間</text>
      <rect class="box" :class="w.c" x="20" y="124" width="640" height="36" rx="6" />
      <text class="t-strong" :class="'t-' + w.c" x="36" y="142">{{ w.r }}</text>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
