<script setup lang="ts">
// static/01 全体像:どの道具が、どの行を見つけるか。結果は samples/static/01/run.out
import { computed, ref } from 'vue'

const lines = [
  { no: 3, s: 'import java.util.*;', by: ['Checkstyle'] },
  { no: 7, s: '/** 消費税 8% を足す */ … * 110 / 100', by: [] },
  { no: 11, s: 'for (…) sum += amount;', by: ['Checkstyle'] },
  { no: 12, s: 'if (area == "離島")', by: ['SpotBugs'] },
  { no: 21, s: 'text.trim();', by: ['SpotBugs'] },
  { no: 23, s: 'catch (…) { }', by: ['PMD'] },
  { no: 28, s: 'private void oldCalc()', by: ['PMD'] }
]
const tools = [
  { b: 'Checkstyle', n: '書き方の形を見る。{ } の付け忘れは分かるが、== で比べた所には気づかない。' },
  { b: 'PMD', n: '文の組み立てを見る。握りつぶした例外と、だれも呼ばないメソッドに気づいた。' },
  { b: 'SpotBugs', n: 'コンパイルした後の動きを見る。捨てた戻り値は、人の目でも見落としやすい。' },
  { b: '3 つとも', n: '7 行目だけが残った。コメントは 8%、計算は 10%。どちらが正しいかは、仕様書を読む人にしか分からない。' }
]
const n = ref(0)
const hit = (by: string[]) => (n.value === 3 ? by.length > 0 : by.includes(tools[n.value].b))
const count = computed(() => lines.filter((l) => hit(l.by)).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>道具</span>
      <div class="fx-seg" role="radiogroup" aria-label="道具">
        <button v-for="(x, i) in tools" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 262" role="img" :aria-label="`${tools[n].b} が見つけた行。7 行のうち ${count} 行`">
      <g v-for="(l, i) in lines" :key="l.no">
        <rect class="box" :class="hit(l.by) ? 'accent' : n === 3 ? 'bad' : ''" x="12" :y="8 + i * 36" width="656" height="30" rx="4" />
        <text class="t-sub t-end" style="font-size: 12px" x="60" :y="23 + i * 36">{{ l.no }} 行</text>
        <text class="t-mono" x="76" :y="23 + i * 36">{{ l.s }}</text>
        <text class="t-end" :class="hit(l.by) ? 't-accent t-strong' : n === 3 ? 't-bad t-strong' : 't-sub'" x="654" :y="23 + i * 36">{{ hit(l.by) ? `見つけた${n === 3 ? `(${l.by[0]})` : ''}` : n === 3 ? '人が見る' : '何も言わない' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ tools[n].n }}</p>
  </div>
</template>
