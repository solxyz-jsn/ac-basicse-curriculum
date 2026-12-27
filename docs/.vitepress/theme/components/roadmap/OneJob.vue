<script setup lang="ts">
// はじめに 図 3:実際の仕事 1 件で、どの知識を、どの順に使うか
import { withBase } from 'vitepress'
import { computed, ref } from 'vue'
import { node } from './nodes'

const jobs = [
  { b: '画面に条件を足す', lv: '新人', q: '得意先の一覧に「担当者」で絞り込む条件を足してほしい。', steps: [
    { d: '設計書を読み、何も入れないときの動きを質問する', ids: ['detail-design'], x: '思い込みで作り、テストの工程で作り直す' },
    { d: 'ブランチを切り、SQL に条件を足す', ids: ['git', 'sql'], x: '担当者が空の得意先が、黙って一覧から消える' },
    { d: '画面と処理を直す', ids: ['thymeleaf', 'spring-core'], x: '次のページへ進むと、条件が消える' },
    { d: '境目のテストを書いて、動かす', ids: ['test-process', 'test'], x: '0 件のときのエラーを、顧客が見つける' },
    { d: 'PR を出し、指摘に答える', ids: ['git', 'review'], x: '何を直したのかが伝わらず、レビューが進まない' }] },
  { b: '夜間の連携を作る', lv: '若手', q: '毎晩、その日の受注を倉庫のシステムへ送りたい。', steps: [
    { d: '相手と、項目、文字コード、送り直しの決まりを詰める', ids: ['integration', 'cs'], x: '「髙橋」の行だけが、相手の側で文字化けする' },
    { d: '「送った」という印を、どの表に持つかを決める', ids: ['db-design', 'tx'], x: '送ったのに印が付かず、翌日にもう一度送る' },
    { d: '途中で落ちても、もう一度動かせるバッチにする', ids: ['batch'], x: '夜中に落ちたとき、手で直すしかない' },
    { d: '鍵の置き場所と、入力の検査を確かめる', ids: ['sec'], x: 'パスワードが、リポジトリに残る' },
    { d: '変更のたびに、テストが回るようにする', ids: ['cicd', 'test'], x: '別の人の修正で壊れたことに、本番で気づく' }] },
  { b: '遅い画面を直す', lv: '中堅', q: '月末だけ、受注の画面が開くのに 20 秒かかる。', steps: [
    { d: '影響の範囲を確かめ、第一報を出す', ids: ['monitor', 'review'], x: '調べている間に、顧客から催促が来る' },
    { d: 'ログとトレースで、どこで時間を使っているかを見る', ids: ['monitor', 'linux'], x: '勘でサーバーを増やし、何も変わらない' },
    { d: '遅い SQL の実行計画を読み、直し方を選ぶ', ids: ['db-perf', 'sql'], x: '索引を足しすぎて、登録のほうが遅くなる' },
    { d: 'アプリの側の待ちが残っていないかを疑う', ids: ['jvm', 'concurrency'], x: 'SQL を直しても、接続待ちの列が残る' },
    { d: '月末と同じ件数で試し、前後を数値で報告する', ids: ['perf-test', 'monitor'], x: '次の月末に、また同じことが起きる' }] }
]
jobs.forEach(j => j.steps.forEach(s => s.ids.forEach(node)))
const n = ref(0)
const j = computed(() => jobs[n.value])
const used = computed(() => new Set(j.value.steps.flatMap(s => s.ids)).size)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>頼まれた仕事</span>
      <div class="fx-seg" role="radiogroup" aria-label="頼まれた仕事">
        <button v-for="(x, i) in jobs" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <p class="q"><b>{{ j.lv }}の仕事の例:</b> 「{{ j.q }}」</p>
    <ol class="steps">
      <li v-for="(s, i) in j.steps" :key="s.d">
        <span class="no">{{ i + 1 }}</span>
        <div>
          <p class="d">{{ s.d }}</p>
          <p class="ids"><a v-for="k in s.ids" :key="k" :href="withBase(`/${k}/`)">{{ node(k).title }}</a></p>
        </div>
        <p class="x"><b>知らないと</b> {{ s.x }}</p>
      </li>
    </ol>
    <p class="fx-note">1 つの依頼に、{{ used }} 本のカリキュラムを使う。</p>
  </div>
</template>

<style scoped>
.q { margin: 0 0 10px; font-size: 14px }
.steps { list-style: none; margin: 0; padding: 0; display: grid; gap: 14px }
.steps li { position: relative; display: grid; grid-template-columns: 28px 1fr 1fr; gap: 4px 12px; align-items: start; margin: 0; font-size: 14px }
.steps li:not(:last-child)::after { content: ''; position: absolute; left: 13px; top: 28px; height: calc(100% - 14px); border-left: 2px solid var(--fx-accent) }
.no { display: grid; place-items: center; width: 28px; height: 28px; border: 1px solid var(--fx-accent); border-radius: 50%; background: var(--fx-accent-bg); color: var(--fx-accent); font-weight: 600 }
.steps p { margin: 0; line-height: 1.6 }
.d { font-weight: 600 }
.ids { display: flex; flex-wrap: wrap; gap: 0 12px; font-size: 13px }
.steps .x { padding: 8px 12px; border: 1px solid var(--fx-bad-line); border-radius: 6px; background: var(--fx-bad-bg) }
.x b { margin-right: 4px; color: var(--fx-bad-text) }
@media (max-width: 640px) { .steps li { grid-template-columns: 28px 1fr } .steps .x { grid-column: 2 } }
</style>
