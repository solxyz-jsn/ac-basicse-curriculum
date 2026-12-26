<script setup lang="ts">
// process/04 全体像:1 か月目に生まれた誤解が、いつ見つかるか(6 か月の案件を想定した例)
import { ref } from 'vue'

const agile = ref(false)
const X = (m: number) => 110 + m * 90
const wf = [
  { t: '要件定義', a: 0, b: 1 }, { t: '設計', a: 1, b: 2.5 }, { t: '製造', a: 2.5, b: 4 }, { t: 'テスト', a: 4, b: 5.3 }, { t: '受入', a: 5.3, b: 6 }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>進め方</span>
      <div class="fx-seg" role="radiogroup" aria-label="開発の進め方">
        <button role="radio" :aria-checked="!agile" @click="agile = false">ウォーターフォール</button>
        <button role="radio" :aria-checked="agile" @click="agile = true">アジャイル</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="6 か月の中で、顧客が動くものを見る時期と、誤解に気づく時期">
      <g v-for="m in 7" :key="m">
        <line class="line dash" :x1="X(m - 1)" :x2="X(m - 1)" y1="24" y2="140" />
        <text class="t-sub t-mid" :x="X(m - 1)" y="12">{{ m - 1 }} か月</text>
      </g>
      <text class="t-sub" x="20" y="51">作業</text>
      <template v-if="!agile">
        <g v-for="p in wf" :key="p.t">
          <rect class="box" :x="X(p.a) + 2" y="34" :width="(p.b - p.a) * 90 - 4" height="34" rx="4" />
          <text class="t-sub t-mid" :x="X((p.a + p.b) / 2)" y="51">{{ p.t }}</text>
        </g>
      </template>
      <template v-else>
        <g v-for="i in 12" :key="i">
          <rect class="box" :x="X((i - 1) / 2) + 2" y="34" width="41" height="34" rx="4" />
          <text class="t-sub t-mid" :x="X((i - 1) / 2) + 22" y="51">{{ i }}</text>
        </g>
      </template>
      <text class="t-sub" x="20" y="93">顧客が見る</text>
      <template v-if="!agile">
        <circle class="box good" :cx="X(5.5)" cy="93" r="7" />
      </template>
      <template v-else>
        <circle v-for="i in 12" :key="i" class="box good" :cx="X(i / 2)" cy="93" r="7" />
      </template>
      <text class="t-sub" x="20" y="125">誤解の寿命</text>
      <rect class="box bad" :x="X(0.8)" y="112" :width="agile ? X(1) - X(0.8) : X(5.5) - X(0.8)" height="26" rx="4" />
      <text class="t-sub halo" :class="agile ? 't-good' : 't-bad'" :x="agile ? X(1) + 12 : X(0.8) + 12" y="125">{{ agile ? '次に見せたときに気づく' : '受入テストまで、だれも気づかない' }}</text>
      <text class="t-strong" x="20" y="170">{{ agile ? 'やり直すのは、2 週間分' : 'やり直すのは、設計、製造、テストの全部' }}</text>
    </svg>
    <p class="fx-note">{{ agile ? 'その代わり、顧客は 2 週間ごとに時間を取って判断する。全体の終わりと費用は、最初には言い切れない。' : 'その代わり、いつ何ができるかを最初に約束できる。だから、左側の工程のレビューに力を入れる。' }}</p>
  </div>
</template>
