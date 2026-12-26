<script setup lang="ts">
// net/03 全体像:名前を IP アドレスに変える順番。hosts ファイルに書いてあれば、DNS には聞かない
// 結果は samples/net/03 の lookup.sh と hosts.sh の出力
import { computed, ref } from 'vue'

type C = 'ok' | 'hosts' | 'typo'
const c = ref<C>('ok')
const d = computed(() => ({
  ok: { name: 'web', hosts: 'web の行はない', hc: '', dns: '172.28.10.20', dc: 'good', res: '172.28.10.20 に接続 → トップページ', rc: 'good', note: 'hosts ファイルになければ DNS サーバーに聞き、返ってきた IP アドレスに接続する。' },
  hosts: { name: 'web', hosts: '172.28.10.30 web', hc: 'bad', dns: '聞かれない', dc: '', res: '172.28.10.30 に接続 → Connection refused', rc: 'bad', note: 'hosts ファイルに古い行が残っていると、DNS が正しくても使われない。nslookup は DNS にだけ聞くので、正しい答えが表示されてしまう。' },
  typo: { name: 'wbe', hosts: 'wbe の行はない', hc: '', dns: 'NXDOMAIN(そんな名前はない)', dc: 'bad', res: "bad address 'wbe'", rc: 'bad', note: '名前が見つからないので、接続は始まってもいない。FW やサーバーを調べる前に、名前を疑う。' }
}[c.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>状況</span>
      <div class="fx-seg" role="radiogroup" aria-label="名前解決の状況">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">正しく引ける</button>
        <button role="radio" :aria-checked="c === 'hosts'" @click="c = 'hosts'">hosts に古い行がある</button>
        <button role="radio" :aria-checked="c === 'typo'" @click="c = 'typo'">名前を間違えた</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="アプリが、hosts ファイル、DNS サーバーの順に名前を調べ、得られた IP アドレスに接続する流れ">
      <rect class="box accent" x="20" y="30" width="150" height="70" rx="6" />
      <text class="t-strong t-mid" x="95" y="52">アプリ</text>
      <text class="t-mono t-mid" x="95" y="78">http://{{ d.name }}/</text>
      <path class="line" d="M170 65 H 214 m -8 -5 l 8 5 l -8 5" />
      <rect class="box" :class="d.hc" x="216" y="30" width="190" height="70" rx="6" />
      <text class="t-strong t-mid" x="311" y="52">1. /etc/hosts</text>
      <text class="t-mono t-mid" x="311" y="78">{{ d.hosts }}</text>
      <path class="line" :class="c === 'hosts' ? 'dash' : ''" d="M406 65 H 450 m -8 -5 l 8 5 l -8 5" />
      <g :opacity="c === 'hosts' ? 0.5 : 1">
        <rect class="box" :class="d.dc" x="452" y="30" width="208" height="70" rx="6" />
        <text class="t-strong t-mid" x="556" y="52">2. DNS サーバー</text>
        <text class="t-mono t-mid" x="556" y="78">{{ d.dns }}</text>
      </g>
      <path class="line" :class="d.rc" :d="c === 'hosts' ? 'M311 100 V 148 m -5 -8 l 5 8 l 5 -8' : 'M556 100 V 148 m -5 -8 l 5 8 l 5 -8'" />
      <rect class="box" :class="d.rc" x="20" y="150" width="640" height="42" rx="6" />
      <text class="t-mono" :class="c === 'ok' ? 't-good' : 't-bad'" x="34" y="171">{{ d.res }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
