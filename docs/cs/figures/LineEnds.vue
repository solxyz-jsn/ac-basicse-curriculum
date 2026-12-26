<script setup lang="ts">
// cs/04 全体像:画面では同じ 2 行でも、ファイルには見えない文字が入っている
// CRLF + BOM の結果は samples/cs/04/expected.txt と同じ
import { computed, ref } from 'vue'

const kinds = ['LF', 'CRLF', 'CRLF + BOM']
const n = ref(2)
const cells = computed(() => {
  const nl = n.value === 0 ? ['LF'] : ['CR', 'LF']
  return [
    [...(n.value === 2 ? ['BOM'] : []), 'code', ',', 'qty', ...nl],
    ['P001', ',', '10', ...nl]
  ].map(row => { let x = 20; return row.map(t => { const w = { code: 70, qty: 60, P001: 70, 10: 50, ',': 26 }[t] ?? 46; const o = { t, x, w }; x += w + 6; return o }) })
})
const bad = (t: string) => t === 'BOM' || t === 'CR'
const res = computed(() => [
  { l: '見出しは code か', v: n.value === 2 ? 'false([BOM]code)' : 'true', ok: n.value !== 2 },
  { l: '数量', v: n.value === 0 ? '10' : '10[CR] → 数値にできない', ok: n.value === 0 }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ファイルの形</span>
      <div class="fx-seg" role="radiogroup" aria-label="ファイルの形">
        <button v-for="(k, i) in kinds" :key="k" role="radio" :aria-checked="n === i" @click="n = i">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="ファイルに入っている見えない文字と、LF だけで区切ったときの結果">
      <g v-for="(row, r) in cells" :key="r">
        <g v-for="c in row" :key="c.t">
          <rect class="box" :class="bad(c.t) ? 'bad' : c.t === 'LF' ? 'accent' : ''" :x="c.x" :y="10 + r * 44" :width="c.w" height="34" rx="4" />
          <text class="t-mono t-mid" :x="c.x + c.w / 2" :y="27 + r * 44">{{ c.t }}</text>
        </g>
      </g>
      <text class="t-sub" x="420" y="27">色の付いた箱は、画面に見えない</text>
      <text class="t-strong" x="20" y="112">LF だけで区切り、カンマで分けると</text>
      <g v-for="(r, i) in res" :key="r.l">
        <rect class="box" :class="r.ok ? 'good' : 'bad'" :x="20 + i * 325" y="126" width="315" height="40" rx="6" />
        <text class="t-sub" :x="32 + i * 325" y="146">{{ r.l }}</text>
        <text class="t-mono" :class="r.ok ? 't-good' : 't-bad'" :x="(i ? 70 : 138) + i * 325" y="146">{{ r.v }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ ['行の終わりは LF の 1 文字。Linux、Mac、Git の中での標準。', '行の終わりは CR と LF の 2 文字。Windows の標準。LF だけで区切ると、CR が最後の列に残る。', 'Excel が「CSV UTF-8」で保存したときの形。先頭の BOM が、1 列目の名前にくっつく。'][n] }}</p>
  </div>
</template>
