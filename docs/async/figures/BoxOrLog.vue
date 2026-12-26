<script setup lang="ts">
// async/01 全体像:samples/async/01 の rabbit.out と kafka.out の動き(在庫の係が読み、後から分析の係ができた場面)
import { ref } from 'vue'

const log = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>間に置くもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="間に置くもの">
        <button role="radio" :aria-checked="!log" @click="log = false">箱(RabbitMQ、SQS)</button>
        <button role="radio" :aria-checked="log" @click="log = true">記録(Kafka)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="在庫の係が m1 と m2 を処理した後、後から分析の係が増えたときに読めるもの">
      <rect class="box" x="16" y="70" width="90" height="44" rx="6" /><text class="t-mid" x="61" y="92">受注</text>
      <path class="line" d="M112 92 H 146 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" x="154" y="56" width="262" height="72" rx="8" style="stroke-dasharray: 5 4" />
      <g v-for="(m, i) in ['m1', 'm2', 'm3', 'm4']" :key="m">
        <rect class="box" :class="i < 2 ? (log ? 'good' : '') : 'accent'" :x="164 + i * 62" y="70" width="54" height="44" rx="5" :style="!log && i < 2 ? 'opacity: .35; stroke-dasharray: 3 3' : ''" />
        <text class="t-mid" :class="!log && i < 2 ? 't-sub' : ''" :x="191 + i * 62" y="92">{{ !log && i < 2 ? '(消えた)' : m }}</text>
      </g>
      <path class="line" d="M424 80 L 466 48 m -9 1 l 9 -1 l -4 8" />
      <path class="line" d="M424 104 L 466 142 m -4 -9 l 4 9 l -9 -1" />
      <rect class="box good" x="474" y="22" width="190" height="50" rx="6" />
      <text x="488" y="38">在庫の係</text>
      <text class="t-sub" x="488" y="58">m1、m2 を処理。次は m3</text>
      <rect class="box" :class="log ? 'good' : 'bad'" x="474" y="120" width="190" height="50" rx="6" />
      <text x="488" y="136">後からできた分析の係</text>
      <text class="t-sub" x="488" y="156">{{ log ? 'm1 から全部読める' : '過去の分は、もうない' }}</text>
      <text class="t-sub" x="154" y="150">{{ log ? '読んでも消えない。係ごとに' : '「済んだ」と言うと消える' }}</text>
      <text v-if="log" class="t-sub" x="154" y="168">「どこまで読んだか」を覚える</text>
    </svg>
    <p class="fx-note">{{ log ? '読んでも残るので、別の係が後から同じものを読める。計算を間違えたら、はじめから読み直すこともできる。代わりに、何日分を残すかを決め、区画の数や順番を設計する。' : '1 件の仕事を、だれか 1 人が片付けるのに向いている。失敗した 1 件だけを戻したり、別の箱へ移したりするのも簡単。' }}</p>
  </div>
</template>
