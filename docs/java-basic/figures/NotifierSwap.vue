<script setup lang="ts">
// java-basic/01 全体像:DunningService は Notifier インタフェースだけを知っている。渡す実装を替えても督促処理は変わらない
import { computed, ref } from 'vue'

type Impl = 'mail' | 'rec'
const impl = ref<Impl>('mail')
// 出力は samples/java-basic/01 を実行した結果
const v = computed(() => impl.value === 'mail'
  ? { cls: 'MailNotifier', role: '本番:メールを送る', where: 'コンソール(本当はメールサーバ)', out: 'MAIL to=taro@example.com : 末尾 1234 のカードで再決済してください', box: 'bad' }
  : { cls: 'RecordingNotifier', role: 'テスト:内容を記録するだけ', where: 'fake.sent(リスト)', out: '[hanako@example.com : 払込番号 9876-5432 でお支払いください]', box: 'good' })
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>DunningService に渡す実装</span>
      <div class="fx-seg" role="radiogroup" aria-label="DunningService に渡す実装">
        <button role="radio" :aria-checked="impl === 'mail'" @click="impl = 'mail'">MailNotifier</button>
        <button role="radio" :aria-checked="impl === 'rec'" @click="impl = 'rec'">RecordingNotifier</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="DunningService が Notifier インタフェースを通して、選んだ実装に通知を送り、結果がどこに出るか">
      <defs>
        <marker id="ns-a" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
          <path class="arrowhead" d="M2 1L8 5L2 9" />
        </marker>
      </defs>
      <rect class="box" x="20" y="30" width="180" height="60" rx="8" />
      <text class="t-strong t-mid" x="110" y="52">DunningService</text>
      <text class="t-sub t-mid" x="110" y="72">remind(...)(変わらない)</text>
      <path class="line" d="M200 60 L262 60" marker-end="url(#ns-a)" />
      <text class="t-sub t-mid" x="232" y="22">send(...)</text>

      <rect class="box accent" x="268" y="30" width="160" height="60" rx="8" style="stroke-dasharray: 5 4" />
      <text class="t-strong t-mid" x="348" y="52">Notifier</text>
      <text class="t-sub t-mid" x="348" y="72">interface(約束だけ)</text>
      <path class="line" d="M428 60 L484 60" marker-end="url(#ns-a)" />
      <text class="t-sub t-mid" x="458" y="22">implements</text>

      <g :key="impl" class="swap">
        <rect class="box" :class="v.box" x="490" y="30" width="170" height="60" rx="8" />
        <text class="t-strong t-mid" x="575" y="52">{{ v.cls }}</text>
        <text class="t-sub t-mid" x="575" y="72">{{ v.role }}</text>
        <path class="line" d="M575 90 L575 140" marker-end="url(#ns-a)" />
        <text class="t-sub" x="20" y="160">結果の行き先:{{ v.where }}</text>
        <rect class="box" x="20" y="172" width="640" height="34" rx="6" />
        <text class="t-mono" x="32" y="189">{{ v.out }}</text>
      </g>
      <text class="t-sub" x="20" y="232">DunningService のコードには MailNotifier も RecordingNotifier も出てこない</text>
    </svg>
    <p class="fx-note">
      呼ぶ側はインタフェースだけを知っているので、渡す実装を替えるだけで、本物のメールを送るか、テスト用に記録するかを切り替えられる。
    </p>
  </div>
</template>

<style scoped>
.swap { animation: fade .3s ease }
@keyframes fade { from { opacity: 0 } to { opacity: 1 } }
@media (prefers-reduced-motion: reduce) { .swap { animation: none } }
</style>
