<script setup lang="ts">
// test/05 全体像:コンテナはクラスで 1 つ、データはテストごとに用意し直す。作り直さないと 2 つ目のテストの準備で落ちる
import { computed, ref } from 'vue'

type Mode = 'reset' | 'keep'
const mode = ref<Mode>('reset')
const tests = computed(() => {
  const reset = mode.value === 'reset'
  return [
    { title: '1 つ目のテスト', setup: reset ? 'DROP → CREATE → INSERT' : 'CREATE IF NOT EXISTS → INSERT', setupOk: true, rows: '4 行', result: '成功', ok: true },
    {
      title: '2 つ目のテスト',
      setup: reset ? 'DROP → CREATE → INSERT' : '表は残っている → INSERT',
      setupOk: reset,
      rows: reset ? '4 行(作り直した)' : '4 行(前のテストのまま)',
      result: reset ? '成功' : 'duplicate key(INV-001)',
      ok: reset
    }
  ]
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>@BeforeEach で</span>
      <div class="fx-seg" role="radiogroup" aria-label="@BeforeEach での表の扱い">
        <button role="radio" :aria-checked="mode === 'reset'" @click="mode = 'reset'">表を作り直す</button>
        <button role="radio" :aria-checked="mode === 'keep'" @click="mode = 'keep'">作り直さない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 270" role="img" aria-label="PostgreSQL コンテナの起動から停止までの間に、2 つのテストが準備と実行を行う流れと、表の中身">
      <rect class="box accent" x="130" y="12" width="530" height="34" rx="6" />
      <text class="t-strong t-mid" x="395" y="29">PostgreSQL コンテナ(@Container static:クラスで 1 つを共有)</text>
      <text class="t-sub" x="20" y="22">起動は 1 回</text>
      <text class="t-sub" x="20" y="38">最後に削除</text>

      <text class="t-sub" x="20" y="92">@BeforeEach</text>
      <text class="t-sub" x="20" y="150">表の中身</text>
      <text class="t-sub" x="20" y="206">@Test</text>

      <g v-for="(t, i) in tests" :key="i">
        <text class="t-strong t-mid" :x="262 + i * 270" y="66">{{ t.title }}</text>
        <rect class="box" :class="t.setupOk ? '' : 'bad'" :x="130 + i * 270" y="76" width="260" height="34" rx="6" />
        <text class="t-mono t-mid" :x="260 + i * 270" y="93">{{ t.setup }}</text>
        <rect class="box" :x="130 + i * 270" y="134" width="260" height="32" rx="6" />
        <text class="t-mid" :x="260 + i * 270" y="150">invoice:{{ t.rows }}</text>
        <rect class="box" :class="t.ok ? 'good' : 'bad'" :x="130 + i * 270" y="190" width="260" height="32" rx="6" />
        <text class="t-mid" :class="t.ok ? 't-good' : 't-bad'" :x="260 + i * 270" y="206">{{ t.result }}</text>
      </g>
      <text class="t-sub" x="130" y="252">どちらのテストが先に動くかは決まっていない。どちらが先でも同じ結果になる準備にする</text>
    </svg>
    <p class="fx-note">
      <template v-if="mode === 'reset'">コンテナの起動は 1 回だけ。データはテストごとに消して入れ直すので、前のテストの影響を受けない。</template>
      <template v-else>表が残っているので、2 つ目のテストの準備で同じ主キーを INSERT してエラーになる。主キーのない表なら、エラーにならずにデータが倍になる。</template>
    </p>
  </div>
</template>
