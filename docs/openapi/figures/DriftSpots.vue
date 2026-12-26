<script setup lang="ts">
// openapi/04 全体像:実際の返事と仕様書。結果は samples/openapi/04/run.out
import { computed, ref } from 'vue'

const cases = [
  { b: '検索', call: 'GET /orders', st: '200', body: [['"orderedOn": "2026/12/03"', 1], ['"amount": 80000', 0], ['"status": "HOLD"', 1]], say: ['日付は 2026-12-03 の形', '1 以上', 'RECEIVED、SHIPPED、CANCELLED のどれか'], n: '画面では「2026/12/03」と出るので、むしろ正しく見える。日付として読む相手だけが失敗する。' },
  { b: '登録', call: 'POST /orders', st: '200', body: [['ステータス 200', 1], ['"orderNo": "A005"', 0], ['"status": "RECEIVED"', 0]], say: ['登録できたら 201', '形は A と数字 3 桁', '決めた値のどれか'], n: '登録はできている。201 だけを成功と見る相手は、失敗だと思って、もう一度送る。' },
  { b: '1 件', call: 'GET /orders/A001', st: '200', body: [['"amount": 12000', 0], ['"status": "RECEIVED"', 0], ['"memo": "値引きの交渉中"', 1]], say: ['1 以上', '決めた値のどれか', '(この項目はない)'], n: 'だれも困らないので、だれも言わない。社内のメモが、相手の会社に見えている。' },
  { b: 'ない番号', call: 'GET /orders/A999', st: '404', body: [['ステータス 404', 0], ['"message": "not found"', 1], ['(code がない)', 1]], say: ['なければ 404', 'title に説明', 'code: ORDER_NOT_FOUND'], n: '番号は合っているので、試験で見落とす。相手のプログラムは、code を見て画面を出し分ける。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>呼び出し</span>
      <div class="fx-seg" role="radiogroup" aria-label="呼び出し">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 172" role="img" :aria-label="`${c.call} の実際の返事と、仕様書の約束の 3 行`">
      <text class="t-mono t-strong" x="12" y="14">{{ c.call }}</text>
      <text class="t-sub" x="12" y="42">実際の返事</text>
      <text class="t-sub" x="350" y="42">仕様書の約束</text>
      <g v-for="(r, i) in c.body" :key="i">
        <rect class="box" :class="r[1] ? 'bad' : 'good'" x="12" :y="56 + i * 38" width="318" height="32" rx="4" />
        <text class="t-mono" :class="r[1] ? 't-bad' : ''" x="26" :y="72 + i * 38">{{ r[0] }}</text>
        <rect class="box" x="350" :y="56 + i * 38" width="318" height="32" rx="4" />
        <text x="364" :y="72 + i * 38">{{ c.say[i] }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
