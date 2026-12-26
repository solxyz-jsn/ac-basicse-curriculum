<script setup lang="ts">
// aws/02 全体像:VPC の中で、どこまで届くか。結果は samples/aws/02/expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '利用者 → ALB', ok: true, n: 'ALB の門番は、だれからでも 443 番を通す。外から始まる通信が届くのは、ここだけ。' },
  { b: '利用者 → DB', ok: false, n: '非公開のサブネットには、外からの道がない。門番の設定をまちがえて全部に開けても、まだ届かない。' },
  { b: 'ALB → DB', ok: false, n: '道はある。でも、DB の門番はアプリからしか通さない。返事がなく、時間切れになる。' },
  { b: 'アプリ → DB', ok: true, n: '同じ VPC の中で道があり、DB の門番も、アプリからの 5432 番を許している。' },
  { b: 'アプリ → 外の API', ok: true, n: 'NAT ゲートウェイを通って出る。返事は戻ってくるが、外から始めることはできない。' }
]
const paths = [
  'M92 96 H 188',
  'M48 118 V 196 H 400',
  'M290 122 V 196 H 536',
  'M480 122 V 150 H 594 V 170',
  'M480 74 V 40 H 310 M190 40 H 92'
]
const n = ref(1)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>通信</span>
      <div class="fx-seg" role="radiogroup" aria-label="通信">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 246" role="img" aria-label="VPC の公開と非公開のサブネット、ALB、アプリ、DB、NAT ゲートウェイ">
      <rect class="box" x="150" y="8" width="520" height="230" rx="8" />
      <text class="t-sub" style="font-size: 12px" x="162" y="228">VPC 10.0.0.0/16</text>
      <rect class="box dash" x="168" y="16" width="190" height="200" rx="6" />
      <text class="t-sub" style="font-size: 12px" x="178" y="146">公開サブネット</text>
      <rect class="box dash" x="404" y="16" width="256" height="200" rx="6" />
      <text class="t-sub t-end" style="font-size: 12px" x="650" y="30">非公開サブネット</text>
      <rect class="box" x="8" y="22" width="80" height="36" rx="6" />
      <text class="t-mid" style="font-size: 13px" x="48" y="40">外の API</text>
      <rect class="box" x="8" y="78" width="80" height="36" rx="6" />
      <text class="t-mid" style="font-size: 13px" x="48" y="96">利用者</text>
      <path class="line" :class="c.ok ? 'good' : 'bad'" :d="paths[n]" />
      <rect class="box" :class="n === 4 ? 'good' : ''" x="194" y="24" width="112" height="32" rx="6" />
      <text class="t-mid" style="font-size: 13px" x="250" y="40">NAT</text>
      <rect class="box" :class="n === 0 ? 'good' : ''" x="194" y="74" width="112" height="46" rx="6" />
      <text class="t-mid t-strong" x="250" y="89">ALB</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="250" y="108">門番: 443</text>
      <rect class="box" x="424" y="74" width="112" height="46" rx="6" />
      <text class="t-mid t-strong" x="480" y="89">アプリ</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="480" y="108">門番: ALB から</text>
      <rect class="box" :class="n === 3 ? 'good' : n === 2 ? 'bad' : ''" x="540" y="172" width="112" height="40" rx="6" />
      <text class="t-mid t-strong" x="596" y="184">DB</text>
      <text class="t-mid t-sub" style="font-size: 12px" x="596" y="201">門番: アプリから</text>
      <path v-if="n === 0" class="line good" d="M182 90 l 8 6 l -8 6" />
      <path v-if="n === 3" class="line good" d="M588 162 l 6 8 l 6 -8" />
      <path v-if="n === 4" class="line good" d="M100 34 l -8 6 l 8 6" />
      <g v-if="!c.ok">
        <path class="line bad" :d="n === 1 ? 'M394 189 l 14 14 m 0 -14 l -14 14' : 'M529 189 l 14 14 m 0 -14 l -14 14'" />
        <text class="t-bad t-mid halo" style="font-size: 13px" :x="n === 1 ? 318 : 474" y="178">{{ n === 1 ? '道がない' : '門番で止まる' }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
