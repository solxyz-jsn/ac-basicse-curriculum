<script setup lang="ts">
// jvm/03 全体像:samples/jvm/03/hang.txt を samples/jvm/03/Main.java で集計した結果
import { ref } from 'vue'

const group = ref(true)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ダンプの読み方</span>
      <div class="fx-seg" role="radiogroup" aria-label="ダンプの読み方">
        <button role="radio" :aria-checked="!group" @click="group = false">1 本ずつ読む</button>
        <button role="radio" :aria-checked="group" @click="group = true">誰が誰を待つかでまとめる</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" aria-label="5 本のスレッドの状態と、鍵を待つ関係">
      <template v-if="!group">
        <g v-for="i in 5" :key="i">
          <rect class="box" x="16" :y="8 + (i - 1) * 42" width="648" height="34" rx="6" />
          <text class="t-mono" x="30" :y="25 + (i - 1) * 42">web-{{ i }}</text>
          <text class="t-mono" x="110" :y="25 + (i - 1) * 42">{{ i === 1 ? 'TIMED_WAITING (sleeping)' : 'BLOCKED (on object monitor)' }}</text>
          <text class="t-mono" x="360" :y="25 + (i - 1) * 42">{{ i === 1 ? 'Hang.callRateApi(Hang.java:32)' : 'Hang.currentRate(Hang.java:26)' }}</text>
        </g>
      </template>
      <template v-else>
        <g v-for="i in 4" :key="i">
          <rect class="box bad" x="16" :y="12 + (i - 1) * 50" width="150" height="38" rx="6" />
          <text class="t-mid t-bad" x="91" :y="31 + (i - 1) * 50">web-{{ i + 1 }}(待つ)</text>
          <path class="line bad" :d="`M170 ${31 + (i - 1) * 50} L 252 ${92 + i * 6}`" />
        </g>
        <rect class="box" x="256" y="76" width="120" height="62" rx="8" />
        <text class="t-strong t-mid" x="316" y="98">為替の鍵</text>
        <text class="t-sub t-mid" x="316" y="120">Hang.java:26</text>
        <path class="line good" d="M380 107 H 424" />
        <rect class="box accent" x="428" y="76" width="110" height="62" rx="8" />
        <text class="t-strong t-mid" x="483" y="98">web-1</text>
        <text class="t-sub t-mid" x="483" y="120">鍵を持つ</text>
        <path class="line accent" d="M542 107 H 570 m -7 -5 l 7 5 l -7 5" />
        <rect class="box bad" x="576" y="76" width="96" height="62" rx="8" />
        <text class="t-strong t-mid t-bad" x="624" y="98">為替の API</text>
        <text class="t-sub t-mid" x="624" y="120">返事がない</text>
        <text class="t-sub" x="256" y="180">真犯人は、BLOCKED の 4 本ではなく、</text>
        <text class="t-sub" x="256" y="200">鍵を持ったまま外部を待っている 1 本</text>
      </template>
    </svg>
    <p class="fx-note">{{ group ? '同じ場所で止まっているものをまとめ、待っている鍵を誰が持っているかをたどる。行き着いた先が、調べるべき場所。' : '本数の多い BLOCKED に目が行くが、並べただけでは原因が分からない。実際のダンプには、これが 200 本並ぶ。' }}</p>
  </div>
</template>
