<script setup lang="ts">
// html-css/03:viewport の指定がないと、スマートフォンは幅 980 の画面として配置し、縮めて見せる
// 値は samples/html-css/03/check.out
import { ref } from 'vue'

const has = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>viewport の指定</span>
      <div class="fx-seg" role="radiogroup" aria-label="viewport の指定">
        <button role="radio" :aria-checked="!has" @click="has = false">なし</button>
        <button role="radio" :aria-checked="has" @click="has = true">width=device-width</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 214" role="img" aria-label="幅 375 のスマートフォンで、配置に使われる幅と、画面に表示される大きさ">
      <text class="t-sub" x="20" y="12">配置に使う幅</text>
      <rect class="box" :class="has ? 'good' : 'bad'" x="20" y="26" :width="has ? 144 : 376" height="176" rx="6" />
      <text class="t-strong" :class="has ? 't-good' : 't-bad'" x="34" y="46">{{ has ? '375' : '980' }}</text>
      <text class="t-sub" x="34" y="70">{{ has ? '1 列、カード' : '検索条件 3 列、一覧は表' }}</text>
      <path class="line" :d="has ? 'M176 114 H 476 m -7 -5 l 7 5 l -7 5' : 'M404 114 H 476 m -7 -5 l 7 5 l -7 5'" />
      <text class="t-sub t-mid halo" x="440" y="96">{{ has ? 'そのまま' : '約 0.38 倍' }}</text>
      <text class="t-sub" x="490" y="12">スマートフォンの画面(375)</text>
      <rect class="box accent" x="490" y="26" width="144" height="176" rx="10" />
      <text v-if="has" x="504" y="50" style="font-size: 16px">受注番号</text>
      <text v-else x="504" y="50" style="font-size: 6px">受注番号</text>
      <text class="t-sub" x="504" y="78">{{ has ? '16px のまま' : '16px が約 6px に' }}</text>
    </svg>
    <p class="fx-note">{{ has ? '画面の幅に合わせて配置される。幅で切り替える指定(メディアクエリ)も、正しく働く。' : 'スマートフォンは「パソコン向けの古いページ」と考え、980 の幅で配置してから縮める。メディアクエリを書いても働かない。' }}</p>
  </div>
</template>
