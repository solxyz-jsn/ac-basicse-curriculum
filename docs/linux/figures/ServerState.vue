<script setup lang="ts">
// linux/02 全体像:サーバーの状態によって、どのコマンドのどの値が変わるか
// 値は samples/linux/02 の normal.out・cpu.out・disk.out(8 コアの環境)
import { computed, ref } from 'vue'

type S = 'ok' | 'cpu' | 'disk'
const s = ref<S>('ok')
const cpu = computed(() => s.value === 'cpu' ? 12.9 : 0)
const disk = computed(() => s.value === 'disk' ? 100 : 3)
const rows = computed(() => [
  { cmd: 'top', name: 'CPU 全体', pct: cpu.value, v: `${cpu.value.toFixed(1)} %`, sub: s.value === 'cpu' ? 'monthly-report.sh だけで 100.0 %(1 コア分)' : '目立つプロセスはない', bad: s.value === 'cpu' },
  { cmd: 'free -h', name: 'メモリ', pct: 9, v: '空き 10Gi / 11Gi', sub: 'available の列を見る', bad: false },
  { cmd: 'df -h', name: 'ディスク', pct: disk.value, v: `${disk.value} %`, sub: s.value === 'disk' ? '/var/log/order の空きが 0' : '/var/log/order', bad: s.value === 'disk' }
])
const act = computed(() => s.value !== 'disk')
const note = computed(() => ({
  ok: 'ふだんの値を知っておくと、異常に気づける。新しいサーバーを担当したら、まず正常なときの値を控える。',
  cpu: 'サービスは active のまま。全体の 12.9 % は小さく見えるが、8 コアのうち 1 コアを使い切っている。プロセスごとの値まで見る。',
  disk: 'ログを書けなくなり、受注アプリが止まった。CPU とメモリだけを見ていると、「異常なし」と報告してしまう。'
}[s.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>サーバーの状態</span>
      <div class="fx-seg" role="radiogroup" aria-label="サーバーの状態">
        <button role="radio" :aria-checked="s === 'ok'" @click="s = 'ok'">正常</button>
        <button role="radio" :aria-checked="s === 'cpu'" @click="s = 'cpu'">終わらない処理がある</button>
        <button role="radio" :aria-checked="s === 'disk'" @click="s = 'disk'">ディスクがいっぱい</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 218" role="img" aria-label="top、free、df の値と、受注アプリのサービスの状態">
      <g v-for="(r, i) in rows" :key="r.cmd">
        <text class="t-mono" x="20" :y="20 + i * 54">{{ r.cmd }}</text>
        <text class="t-sub" x="20" :y="38 + i * 54">{{ r.name }}</text>
        <rect class="box" x="110" :y="10 + i * 54" width="250" height="28" rx="4" />
        <rect class="box" :class="r.bad ? 'bad' : 'good'" x="110" :y="10 + i * 54" :width="Math.max(r.pct * 2.5, 3)" height="28" rx="4" />
        <text class="t-strong" :class="r.bad ? 't-bad' : ''" x="376" :y="17 + i * 54">{{ r.v }}</text>
        <text class="t-sub" x="376" :y="36 + i * 54">{{ r.sub }}</text>
      </g>
      <rect class="box" :class="act ? 'good' : 'bad'" x="20" y="174" width="640" height="36" rx="6" />
      <text class="t-mono" x="34" y="192">systemctl is-active order</text>
      <text class="t-strong t-end" :class="act ? 't-good' : 't-bad'" x="646" y="192">{{ act ? 'active' : 'failed' }}</text>
    </svg>
    <p class="fx-note">{{ note }}</p>
  </div>
</template>
