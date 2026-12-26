<script setup lang="ts">
// html-css/02 全体像:5 個の検索条件を並べたとき、Flexbox は行ごと、Grid は全体で幅を決める
// 位置と幅は samples/html-css/02/check.out(本文の幅 720px)。左端は本文の端(216)を 0 にした
import { computed, ref } from 'vue'

const grid = ref(false)
const names = ['受注番号', '得意先コード', '受注日(から)', '受注日(まで)', '担当者']
const boxes = computed(() => {
  const top = [[0, 229], [245, 229], [491, 229]]
  const bottom = grid.value ? [[0, 229], [245, 229]] : [[0, 352], [368, 352]]
  return [...top.map(([x, w]) => ({ x, w, y: 40 })), ...bottom.map(([x, w]) => ({ x, w, y: 104 }))]
})
const S = 640 / 720
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>並べ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="並べ方">
        <button role="radio" :aria-checked="!grid" @click="grid = false">Flexbox</button>
        <button role="radio" :aria-checked="grid" @click="grid = true">Grid</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="5 個の検索条件を 720px の幅に並べたときの、各項目の位置と幅">
      <text class="t-mono" x="20" y="14">{{ grid ? 'grid-template-columns: repeat(auto-fill, minmax(220px, 1fr))' : 'flex-wrap: wrap と、各項目に flex: 1 1 220px' }}</text>
      <g v-for="(b, i) in boxes" :key="i">
        <rect class="box" :class="i > 2 ? (grid ? 'good' : 'bad') : ''" :x="20 + b.x * S" :y="b.y" :width="b.w * S" height="48" rx="4" />
        <text class="t-strong" :x="32 + b.x * S" :y="b.y + 17">{{ names[i] }}</text>
        <text class="t-sub" :x="32 + b.x * S" :y="b.y + 35">幅 {{ b.w }}px</text>
      </g>
      <g v-for="x in [245, 491]" :key="x">
        <line class="line dash" :class="grid ? 'good' : 'bad'" :x1="20 + x * S" :x2="20 + x * S" y1="30" y2="164" />
      </g>
      <text class="t-sub" :class="grid ? 't-good' : 't-bad'" x="20" y="178">{{ grid ? '2 行目も、1 行目と同じ線にそろう' : '2 行目の 2 つが余った幅を分け合い、1 行目の線からずれる' }}</text>
    </svg>
    <p class="fx-note">{{ grid ? 'Grid は、先に全体の列を決めてから、中身を置く。縦と横の両方をそろえたい、入力画面や一覧に向く。' : 'Flexbox は、1 行ごとに幅を分ける。ボタンの並びのように、1 列に並べて寄せるだけのものに向く。' }}</p>
  </div>
</template>
