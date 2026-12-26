<script setup lang="ts">
// docker/03 全体像:SIGTERM が届くか。結果は samples/docker/03/stop.out(待つ時間は 10 秒)
import { computed, ref } from 'vue'

const cases = [
  { b: 'java を直接', one: 'java', ok: true, last: 'きれいに終わった', code: 143, sec: '数秒', n: 'Java が 1 番なので、合図を受け取る。新しい注文を断り、処理中のものを終えてから止まる。' },
  { b: 'start.sh から java', one: 'sh', ok: false, last: '起動した', code: 137, sec: '10 秒待って強制', n: 'sh が合図を受け取り、java には伝わらない。10 秒後、処理の途中で突然止められる。' },
  { b: 'start.sh から exec java', one: 'java', ok: true, last: 'きれいに終わった', code: 143, sec: '数秒', n: 'exec を付けると、sh が java に入れ替わる。直すのは、1 つの言葉だけ。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>始め方</span>
      <div class="fx-seg" role="radiogroup" aria-label="始め方">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 196" role="img" aria-label="止める合図が、箱の中の 1 番の仕事とアプリに届くまで">
      <rect class="box" x="12" y="40" width="130" height="50" rx="6" />
      <text class="t-mid t-strong" x="77" y="65">Docker / ECS</text>
      <path class="line accent" d="M146 65 H 254 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid t-accent" style="font-size: 12px" x="200" y="50">SIGTERM</text>
      <rect class="box dash" x="240" y="8" width="428" height="112" rx="8" />
      <text class="t-sub" style="font-size: 12px" x="254" y="24">箱の中</text>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="260" y="40" width="150" height="50" rx="6" />
      <text class="t-mid t-strong" :class="c.ok ? 't-good' : 't-bad'" x="335" y="58">{{ c.one }}</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="335" y="77">1 番の仕事</text>
      <template v-if="!c.ok">
        <path class="line bad dash" d="M414 65 H 500" />
        <path class="line bad" d="M450 58 l 14 14 m 0 -14 l -14 14" />
        <text class="t-mid t-bad" style="font-size: 12px" x="457" y="46">伝えない</text>
        <rect class="box bad" x="506" y="40" width="148" height="50" rx="6" />
        <text class="t-mid t-strong" x="580" y="58">java</text>
        <text class="t-mid t-bad" style="font-size: 12px" x="580" y="77">知らずに動いている</text>
      </template>
      <text v-else class="t-good" x="430" y="65">受け取って、終わる準備をする</text>
      <g v-for="(r, i) in [['止まるまで', c.sec], ['終了コード', String(c.code)], ['最後の記録', c.last]]" :key="r[0]">
        <rect class="box" :class="c.ok ? 'good' : 'bad'" :x="12 + i * 222" y="138" width="212" height="48" rx="6" />
        <text class="t-sub" style="font-size: 12px" :x="26 + i * 222" y="153">{{ r[0] }}</text>
        <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" :x="26 + i * 222" y="172">{{ r[1] }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
