<script setup lang="ts">
// linux/05 全体像:同じスクリプトでも、誰が起動するかで環境が違う
// 値は samples/linux/05/environment.sh の出力
import { computed, ref } from 'vue'

type R = 'hand' | 'cron' | 'systemd'
const r = ref<R>('hand')
const d = computed(() => ({
  hand: { by: 'ログインした sato', cwd: '/home/sato', path: ['/home/sato/.local/bin', '/home/sato/bin', '/usr/local/bin', '/usr/bin', '…'], local: true, out: '画面', note: 'ログインしたときに設定が読み込まれ、PATH に多くの場所が入っている。ここで動いたことは、ほかの動かし方で動く保証にならない。' },
  cron: { by: 'crond', cwd: '/home/sato', path: ['/usr/bin', '/bin', '/usr/sbin', '/sbin'], local: false, out: '指定しなければ、メールかシステムのログ', note: '/usr/local/bin が PATH にない。そこに入れたコマンドを名前だけで呼ぶと、command not found になる。' },
  systemd: { by: 'systemd', cwd: '/', path: ['/usr/local/sbin', '/usr/local/bin', '/usr/sbin', '/usr/bin'], local: true, out: 'journal(journalctl で見る)', note: '動き始める場所が / になる。./conf/order.conf のような相対パスは、/conf/order.conf を探して失敗する。' }
}[r.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>動かし方</span>
      <div class="fx-seg" role="radiogroup" aria-label="スクリプトの動かし方">
        <button role="radio" :aria-checked="r === 'hand'" @click="r = 'hand'">手で動かす</button>
        <button role="radio" :aria-checked="r === 'cron'" @click="r = 'cron'">cron</button>
        <button role="radio" :aria-checked="r === 'systemd'" @click="r = 'systemd'">systemd</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="選んだ動かし方での、起動する人、動き始める場所、PATH、出力先">
      <rect class="box accent" x="20" y="10" width="150" height="40" rx="6" />
      <text class="t-strong t-mid" x="95" y="30">{{ d.by }}</text>
      <path class="line" d="M170 30 H 214 m -8 -5 l 8 5 l -8 5" />
      <rect class="box" x="220" y="10" width="440" height="40" rx="6" />
      <text class="t-mono t-mid" x="440" y="30">show-env.sh</text>
      <text class="t-sub" x="20" y="78">動き始める場所</text>
      <text class="t-mono" :class="r === 'systemd' ? 't-bad' : ''" x="150" y="78">{{ d.cwd }}</text>
      <text class="t-sub" x="20" y="116">PATH</text>
      <g v-for="(p, i) in d.path" :key="p">
        <rect class="box" :class="p === '/usr/local/bin' ? 'good' : ''" :x="150 + (i > 2 ? i - 3 : i) * 172" :y="i > 2 ? 134 : 102" width="164" height="26" rx="4" />
        <text class="t-mono t-mid" :x="232 + (i > 2 ? i - 3 : i) * 172" :y="i > 2 ? 147 : 115">{{ p }}</text>
      </g>
      <text v-if="!d.local" class="t-sub t-bad" x="330" y="147">/usr/local/bin がない</text>
      <text class="t-sub" x="20" y="188">出力先</text>
      <text x="150" y="188">{{ d.out }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
