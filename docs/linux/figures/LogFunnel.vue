<script setup lang="ts">
// linux/03 全体像:1 日分のログから、原因の手がかりまで絞り込む
// 行数と内容は samples/linux/03 の find.sh・trace.sh の出力
import { computed, ref } from 'vue'

const s = ref(0)
const tabs = ['全部', 'ERROR', '分ごと', '1 件を追う', '直前']
const d = computed(() => [
  { n: 4462, cmd: 'wc -l app-20261218.log', l: ['09:00 から 18:00 までの、すべての行'], note: '上から読んでいては終わらない。まず、エラーの行だけにする。' },
  { n: 31, cmd: 'grep ERROR app-20261218.log', l: ['09:15  数量が正しくありません(1 件)', '14:32〜14:41  受注を登録できませんでした(30 件)'], note: '2 種類ある。09:15 の 1 件は入力の間違いで、問い合わせの時刻とも違う。最初に見つけた ERROR に飛びつかない。' },
  { n: 11, cmd: "grep ERROR … | cut -c1-16 | sort | uniq -c", l: ['14:32 に 2 件、14:33 に 3 件、… 14:41 に 1 件', '09:15 の 1 件を除くと、ほかの時間は 0 件'], note: 'いつ始まり、いつ終わったかが分かった。' },
  { n: 2, cmd: 'grep req-01589 app-20261218.log', l: ['14:31:44  受注登録を受け付けました', '14:32:14  受注を登録できませんでした'], note: '受け付けから 30 秒後に失敗している。問題が始まったのは、エラーが出た時刻より前だと分かる。' },
  { n: 5, cmd: "awk '…14:27 から 14:33…' | grep -v …", l: ['14:27:30  月次集計を開始しました', '14:31:05  接続の空きがありません idle=0'], note: '月次集計が始まった後に、DB の接続がなくなった。14:40:55 に集計が終わると、エラーも止まっている。集計が接続を使い切った、という仮説が立つ。' }
][s.value])
const w = computed(() => Math.max(12, 640 * Math.log10(d.value.n) / Math.log10(4462)))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>絞り込み</span>
      <div class="fx-seg" role="radiogroup" aria-label="絞り込みの段階">
        <button v-for="(t, i) in tabs" :key="t" role="radio" :aria-checked="s === i" @click="s = i">{{ t }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 152" role="img" aria-label="選んだ段階で残る行数と、そこから分かること">
      <text class="t-mono" x="20" y="14">{{ d.cmd }}</text>
      <rect class="box" x="20" y="28" width="640" height="34" rx="4" />
      <rect class="box accent" x="20" y="28" :width="w" height="34" rx="4" />
      <text class="t-strong halo" x="34" y="46">残り {{ d.n.toLocaleString() }} 行</text>
      <rect class="box" x="20" y="76" width="640" height="66" rx="6" />
      <text v-for="(l, i) in d.l" :key="l" class="t-mono" x="34" :y="(d.l.length === 1 ? 109 : 98) + i * 24">{{ l }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}(棒の長さは、桁の違いが見えるように縮めてある)</p>
  </div>
</template>
