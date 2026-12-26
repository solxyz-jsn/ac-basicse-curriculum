<script setup lang="ts">
// net/01 全体像:TCP の接続の始まり方と、失敗の 2 つの形(拒否と無応答)
// 表示は samples/net/01/ports.sh の出力
import { computed, ref } from 'vue'

type C = 'ok' | 'refused' | 'timeout'
const c = ref<C>('ok')
const d = computed(() => ({
  ok: { back: '受け付けます(SYN/ACK)', msg: 'web (172.28.10.20:80) open', cls: 'good', srv: '80 番で待っている', note: '相手が返事をし、自分がもう一度返すと接続できる。この 3 回のやりとりを 3 ウェイハンドシェイクと呼ぶ。' },
  refused: { back: '受け付けていません(RST)', msg: "can't connect to remote host (172.28.10.20): Connection refused", cls: 'bad', srv: '8081 番では誰も待っていない', note: 'すぐに断りの返事が来る。相手の機械までは届いている。疑うのは、プロセスが止まっているか、ポート番号の間違い。' },
  timeout: { back: '', msg: 'download timed out', cls: 'bad', srv: '届いていない、または返事が戻らない', note: '返事が何も来ないので、時間切れまで待たされる。疑うのは、途中の FW、相手の機械の停止、IP アドレスの間違い。' }
}[c.value]))
const port = computed(() => c.value === 'refused' ? 8081 : 80)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>接続の結果</span>
      <div class="fx-seg" role="radiogroup" aria-label="接続の結果">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">つながる</button>
        <button role="radio" :aria-checked="c === 'refused'" @click="c = 'refused'">拒否される</button>
        <button role="radio" :aria-checked="c === 'timeout'" @click="c = 'timeout'">返事がない</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="自分の PC から web サーバーへ接続を求めたときの、行きと帰りのやりとり">
      <rect class="box accent" x="20" y="10" width="150" height="168" rx="8" />
      <text class="t-strong t-mid" x="95" y="30">pc</text>
      <text class="t-mono t-mid" x="95" y="50">172.28.10.10</text>
      <rect class="box" x="490" y="10" width="170" height="168" rx="8" />
      <text class="t-strong t-mid" x="575" y="30">web</text>
      <text class="t-mono t-mid" x="575" y="50">172.28.10.20</text>

      <text class="t-sub t-mid" x="330" y="64">{{ port }} 番につなぎたい(SYN)</text>
      <path class="line" :class="c === 'timeout' ? 'bad' : ''" :d="c === 'timeout' ? 'M170 80 H 440' : 'M170 80 H 484 m -8 -5 l 8 5 l -8 5'" />
      <path v-if="c === 'timeout'" class="line bad" d="M432 70 L 452 90 M452 70 L 432 90" />
      <template v-if="c !== 'timeout'">
        <text class="t-sub t-mid" :class="c === 'ok' ? 't-good' : 't-bad'" x="330" y="106">{{ d.back }}</text>
        <path class="line" :class="d.cls" d="M490 122 H 176 m 8 -5 l -8 5 l 8 5" />
      </template>
      <text v-else class="t-sub t-mid t-bad" x="330" y="122">返事が来ないまま、時間だけが過ぎる</text>
      <template v-if="c === 'ok'">
        <text class="t-sub t-mid" x="330" y="146">分かりました(ACK)</text>
        <path class="line good" d="M170 160 H 484 m -8 -5 l 8 5 l -8 5" />
      </template>
      <foreignObject x="498" y="76" width="154" height="90"><div class="srv">{{ d.srv }}</div></foreignObject>

      <rect class="box" :class="d.cls" x="20" y="190" width="640" height="38" rx="6" />
      <text class="t-mono" :class="c === 'ok' ? 't-good' : 't-bad'" x="34" y="209">{{ d.msg }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>

<style scoped>
.srv { font-size: 13px; line-height: 1.5; text-align: center; color: var(--vp-c-text-1) }
</style>
