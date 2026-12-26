<script setup lang="ts">
// test/01 全体像:mvn test がテストクラスを見つけ、@Test ごとに期待値と比べて集計する。本体を壊すと、どのテストが何で落ちるか
import { computed, ref } from 'vue'

type Mode = 'ok' | 'bug'
const mode = ref<Mode>('ok')
// 値は samples/test で RoundingMode.DOWN と HALF_UP を実際に実行した結果
const tests = computed(() => [
  { name: 'UT-006-01 消費税は円未満を切り捨てる', expected: '199', actual: mode.value === 'ok' ? '199' : '200' },
  { name: 'UT-006-02 税込金額は本体と税額の合計', expected: '2198', actual: mode.value === 'ok' ? '2198' : '2199' },
  { name: 'UT-006-03 0 円は税額も 0 円', expected: '0', actual: '0' },
  { name: 'UT-006-04 負の金額は作れない', expected: '例外', actual: '例外' }
].map(t => ({ ...t, pass: t.expected === t.actual })))
const failures = computed(() => tests.value.filter(t => !t.pass).length)
const steps = [['mvn test', 'Maven を起動'], ['Surefire', '〇〇Test を探す'], ['JUnit', '@Test を 1 つずつ実行'], ['集計', '成功・失敗を数える']]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>Price の税の計算</span>
      <div class="fx-seg" role="radiogroup" aria-label="Price の税の計算">
        <button role="radio" :aria-checked="mode === 'ok'" @click="mode = 'ok'">切り捨て(正しい)</button>
        <button role="radio" :aria-checked="mode === 'bug'" @click="mode = 'bug'">四捨五入(バグ)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 300" role="img" aria-label="mvn test から集計までの流れと、PriceTest の 4 つのテストの期待値・実際の値・結果">
      <defs>
        <marker id="tr-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <g v-for="(s, i) in steps" :key="s[0]">
        <rect class="box" :x="20 + i * 165" y="10" width="145" height="44" rx="8" />
        <text class="t-strong t-mid" :x="92 + i * 165" y="24">{{ s[0] }}</text>
        <text class="t-sub t-mid" :x="92 + i * 165" y="42">{{ s[1] }}</text>
        <path v-if="i < 3" class="line" :d="`M${166 + i * 165} 32 L${184 + i * 165} 32`" marker-end="url(#tr-a)" />
      </g>

      <text class="t-sub" x="20" y="80">@DisplayName</text>
      <text class="t-sub t-mid" x="440" y="80">期待値</text>
      <text class="t-sub t-mid" x="520" y="80">実際の値</text>
      <text class="t-sub t-mid" x="610" y="80">結果</text>
      <g v-for="(t, i) in tests" :key="t.name">
        <rect class="box" :class="t.pass ? 'good' : 'bad'" x="20" :y="94 + i * 40" width="640" height="32" rx="6" />
        <text :x="32" :y="110 + i * 40">{{ t.name }}</text>
        <text class="t-mono t-mid" x="440" :y="110 + i * 40">{{ t.expected }}</text>
        <text class="t-mono t-mid" :class="t.pass ? '' : 't-bad'" x="520" :y="110 + i * 40">{{ t.actual }}</text>
        <text class="t-strong t-mid" :class="t.pass ? 't-good' : 't-bad'" x="610" :y="110 + i * 40">{{ t.pass ? '成功' : '失敗' }}</text>
      </g>
      <text class="t-mono" :class="failures ? 't-bad' : 't-good'" x="20" y="275">Tests run: 4, Failures: {{ failures }}, Errors: 0, Skipped: 0</text>
    </svg>
    <p class="fx-note">
      <template v-if="mode === 'ok'">期待値を書いておけば、合否は機械が判定する。人が出力を見て確かめる必要はない。</template>
      <template v-else>本体の 1 語(RoundingMode.DOWN → HALF_UP)を変えただけで、2 つのテストが「期待値 199、実際は 200」のように落ちる。0 円と負の金額のテストは、この変更の影響を受けない。</template>
    </p>
  </div>
</template>
