<script setup lang="ts">
// java-basic/02 全体像:CSV 取込で、例外がどこで発生し、どこまで伝わり、どこで catch されるか
import { computed, ref } from 'vue'

type Case = 'ok' | 'abc' | 'cols' | 'nofile'
const c = ref<Case>('abc')
type St = 'call' | 'throw' | 'pass' | 'catch' | 'idle'
// 出力は samples/java-basic/02 を実行(と書き換えて実行)した結果
const data = computed(() => {
  switch (c.value) {
    case 'ok': return {
      bottom: 'Integer.parseInt("3")',
      st: ['call', 'call', 'call', 'call'] as St[],
      notes: ['', '', 'OrderLine を返す', '3 を返す'],
      out: '取込件数に入る', bad: false
    }
    case 'abc': return {
      bottom: 'Integer.parseInt("abc")',
      st: ['call', 'catch', 'catch', 'throw'] as St[],
      notes: ['', 'catch → errors に追加', 'catch → 包み直して投げる', 'NumberFormatException'],
      out: '3 行目: 数量が数値ではありません: abc', bad: false
    }
    case 'cols': return {
      bottom: 'Integer.parseInt',
      st: ['call', 'catch', 'throw', 'idle'] as St[],
      notes: ['', 'catch → errors に追加', 'InvalidLineException', '呼ばれない'],
      out: '4 行目: 列数が 2 ではありません(1 列)', bad: false
    }
    default: return {
      bottom: 'Files.newBufferedReader',
      st: ['pass', 'pass', 'idle', 'throw'] as St[],
      notes: ['catch なし → 止まる', 'throws で上に伝える', '呼ばれない', 'NoSuchFileException'],
      out: 'Exception in thread "main" java.nio.file.NoSuchFileException: missing.csv', bad: true
    }
  }
})
const frames = computed(() => ['Main.main', 'OrderCsvImporter.importFile', 'OrderCsvImporter.parse', data.value.bottom])
const cls = (s: St) => s === 'throw' ? 'bad' : s === 'catch' ? 'good' : s === 'pass' ? 'bad' : ''
const y = (i: number) => 14 + i * 50
// 例外が上がる区間:発生した段から、catch した段(なければ main の上)まで
const arrow = computed(() => {
  const st = data.value.st
  const from = st.indexOf('throw')
  const to = st.indexOf('catch')   // catch する段がなければ -1(main の外まで)
  return from < 0 ? null : { from, to }
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>取り込む行</span>
      <div class="fx-seg" role="radiogroup" aria-label="取り込む行">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">A001,3</button>
        <button role="radio" :aria-checked="c === 'abc'" @click="c = 'abc'">A002,abc</button>
        <button role="radio" :aria-checked="c === 'cols'" @click="c = 'cols'">A003</button>
        <button role="radio" :aria-checked="c === 'nofile'" @click="c = 'nofile'">ファイルがない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 270" role="img" aria-label="呼び出しの段ごとに、例外が発生したか、通過したか、catch されたかと、最終的な出力">
      <defs>
        <marker id="ef-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <g v-for="(f, i) in frames" :key="i">
        <rect class="box" :class="cls(data.st[i])" :x="20 + i * 14" :y="y(i)" :width="380 - i * 14" height="38" rx="6" :opacity="data.st[i] === 'idle' ? 0.35 : 1" />
        <text class="t-mono" :x="32 + i * 14" :y="y(i) + 19" :opacity="data.st[i] === 'idle' ? 0.5 : 1">{{ f }}</text>
        <text class="t-sub" :class="data.st[i] === 'catch' ? 't-good' : (data.st[i] === 'throw' || data.st[i] === 'pass') ? 't-bad' : ''" x="420" :y="y(i) + 19">{{ data.notes[i] }}</text>
      </g>
      <path v-if="arrow" class="line bad" style="stroke-width: 3" :d="`M410 ${y(arrow.from) + 19} L410 ${arrow.to < 0 ? 4 : y(arrow.to) + 32}`" marker-end="url(#ef-a)" />
      <text class="t-sub" x="20" y="222">出力</text>
      <rect class="box" :class="data.bad ? 'bad' : 'good'" x="20" y="232" width="640" height="30" rx="6" />
      <text class="t-mono" x="32" y="247">{{ data.out }}</text>
    </svg>
    <p class="fx-note">
      赤い矢印が、例外が呼び出し元へ伝わる区間。1 行の誤りは importFile で catch して次の行へ進み、
      ファイルがないという対処できない失敗は、catch せずに main まで伝える。
    </p>
  </div>
</template>
