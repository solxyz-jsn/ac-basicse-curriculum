<script setup lang="ts">
// static/02 全体像:品質ゲートの条件。結果は samples/static/02/expected.txt
import { computed, ref } from 'vue'

const opts = ['全部を条件にする', '新しい所だけ']
const n = ref(0)
const rows = [
  { t: 'A 40 行を足した。テストあり', ok: true, why: '' },
  { t: 'B == で比べた所がある', ok: false, why: '新しい指摘が 1 件' },
  { t: 'D 文書だけを直した', ok: true, why: '' }
]
const pass = (r: { ok: boolean }) => n.value === 1 && r.ok
const note = computed(() =>
  n.value === 0
    ? '3 つとも、同じ理由で不合格。本当に直すべき B が、ほかと見分けられない。'
    : '不合格は B だけ。赤いときは、必ず自分の変更に理由がある。だから、見る。'
)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>合格の条件</span>
      <div class="fx-seg" role="radiogroup" aria-label="合格の条件">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="古い指摘と新しい所のうち条件にする範囲と、3 つの変更の合否">
      <rect class="box" :class="n === 0 ? 'bad' : 'dash'" x="12" y="12" width="480" height="40" rx="6" />
      <text class="t-mid" :class="n === 0 ? 't-bad' : 't-sub'" x="252" y="32">前からあるコード(指摘 3,000 件)</text>
      <rect class="box accent" x="500" y="12" width="168" height="40" rx="6" />
      <text class="t-mid t-accent" x="584" y="32">今回の変更</text>
      <path class="line" :d="n === 0 ? 'M12 62 v 6 H 668 v -6' : 'M500 62 v 6 H 668 v -6'" />
      <text class="t-sub t-mid" style="font-size: 12px" :x="n === 0 ? 340 : 584" y="80">ここを見る</text>
      <g v-for="(r, i) in rows" :key="r.t">
        <text x="12" :y="108 + i * 34">{{ r.t }}</text>
        <rect class="box" :class="pass(r) ? 'good' : 'bad'" x="300" :y="94 + i * 34" width="368" height="28" rx="4" />
        <text class="t-strong" :class="pass(r) ? 't-good' : 't-bad'" x="316" :y="108 + i * 34">{{ pass(r) ? '合格' : '不合格' }}</text>
        <text class="t-end" :class="pass(r) ? 't-good' : 't-bad'" x="654" :y="108 + i * 34">{{ n === 0 ? '古い指摘が 3,000 件ある' : r.why }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ note }}</p>
  </div>
</template>
