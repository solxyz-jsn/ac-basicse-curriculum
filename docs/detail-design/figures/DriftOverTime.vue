<script setup lang="ts">
// detail-design/03 全体像:変更のたびに設計書を直すかどうかで、後の状態がどう変わるか(例)
import { ref } from 'vue'

const sync = ref(false)
const changes = [
  { t: '製造中の相談', code: '上限 999 → 99', both: true },
  { t: '障害の対応', code: 'E006 を追加', both: false },
  { t: '小さな改修', code: 'E003 の文を変更', both: false }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変更したとき</span>
      <div class="fx-seg" role="radiogroup" aria-label="変更したときの設計書の扱い">
        <button role="radio" :aria-checked="!sync" @click="sync = false">コードだけ直す</button>
        <button role="radio" :aria-checked="sync" @click="sync = true">一緒に直す</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 212" role="img" aria-label="3 回の変更ごとの、コードと設計書の内容">
      <text class="t-sub" x="20" y="61">コード</text>
      <text class="t-sub" x="20" y="117">設計書</text>
      <g v-for="(c, i) in changes" :key="c.t">
        <text class="t-sub t-mid" :x="190 + i * 190" y="22">{{ i + 1 }}. {{ c.t }}</text>
        <rect class="box accent" :x="104 + i * 190" y="40" width="172" height="42" rx="5" />
        <text class="t-mid" :x="190 + i * 190" y="61">{{ c.code }}</text>
        <rect class="box" :class="sync ? 'good' : 'bad'" :x="104 + i * 190" y="96" width="172" height="42" rx="5" />
        <text class="t-mid" :class="sync ? 't-good' : 't-bad'" :x="190 + i * 190" y="117">{{ sync ? c.code : '前のまま' }}</text>
      </g>
      <rect class="box" :class="sync ? 'good' : 'bad'" x="20" y="158" width="640" height="44" rx="6" />
      <text class="t-strong" :class="sync ? 't-good' : 't-bad'" x="36" y="180">{{ sync ? '1 年後に来た人: 設計書を読めば、今の決まりが分かる' : '1 年後に来た人: 3 か所以外も全部疑い、コードを読むしかない' }}</text>
    </svg>
    <p class="fx-note">{{ sync ? '変更のたびに少しの手間がかかる。その手間を減らすために、元を 1 つにしたり、機械で比べたりする。' : 'ずれているのが 3 か所だと知っている人は、もういない。だから、正しい部分も信じてもらえない。' }}</p>
  </div>
</template>
