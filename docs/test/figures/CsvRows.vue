<script setup lang="ts">
// test/03 全体像:@CsvSource の 1 行が、引数に変換されて 1 件のテストになる
import { computed, ref } from 'vue'

// samples/test の BillingTermsTest と同じ表(実行して全件成功を確認済み)
const rows = [
  { id: 'UT-015-01', cells: ['20', '99', '2025-01-20', '2025-01-20', '2025-02-28'], why: '締め日の当日の受注' },
  { id: 'UT-015-02', cells: ['20', '99', '2025-01-21', '2025-02-20', '2025-03-31'], why: '締め日の翌日の受注' },
  { id: 'UT-015-03', cells: ['99', '10', '2024-02-10', '2024-02-29', '2024-03-10'], why: 'うるう年の 2 月末締め' },
  { id: 'UT-015-04', cells: ['99', '10', '2025-12-31', '2025-12-31', '2026-01-10'], why: '支払が年をまたぐ' },
  { id: 'UT-015-05', cells: ['31', '31', '2025-02-01', '2025-02-28', '2025-03-31'], why: '31 日締めが 2 月に当たる' },
  { id: 'UT-015-06', cells: ['99', '99', '2025-01-31', '2025-01-31', '2025-02-28'], why: '月末締めの月末受注' }
]
const params = [
  ['String', 'caseId'], ['int', 'closingDay'], ['int', 'paymentDay'],
  ['LocalDate', 'orderDate'], ['LocalDate', 'expectedClosing'], ['LocalDate', 'expectedPayment']
]
const sel = ref(0)
const row = computed(() => rows[sel.value])
const vals = computed(() => [row.value.id, ...row.value.cells])
// 列の幅は中身に合わせる(ケース ID、int 2 つ、日付 3 つ)
const ws = [96, 78, 78, 120, 120, 120]
const xs = ws.map((_, i) => 20 + ws.slice(0, i).reduce((a, b) => a + b + 8, 0))
const cx = (i: number) => xs[i] + ws[i] / 2
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>表の行</span>
      <div class="fx-seg" role="radiogroup" aria-label="表の行">
        <button v-for="(r, i) in rows" :key="r.id" role="radio" :aria-checked="sel === i" @click="sel = i">{{ r.id.slice(-2) }}</button>
      </div>
      <span>{{ row.why }}</span>
    </div>
    <svg class="fx" viewBox="0 0 680 290" role="img" aria-label="CSV の 1 行の各列が、テストメソッドの引数に変換され、表示名に入る流れ">
      <defs>
        <marker id="cr-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <text class="t-sub" x="20" y="14">@CsvSource の 1 行(文字列)</text>
      <g v-for="(v, i) in vals" :key="'c' + i">
        <rect class="box accent" :x="xs[i]" y="26" :width="ws[i]" height="32" rx="4" />
        <text class="t-mono t-mid" :x="cx(i)" y="42">{{ v }}</text>
        <path class="line" :d="`M${cx(i)} 60 L${cx(i)} 92`" marker-end="url(#cr-a)" />
        <text v-if="i === 1" class="t-sub halo" :x="cx(i) + 6" y="76">型に合わせて変換</text>
      </g>
      <g v-for="(p, i) in params" :key="'p' + i">
        <rect class="box" :x="xs[i]" y="96" :width="ws[i]" height="50" rx="6" />
        <text class="t-mono t-mid" :x="cx(i)" y="112">{{ p[0] }}</text>
        <text class="t-sub t-mid" :x="cx(i)" y="131">{{ p[1] }}</text>
      </g>
      <text class="t-sub" x="20" y="162">テストメソッドの引数</text>
      <text class="t-sub" x="20" y="198">name = "{0} 締め日={1} 支払日={2} 受注日={3} → 締め {4} / 支払 {5}" で作られる表示名</text>
      <rect class="box good" x="20" y="210" width="640" height="56" rx="6" />
      <text class="t-mono" x="32" y="228">{{ row.id }} 締め日={{ row.cells[0] }} 支払日={{ row.cells[1] }} 受注日={{ row.cells[2] }}</text>
      <text class="t-mono" x="32" y="250">→ 締め {{ row.cells[3] }} / 支払 {{ row.cells[4] }}</text>
      <text class="t-sub" x="20" y="282">6 行の表なら、6 件のテストとして別々に実行・報告される</text>
    </svg>
    <p class="fx-note">
      手順のコードは 1 つで、変わるのは行の値だけ。表示名の先頭にケース ID が入るので、
      レポートの 1 行がテスト仕様書のどの行かがすぐ分かる。
    </p>
  </div>
</template>
