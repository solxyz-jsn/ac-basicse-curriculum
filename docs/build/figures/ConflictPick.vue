<script setup lang="ts">
// build/02:同じライブラリの 2 つの版が依存に現れたとき、Maven は pom.xml から近いほうを選ぶ
// 選ばれる版とテストの結果は、samples/build/02 の版を変えて実行したもの
import { computed, ref } from 'vue'

type C = 'old' | 'none' | 'new'
const c = ref<C>('old')
const direct = computed(() => c.value === 'old' ? '3.12.0' : c.value === 'new' ? '3.14.0' : null)
const ok = computed(() => c.value !== 'old')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>pom.xml の commons-lang3</span>
      <div class="fx-seg" role="radiogroup" aria-label="pom.xml に書く commons-lang3 の版">
        <button role="radio" :aria-checked="c === 'old'" @click="c = 'old'">3.12.0 と書く</button>
        <button role="radio" :aria-checked="c === 'new'" @click="c = 'new'">3.14.0 と書く</button>
        <button role="radio" :aria-checked="c === 'none'" @click="c = 'none'">書かない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="edi-app から commons-lang3 への 2 つの経路と、Maven が選ぶ版、テストの結果">
      <text class="t-sub" x="20" y="14">pom.xml</text>
      <text class="t-sub" x="210" y="14">距離 1(自分で書いた依存)</text>
      <text class="t-sub" x="470" y="14">距離 2(依存の依存)</text>

      <path v-if="direct" class="line" :class="ok ? 'good' : 'bad'" d="M150 92 C 180 92, 180 52, 210 52" />
      <path class="line" d="M150 92 C 180 92, 180 132, 210 132" />
      <path class="line" :class="c === 'none' ? 'good' : 'dash'" d="M410 132 H 470" />

      <rect class="box accent" x="20" y="70" width="130" height="44" rx="6" />
      <text class="t-strong t-mid" x="85" y="92">edi-app</text>

      <template v-if="direct">
        <rect class="box" :class="ok ? 'good' : 'bad'" x="210" y="30" width="200" height="44" rx="6" />
        <text class="t-mono t-mid" x="310" y="43">commons-lang3</text>
        <text class="t-strong t-mid" x="310" y="61">{{ direct }}(採用)</text>
      </template>
      <text v-else class="t-sub" x="210" y="52">(書いていない)</text>

      <rect class="box" x="210" y="110" width="200" height="44" rx="6" />
      <text class="t-mono t-mid" x="310" y="123">commons-text</text>
      <text class="t-strong t-mid" x="310" y="141">1.12.0</text>

      <rect class="box" :class="c === 'none' ? 'good' : ''" x="470" y="110" width="190" height="44" rx="6" />
      <text class="t-mono t-mid" x="565" y="123">commons-lang3</text>
      <text class="t-strong t-mid" x="565" y="141">3.14.0{{ c === 'none' ? '(採用)' : c === 'old' ? '(捨てる)' : '(同じ版)' }}</text>

      <rect class="box" :class="ok ? 'good' : 'bad'" x="20" y="182" width="640" height="40" rx="6" />
      <text class="t-sub" x="34" y="202">mvn test</text>
      <text class="t-mono" :class="ok ? 't-good' : 't-bad'" x="110" y="202">{{ ok ? 'BUILD SUCCESS' : 'コンパイルは成功 → 実行時に NoSuchMethodError: …lang3.Range.of(…)' }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'old'">commons-text は 3.12.0 にはまだないメソッドを呼ぶが、Maven は近いほう(自分で書いた 3.12.0)を選ぶ。新しいほうを選ぶわけではない。</template>
      <template v-else-if="c === 'new'">自分で書いた版が、commons-text の求める版とそろった。どちらの経路でも同じ版になる。</template>
      <template v-else>自分で書かなければ、commons-text の求める 3.14.0 がそのまま入る。自分のコードでも使うなら、版を書いておくほうが意図が伝わる。</template>
    </p>
  </div>
</template>
