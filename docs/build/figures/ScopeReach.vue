<script setup lang="ts">
// build/02 全体像:scope は「そのライブラリをどの場面のクラスパスに載せるか」
// 載る場面は Maven 公式文書の Dependency Scope の表に従う
import { computed, ref } from 'vue'

type S = 'compile' | 'provided' | 'runtime' | 'test'
const s = ref<S>('compile')
const info: Record<S, { lib: string, on: boolean[], note: string }> = {
  compile: { lib: 'commons-text', on: [true, true, true], note: '省略したときの scope。本体のコードから使い、動かすときにも要るライブラリ。' },
  provided: { lib: 'jakarta.servlet-api', on: [true, true, false], note: 'コンパイルには要るが、本番ではサーバー(Tomcat など)が持っているライブラリ。war に入れない。' },
  runtime: { lib: 'postgresql(JDBC ドライバ)', on: [false, true, true], note: 'コードからは直接使わず、動かすときにだけ要るライブラリ。本体のコードに import を書くとコンパイルエラーになるので、依存が漏れない。' },
  test: { lib: 'junit-jupiter', on: [false, true, false], note: 'テストでだけ使うライブラリ。本番の成果物に入れない。' }
}
const stages = [
  { t: '本体のコンパイル', d: 'src/main/java を javac' },
  { t: 'テスト', d: 'src/test/java を実行' },
  { t: '本番で実行', d: 'war や配布物に入る' }
]
const cur = computed(() => info[s.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>scope</span>
      <div class="fx-seg" role="radiogroup" aria-label="依存の scope">
        <button v-for="k in (['compile', 'provided', 'runtime', 'test'] as S[])" :key="k" role="radio" :aria-checked="s === k" @click="s = k">{{ k }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="選んだ scope のライブラリが、本体のコンパイル、テスト、本番の実行のどこで使えるか">
      <rect class="box accent" x="20" y="10" width="640" height="40" rx="6" />
      <text class="t-strong" x="34" y="30">{{ cur.lib }}</text>
      <text class="t-mono t-end" x="646" y="30">&lt;scope&gt;{{ s }}&lt;/scope&gt;</text>
      <g v-for="(g, i) in stages" :key="g.t">
        <path class="line" :class="cur.on[i] ? 'good' : 'dash'" :d="`M${120 + i * 220} 50 v 34`" />
        <rect class="box" :class="cur.on[i] ? 'good' : ''" :x="20 + i * 220" y="84" width="200" height="74" rx="6" />
        <text class="t-strong t-mid" :x="120 + i * 220" y="102">{{ g.t }}</text>
        <text class="t-sub t-mid" :x="120 + i * 220" y="122">{{ g.d }}</text>
        <text class="t-mid" :class="cur.on[i] ? 't-good' : 't-sub'" :x="120 + i * 220" y="143">{{ cur.on[i] ? '使える' : '入らない' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ cur.note }}</p>
  </div>
</template>
