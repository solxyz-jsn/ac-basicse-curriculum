<script setup lang="ts">
// spring-core/07 全体像:場面ごとの health と liveness。1 つ目と 2 つ目は samples/spring-core/07/actuator.out
import { computed, ref } from 'vue'

const scenes = [
  { b: 'すべて正常', app: 'good', wh: 'good', health: '200 UP', live: '200 UP', a1: '何もしない', a2: '何もしない', n: 'health は、アプリと、つながる相手のすべてが UP のときに UP になる。' },
  { b: '倉庫が落ちた', app: 'good', wh: 'bad', health: '503 DOWN', live: '200 UP', a1: '倉庫の担当に連絡する', a2: '再起動しない', n: 'アプリは元気なので、再起動しても直らない。人に知らせて、倉庫を直してもらう。' },
  { b: 'アプリが止まった', app: 'bad', wh: 'good', health: '返事がない', live: '返事がない', a1: '開発の担当に連絡する', a2: '再起動する', n: '返事が来ないことも、答えの 1 つ。まず自動で起動し直し、原因はログから調べる。' }
]
const n = ref(1)
const s = computed(() => scenes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>場面</span>
      <div class="fx-seg" role="radiogroup" aria-label="アプリと相手の状態">
        <button v-for="(x, i) in scenes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="監視と、自動で再起動する仕組みが、それぞれ何を見て何をするか">
      <rect class="box" :class="s.app" x="270" y="66" width="150" height="60" rx="8" />
      <text class="t-strong t-mid" x="345" y="96">受注アプリ</text>
      <path class="line" :class="s.wh === 'bad' ? 'bad' : ''" d="M424 96 H 512" />
      <rect class="box" :class="s.wh" x="516" y="66" width="144" height="60" rx="8" />
      <text class="t-mid" x="588" y="96">倉庫システム</text>
      <path class="line" d="M214 42 L 262 76 m -10 -2 l 10 2 l -3 -10" />
      <path class="line" d="M214 152 L 262 116 m -4 10 l 4 -10 l -10 2" />
      <rect class="box" x="20" y="8" width="190" height="78" rx="6" />
      <text class="t-strong" x="32" y="25">監視</text>
      <text class="t-mono" style="font-size: 12px" x="32" y="47">health: {{ s.health }}</text>
      <text class="t-sub" x="32" y="69">→ {{ s.a1 }}</text>
      <rect class="box" x="20" y="108" width="190" height="78" rx="6" />
      <text class="t-strong" x="32" y="125">自動の再起動</text>
      <text class="t-mono" style="font-size: 12px" x="32" y="147">liveness: {{ s.live }}</text>
      <text class="t-sub" x="32" y="169">→ {{ s.a2 }}</text>
    </svg>
    <p class="fx-note">{{ s.n }}</p>
  </div>
</template>
