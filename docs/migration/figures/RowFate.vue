<script setup lang="ts">
// migration/01 全体像:samples/migration/01 の setup.sql、migrate.sql、migrate.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'C002', src: ['さくら 物産', '0300000002', '区分 2', '20190115'], q: '形をそろえるだけ', dst: ['さくら 物産', '0300000002', 'NORMAL', '2019-01-15'], ok: true, n: 'ほとんどの行は、こうして決まりどおりに移せる。時間がかかるのは、残りの数 % のほう。' },
  { b: 'C003', src: ['みなと食品', '03-0000-0003', '区分 9', '20200230'], q: '9 とは何か。2 月 30 日をどうするか', dst: ['みなと食品', '0300000003', 'NORMAL', '(空)'], ok: true, n: '設計書には、区分は 1 と 2 しか載っていなかった。9 が「取引停止」だと知っていたのは、営業課長だけ。' },
  { b: 'c004 と C004', src: ['ひかり工業 /(株)ひかり工業', '片方だけ電話あり', '区分 1', '20210610'], q: '同じ会社か。どちらを残すか', dst: ['(株)ひかり工業', '0300000004', 'GOLD', '2021-06-10'], ok: true, n: '残さなかった c004 にも、注文が 1 件ある。得意先をまとめるときは、注文のコードも一緒に直す。' },
  { b: '注文 1004', src: ['得意先 C009', '4,000 円', '', ''], q: '得意先 C009 が、どこにもない', dst: ['移さない', '理由を reject に残す', '', ''], ok: false, n: '古い DB には、外部キーがなかった。だまって捨てると、合計が 4,000 円合わない理由を、後で説明できない。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>移す行</span>
      <div class="fx-seg" role="radiogroup" aria-label="移行元の行">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="移行元の行が、どんな判断を経て、移行先でどうなるか">
      <text class="t-strong" x="16" y="14">古いシステム</text>
      <text class="t-strong" x="462" y="14">新しいシステム</text>
      <rect class="box" x="16" y="28" width="202" height="108" rx="8" />
      <text v-for="(s, i) in c.src" :key="i" x="28" :y="46 + i * 24" style="font-size: 13px">{{ s }}</text>
      <path class="line" d="M224 82 H 452 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="462" y="28" width="202" height="108" rx="8" />
      <text v-for="(s, i) in c.dst" :key="i" x="474" :y="46 + i * 24" style="font-size: 13px">{{ s }}</text>
      <text class="t-sub" x="16" y="160">人が決めること</text>
      <text class="t-strong t-accent" x="124" y="160">{{ c.q }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
