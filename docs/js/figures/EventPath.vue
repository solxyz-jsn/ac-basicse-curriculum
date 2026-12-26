<script setup lang="ts">
// js/01 全体像:クリックは親へ伝わる。親で受ければ、あとから足した行のボタンでも動く
// 結果は samples/js/01/check.out(before.html = 各ボタン、index.html = 親の tbody)
import { computed, ref } from 'vue'

const parent = ref(false)
const rows = computed(() => [
  { t: 'ボルト', s: 'はじめからある行', ok: true },
  { t: 'ナット', s: 'あとから足した行', ok: parent.value }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>処理を付ける場所</span>
      <div class="fx-seg" role="radiogroup" aria-label="処理を付ける場所">
        <button role="radio" :aria-checked="!parent" @click="parent = false">それぞれの削除ボタン</button>
        <button role="radio" :aria-checked="parent" @click="parent = true">親の tbody</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 212" role="img" aria-label="2 つの行の削除ボタンを押したとき、処理が動くか">
      <rect class="box" :class="parent ? 'accent' : ''" x="20" y="20" width="420" height="180" rx="8" />
      <text class="t-mono" x="34" y="38">tbody</text>
      <text v-if="parent" class="t-sub t-accent" x="90" y="38">ここに処理が 1 つ</text>
      <g v-for="(r, i) in rows" :key="r.t">
        <rect class="box" x="40" :y="56 + i * 70" width="380" height="58" rx="6" style="fill: var(--vp-c-bg)" />
        <text class="t-strong" x="54" :y="76 + i * 70">{{ r.t }}</text>
        <text class="t-sub" x="54" :y="97 + i * 70">{{ r.s }}</text>
        <rect class="box" :class="!parent && i === 0 ? 'accent' : ''" x="300" :y="69 + i * 70" width="100" height="32" rx="4" />
        <text class="t-mid" x="350" :y="85 + i * 70">削除</text>
        <text v-if="!parent" class="t-sub" :class="i ? 't-bad' : 't-accent'" x="196" :y="85 + i * 70">{{ i ? '処理がない →' : '処理がある →' }}</text>
        <path v-else class="line accent" :d="i ? 'M290 155 H 232 V 48 m -5 8 l 5 -8 l 5 8' : 'M290 85 H 262 V 48 m -5 8 l 5 -8 l 5 8'" />
        <rect class="box" :class="r.ok ? 'good' : 'bad'" x="460" :y="56 + i * 70" width="200" height="58" rx="6" />
        <text class="t-strong" :class="r.ok ? 't-good' : 't-bad'" x="474" :y="76 + i * 70">{{ r.ok ? '削除される' : '何も起きない' }}</text>
        <text class="t-sub" x="474" :y="97 + i * 70">押した結果</text>
      </g>
    </svg>
    <p class="fx-note">{{ parent ? 'クリックは、押した部品から親へ順に伝わる。親で受けて「どのボタンから来たか」を調べれば、行が増えても動く。' : '画面を開いたときにあったボタンにだけ、処理が付いた。あとから足した行のボタンには付いていない。エラーも出ない。' }}</p>
  </div>
</template>
