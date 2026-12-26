<script setup lang="ts">
// tx/03 全体像:2 人の編集。結果は samples/tx/03 の lost_update.out、optimistic.out、pessimistic.out(同じ考え方を得意先に当てはめた)
import { computed, ref } from 'vue'

type S = { x: number, w: number, t: string, c?: string }
const modes: { b: string, a: S[], bb: S[], tel: string, memo: string, c: string, r: string, n: string }[] = [
  { b: '何もしない', a: [{ x: 0, w: 90, t: '開く' }, { x: 170, w: 130, t: '電話を直す' }], bb: [{ x: 50, w: 90, t: '開く' }, { x: 340, w: 150, t: 'メモを直す', c: 'bad' }],
    tel: '0001(古い)', memo: '請求は月末', c: 'bad', r: 'A の変更が消えた。だれも気づかない', n: 'B の画面には、A が直す前の電話番号が残っていた。B はそれも一緒に保存した。' },
  { b: '楽観ロック', a: [{ x: 0, w: 90, t: '開く(版 1)' }, { x: 170, w: 150, t: '保存 → 版 2', c: 'good' }], bb: [{ x: 50, w: 90, t: '開く(版 1)' }, { x: 340, w: 190, t: '版 1 ではない → 0 件', c: 'accent' }],
    tel: '9999', memo: '(空)', c: 'good', r: 'B に「ほかの人が変更しました」と知らせる', n: '待つ人はいない。ぶつかったときだけ、後から保存した人がやり直す。' },
  { b: '悲観ロック', a: [{ x: 0, w: 110, t: '鍵をかけて開く' }, { x: 170, w: 130, t: '保存 → 外す', c: 'good' }], bb: [{ x: 120, w: 180, t: '開けずに待つ', c: 'dash' }, { x: 310, w: 80, t: '開く' }, { x: 400, w: 130, t: 'メモを直す', c: 'good' }],
    tel: '9999', memo: '請求は月末', c: 'good', r: '両方の変更が残る。B は待った', n: 'B が開いたときには、A の変更が見えている。A が席を立つと、B はずっと待つことになる。' }
]
const n = ref(0)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>方式</span>
      <div class="fx-seg" role="radiogroup" aria-label="排他の方式">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 200" role="img" aria-label="A さんと B さんの操作の時間の流れと、最後に残った電話番号とメモ">
      <g v-for="(p, i) in [{ t: 'A さん', s: m.a }, { t: 'B さん', s: m.bb }]" :key="p.t">
        <text class="t-strong" x="20" :y="28 + i * 46">{{ p.t }}</text>
        <g v-for="s in p.s" :key="s.x + s.t">
          <rect class="box" :class="s.c" :x="100 + s.x" :y="10 + i * 46" :width="s.w" height="36" rx="5" />
          <text class="t-mid" :class="s.c === 'dash' ? 't-sub' : s.c ? 't-' + s.c : ''" :x="100 + s.x + s.w / 2" :y="28 + i * 46">{{ s.t }}</text>
        </g>
      </g>
      <path class="line" d="M100 106 H 655 m -8 -5 l 8 5 l -8 5" />
      <text class="t-sub" x="20" y="106">時間</text>
      <text class="t-sub" x="20" y="132">残った値</text>
      <text :class="n === 0 ? 't-bad' : 't-good'" x="100" y="132">電話 {{ m.tel }}</text>
      <text x="260" y="132">メモ {{ m.memo }}</text>
      <rect class="box" :class="m.c" x="20" y="152" width="640" height="38" rx="6" />
      <text class="t-strong" :class="'t-' + m.c" x="36" y="171">{{ m.r }}</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
