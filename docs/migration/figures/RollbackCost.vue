<script setup lang="ts">
// migration/04 全体像:samples/migration/04/expected.txt(書き戻しなし)
import { computed, ref } from 'vue'

const cases = [
  { b: '6:00', x: 130, t: '失うものなし', c: 'good', n: '判断の期限。ここで決めれば、戻す 90 分、確認 30 分、余り 60 分を使っても、9:00 に旧システムで始められる。' },
  { b: '9:00', x: 270, t: '失うデータはない。ただし、業務の開始が 2 時間遅れる', c: 'accent', n: '注文はまだ入っていない。しかし、戻し終わるのは 11:00。始業には間に合わない。' },
  { b: '12:00', x: 410, t: '120 件を手で入れ直す(8 時間)', c: 'bad', n: '3 時間で 120 件。旧に戻すほうが、直しながら進むより重くなり始める。' },
  { b: '17:00', x: 550, t: '320 件を手で入れ直す(21 時間)', c: 'bad', n: '1 日の営業が終わった。事実上、もう戻せない。ここから先は「直して進む」しかない。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>戻すと決めた時刻</span>
      <div class="fx-seg" role="radiogroup" aria-label="切り戻しを決めた時刻">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="切替の後の時刻と、戻すときに失うもの">
      <rect class="box good" x="20" y="40" width="110" height="30" />
      <rect class="box accent" x="130" y="40" width="140" height="30" />
      <rect class="box bad" x="270" y="40" width="390" height="30" />
      <text class="t-mid" x="75" y="55">戻せる</text>
      <text class="t-mid" x="200" y="55">始業が遅れる</text>
      <text class="t-mid" x="465" y="55">新しい注文が入り続ける(1 時間に 40 件)</text>
      <g v-for="(k, i) in cases" :key="k.b">
        <line class="line" :x1="k.x" :x2="k.x" y1="30" y2="40" />
        <text class="t-mid" :class="i === n ? 't-strong' : 't-sub'" :x="k.x" y="20">{{ k.b }}</text>
      </g>
      <path class="line" :d="`M${c.x} 100 V 80 m -5 7 l 5 -7 l 5 7`" />
      <text class="t-strong" :class="'t-' + c.c" x="20" y="126">{{ c.b }} に戻すと: {{ c.t }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
