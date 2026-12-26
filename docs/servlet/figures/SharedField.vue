<script setup lang="ts">
// servlet/01:Servlet のオブジェクトは 1 つ。フィールドは、全員で共有される
// 時刻と結果は samples/servlet/01/race.sh と race.out(待ち 1 秒、0.3 秒ずらして送る)
import { ref } from 'vue'

const local = ref(false)
const X = (t: number) => 130 + t * 380
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>名前を置く場所</span>
      <div class="fx-seg" role="radiogroup" aria-label="名前を置く場所">
        <button role="radio" :aria-checked="!local" @click="local = false">フィールド</button>
        <button role="radio" :aria-checked="local" @click="local = true">メソッドの中の変数</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 212" role="img" aria-label="2 人のリクエストが重なったとき、名前の入れ物の中身と、それぞれの画面に出る名前">
      <g v-for="t in [0, 0.3, 1, 1.3]" :key="t">
        <line class="line dash" :x1="X(t)" :x2="X(t)" y1="24" y2="200" />
        <text class="t-sub t-mid" :x="X(t)" y="12">{{ t.toFixed(1) }} 秒</text>
      </g>
      <text class="t-strong" x="20" y="51">青葉さん</text>
      <rect class="box accent" :x="X(0)" y="36" :width="X(1) - X(0)" height="30" rx="4" />
      <text class="t-sub" :x="X(0) + 12" y="51">DB の検索を待つ</text>
      <text class="t-strong" x="20" y="93">若松さん</text>
      <rect class="box accent" :x="X(0.3)" y="78" :width="X(1.3) - X(0.3)" height="30" rx="4" />
      <text class="t-sub" :x="X(0.3) + 12" y="93">DB の検索を待つ</text>
      <template v-if="!local">
        <text class="t-mono" x="20" y="143">name</text>
        <rect class="box" :x="X(0)" y="128" :width="X(0.3) - X(0)" height="30" rx="3" />
        <text class="t-mid" :x="X(0.15)" y="143">青葉</text>
        <rect class="box bad" :x="X(0.3)" y="128" :width="X(1.3) - X(0.3)" height="30" rx="3" />
        <text class="t-strong t-bad" :x="X(0.3) + 12" y="143">若松 で上書きされた</text>
      </template>
      <template v-else>
        <text class="t-mono" x="20" y="135">name(青葉)</text>
        <rect class="box good" :x="X(0)" y="122" :width="X(1) - X(0)" height="24" rx="3" />
        <text :x="X(0) + 12" y="135">青葉</text>
        <text class="t-mono" x="20" y="165">name(若松)</text>
        <rect class="box good" :x="X(0.3)" y="152" :width="X(1.3) - X(0.3)" height="24" rx="3" />
        <text :x="X(0.3) + 12" y="165">若松</text>
      </template>
      <text class="t-strong halo" :class="local ? 't-good' : 't-bad'" x="130" y="194">青葉さんの画面: {{ local ? '青葉' : '若松' }} さんの受注一覧</text>
    </svg>
    <p class="fx-note">{{ local ? '変数は、呼び出しのたびに別々に作られる。何人が重なっても混ざらない。' : '別の人の情報が画面に出る。情報漏えいの事故になるが、1 人で試している間は絶対に起きない。' }}</p>
  </div>
</template>
