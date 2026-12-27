<script setup lang="ts">
// はじめに 図 1:段階ごとに、仕事の流れのどこを任せられるか。文は各カリキュラムの goal をもとにしている
import { withBase } from 'vitepress'
import { computed, ref } from 'vue'
import { LEVELS, node } from './nodes'

// s: 2 = 任せられる、1 = 一部を担当できる、0 = これから。文と裏付けのカリキュラムを段階ごとに置く
type Cell = { s: 0 | 1 | 2; t: string; ids: string[] }
const works: { w: string; c: [Cell, Cell, Cell] }[] = [
  { w: '要件定義', c: [
    { s: 0, t: '名前と、次の工程へのつながりだけを知っている', ids: ['process'] },
    { s: 1, t: '決まった要件を受け取り、設計につなげる', ids: ['basic-design'] },
    { s: 2, t: '打ち合わせで、業務の矛盾や抜けを指摘する', ids: ['req'] }] },
  { w: '基本設計', c: [
    { s: 1, t: '何を決める工程かを説明できる', ids: ['process'] },
    { s: 2, t: '画面、API、表を設計し、顧客のレビューに出す', ids: ['basic-design', 'rest', 'db-design'] },
    { s: 2, t: '移行の計画と、本番に進む判定の基準まで書く', ids: ['migration'] }] },
  { w: '詳細設計', c: [
    { s: 1, t: '設計書の曖昧な点を、作る前に質問する', ids: ['detail-design'] },
    { s: 2, t: 'クラスの分け方と、排他の方式を決める', ids: ['java-design', 'tx'] },
    { s: 2, t: '同時に動く処理や、非同期の処理も設計する', ids: ['concurrency', 'async'] }] },
  { w: '実装', c: [
    { s: 2, t: '設計書から、画面と処理を作る', ids: ['java-basic', 'sql', 'spring-core', 'thymeleaf'] },
    { s: 2, t: '認証、バッチ、他システムとの連携も作る', ids: ['spring-sec', 'batch', 'integration'] },
    { s: 2, t: '遅い処理の原因を見つけて直す', ids: ['db-perf', 'jvm'] }] },
  { w: 'テスト', c: [
    { s: 2, t: 'テストケースを作り、JUnit で自動にする', ids: ['test-process', 'test'] },
    { s: 2, t: '変更のたびに、テストが自動で回るようにする', ids: ['cicd', 'static'] },
    { s: 2, t: '性能の目標を満たすかを、数値で示す', ids: ['perf-test'] }] },
  { w: 'リリースと環境', c: [
    { s: 1, t: '変更を、説明を付けた PR にして出す', ids: ['git'] },
    { s: 2, t: '構成図を読み、検証の環境を作る', ids: ['ap-server', 'aws', 'docker'] },
    { s: 2, t: '環境の変更を、コードでレビューする', ids: ['iac'] }] },
  { w: '運用と障害対応', c: [
    { s: 1, t: 'ログから、エラーと発生した時刻を見つける', ids: ['net', 'linux'] },
    { s: 1, t: '調べられるログを設計し、更新の計画を立てる', ids: ['java-design', 'deps'] },
    { s: 2, t: '切り分けを主導し、顧客向けの報告書を書く', ids: ['monitor'] }] },
  { w: '進め方', c: [
    { s: 1, t: '遅れや問題を、早いうちに自分から報告する', ids: ['review'] },
    { s: 1, t: '人や AI が作ったものを、確かめてから出す', ids: ['review', 'ai-docs'] },
    { s: 2, t: '根拠のある見積もりと、数値での進捗報告をする', ids: ['pm'] }] }
]
works.forEach(w => w.c.forEach(c => c.ids.forEach(node)))
const STATE = ['これから', '一部を担当', '任せられる']
const lv = ref(1)
const rows = computed(() => works.map(w => ({ w: w.w, ...w.c[lv.value - 1] })))
const full = computed(() => rows.value.filter(r => r.s === 2).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>終えた段階</span>
      <div class="fx-seg" role="radiogroup" aria-label="終えた段階">
        <button v-for="l in LEVELS" :key="l.v" role="radio" :aria-checked="lv === l.v" @click="lv = l.v">{{ l.t }}</button>
      </div>
    </div>
    <ol class="works">
      <li v-for="r in rows" :key="r.w" :data-s="r.s">
        <span class="w">{{ r.w }}</span>
        <span class="s">{{ STATE[r.s] }}</span>
        <span class="t">{{ r.t }}
          <span v-if="r.ids.length" class="ids"><a v-for="i in r.ids" :key="i" :href="withBase(`/${i}/`)">{{ node(i).title }}</a></span>
        </span>
      </li>
    </ol>
    <p class="fx-note" aria-live="polite">{{ LEVELS[lv - 1].t }}の段階を終えると、8 つの仕事のうち {{ full }} つが「任せられる」の目安に届く。実際に任されるかは、総合演習の成果物と、その後の仕事で確かめる。</p>
  </div>
</template>

<style scoped>
.works { list-style: none; margin: 0; padding: 0; display: grid; gap: 6px }
.works li { display: grid; grid-template-columns: 8.5em 6.5em 1fr; gap: 4px 12px; align-items: start; margin: 0; padding: 8px 12px; border: 1px solid var(--fx-neutral-line); border-radius: 6px; background: var(--fx-neutral-bg); font-size: 14px; line-height: 1.6 }
.works li[data-s="0"] { border-style: dashed; color: var(--vp-c-text-2) }
.works li[data-s="1"] { background: var(--fx-accent-bg); border-color: var(--fx-accent) }
.works li[data-s="2"] { background: var(--fx-good-bg); border-color: var(--fx-good-line) }
.w { font-weight: 600 }
.s { font-size: 13px }
li[data-s="1"] .s { color: var(--fx-accent) }
li[data-s="2"] .s { color: var(--fx-good-text) }
.ids { display: flex; flex-wrap: wrap; gap: 0 12px; font-size: 13px }
@media (max-width: 640px) { .works li { grid-template-columns: 1fr auto } .t { grid-column: 1 / -1 } }
</style>
