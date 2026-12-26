<script setup lang="ts">
// legacy/04 全体像:画面から表までの道。結果は samples/legacy/04/expected.txt と old/ のソース
import { computed, ref } from 'vue'

const tables = ['T_ORDER', 'T_STOCK', 'T_LOG']
const n = ref(1)
const screens = [['G010', '受注の一覧'], ['G020', '受注の登録'], ['G030', '在庫の一覧']]
const logics = [['OrderListLogic', 0], ['OrderEntryLogic', 1], ['UrgentMailLogic', 1], ['StockListLogic', 2]] as const
const sqls = [
  { t: 'SELORD01', l: 0, tb: 0 },
  { t: 'INSORD01', l: 1, tb: 0 },
  { t: 'UPDSTK01', l: 1, tb: 1 },
  { t: 'INSLOG01', l: 2, tb: 2, lost: true },
  { t: 'SELSTK01', l: 3, tb: 1 }
]
const LY = [26, 76, 126, 176]
const SY = [22, 62, 102, 142, 182]
const PY = [26, 101, 176]
const onSql = (s: { tb: number }) => s.tb === n.value
const onLogic = (i: number) => sqls.some((s) => onSql(s) && (s.l === i || (i === 1 && s.l === 2)))
const onScreen = (i: number) => logics.some((l, k) => l[1] === i && onLogic(k))
const hit = computed(() => screens.filter((_, i) => onScreen(i)).map((s) => s[0]).join('、'))
const notes = [
  '受注の一覧と登録の、2 つの画面。一覧は読むだけ、登録は書く。',
  '在庫の一覧だけでなく、受注の登録も在庫を減らしている。画面の名前だけで判断すると、見落とす。',
  '名前を文字のつなぎ合わせで作っているので、検索では出てこない。道具が「追えなかった」と教えた所を、人が読んで分かった。'
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>変えたい表</span>
      <div class="fx-seg" role="radiogroup" aria-label="変えたい表">
        <button v-for="(x, i) in tables" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" :aria-label="`${tables[n]} を使う画面は ${hit}`">
      <path v-for="(l, i) in logics" :key="l[0]" class="line" :class="onLogic(i) ? 'accent' : 'dash'" :d="i === 2 ? 'M250 92 V 110' : `M124 ${PY[l[1]]} L 164 ${LY[i]}`" />
      <path v-for="s in sqls" :key="s.t" class="line" :class="onSql(s) ? 'accent' : 'dash'" :d="`M336 ${LY[s.l]} L 386 ${SY[SY.length ? sqls.indexOf(s) : 0]}`" />
      <path v-for="(s, i) in sqls" :key="s.t + 't'" class="line" :class="onSql(s) ? 'accent' : 'dash'" :d="`M496 ${SY[i]} L 556 ${[36, 101, 166][s.tb]}`" />
      <g v-for="(s, i) in screens" :key="s[0]">
        <rect class="box" :class="onScreen(i) ? 'accent' : 'dash'" x="12" :y="PY[i] - 20" width="110" height="40" rx="6" />
        <text class="t-mid t-strong" :class="onScreen(i) ? 't-accent' : 't-sub'" x="67" :y="PY[i] - 7">{{ s[0] }}</text>
        <text class="t-mid t-sub" style="font-size: 12px" x="67" :y="PY[i] + 10">{{ s[1] }}</text>
      </g>
      <g v-for="(l, i) in logics" :key="l[0]">
        <rect class="box" :class="onLogic(i) ? 'accent' : 'dash'" x="166" :y="LY[i] - 16" width="168" height="32" rx="6" />
        <text class="t-mid" :class="onLogic(i) ? 't-accent' : 't-sub'" x="250" :y="LY[i]">{{ l[0] }}</text>
      </g>
      <g v-for="(s, i) in sqls" :key="s.t">
        <rect class="box" :class="onSql(s) ? 'accent' : 'dash'" x="388" :y="SY[i] - 14" width="106" height="28" rx="4" />
        <text class="t-mid t-mono" style="font-size: 12px" :class="onSql(s) ? 't-accent' : 't-sub'" x="441" :y="SY[i]">{{ s.t }}</text>
      </g>
      <g v-for="(t, i) in tables" :key="t">
        <rect class="box" :class="n === i ? 'accent' : 'dash'" x="558" :y="[36, 101, 166][i] - 18" width="110" height="36" rx="6" />
        <text class="t-mid t-mono" :class="n === i ? 't-accent' : 't-sub'" x="613" :y="[36, 101, 166][i]">{{ t }}</text>
      </g>
      <text class="t-end t-strong" x="668" y="222">試験する画面: {{ hit }}</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
