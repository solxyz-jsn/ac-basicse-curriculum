<script setup lang="ts">
// aws/05 全体像:5 個のうち 3 個で鳴らす。数字と結果は samples/aws/05/Main.java と expected.txt(1 分に 1 個)
import { computed, ref } from 'vue'

const cases = [
  { b: '一瞬だけ', v: [30, 35, 95, 32, 30, 31], res: '鳴らない', cls: 'good', n: '1 分だけの山。起きた人が見に行っても、もう終わっている。鳴らないのが正しい。' },
  { b: '続いている', v: [30, 35, 92, 95, 96, 97], res: '鳴る', cls: 'accent', n: '超えた数字が 3 つたまると鳴る。1 分に 1 個なので、早くても 3 分はかかる。' },
  { b: '上がったり下がったり', v: [30, 92, 95, 60, 94, 96], res: '鳴る', cls: 'accent', n: '「3 個続けて」という条件だと、途中の 60% でやり直しになり、鳴らなかった。' },
  { b: 'サーバーごと停止', v: [30, 35, null, null, null, null], res: '鳴らない(データ不足)', cls: 'bad', n: 'いちばん困る障害なのに、鳴らない。データが来ないことを異常と見なす設定(breaching)にすると、鳴る。' }
] as { b: string; v: (number | null)[]; res: string; cls: string; n: string }[]
const n = ref(3)
const c = computed(() => cases[n.value])
const Y = (v: number) => 142 - v * 1.2
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>起きたこと</span>
      <div class="fx-seg" role="radiogroup" aria-label="起きたこと">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="1 分ごとの CPU の数字と、80% の線、アラームの結果">
      <g v-for="(v, i) in c.v" :key="i">
        <template v-if="v !== null">
          <rect class="box" :class="v > 80 ? 'bad' : ''" :x="60 + i * 62" :y="Y(v)" width="44" :height="142 - Y(v)" rx="3" />
          <text class="t-mid" :class="v > 80 ? 't-bad' : 't-sub'" style="font-size: 12px" :x="82 + i * 62" :y="Y(v) - 9">{{ v }}</text>
        </template>
        <text v-else class="t-mid t-sub" style="font-size: 12px" :x="82 + i * 62" y="118">なし</text>
        <text class="t-mid t-sub" style="font-size: 12px" :x="82 + i * 62" y="158">{{ i + 1 }} 分</text>
      </g>
      <path class="line" d="M50 142 H 430" />
      <path class="line bad dash" d="M50 46 H 430" />
      <text class="t-end t-bad" style="font-size: 12px" x="46" y="46">80%</text>
      <rect class="box" :class="c.cls" x="456" y="46" width="212" height="70" rx="8" />
      <text class="t-mid t-sub" x="562" y="66">アラーム</text>
      <text class="t-mid t-strong" :class="'t-' + c.cls" x="562" y="93">{{ c.res }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
