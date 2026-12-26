<script setup lang="ts">
// cicd/03 全体像:同じ jar に、違う設定を渡す。値と結果は samples/cicd/03/envs と expected.txt
import { computed, ref } from 'vue'

const cases = [
  { b: '開発', url: 'localhost', mail: '送らない', from: '(書いていない)', pw: '渡した', ok: true, out: '起動した', n: '送り主(mail.from)がないが、メールを送らない設定なので、困らない。' },
  { b: '検証', url: 'db.staging.example', mail: '送らない', from: 'order@staging.example', pw: '渡した', ok: true, out: '起動した', n: '開発と同じ jar。違うのは、右から渡したものだけ。' },
  { b: '検証(渡し忘れ)', url: 'db.staging.example', mail: '送らない', from: 'order@staging.example', pw: 'ない', ok: false, out: '環境変数 DB_PASSWORD が足りない', n: '起動しないので、リリースの作業中に、その場で気づく。' },
  { b: '本番', url: 'db.production.example', mail: '送る', from: '(書いていない)', pw: '渡した', ok: false, out: 'mail.from が足りない', n: 'メールを送るのに、送り主がない。確かめなければ、最初の注文のメールで失敗していた。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const rows = computed(() => [
  ['DB の場所', c.value.url, false],
  ['メール', c.value.mail, false],
  ['送り主', c.value.from, n.value === 3],
  ['パスワード', c.value.pw, n.value === 2]
] as [string, string, boolean][])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>環境</span>
      <div class="fx-seg" role="radiogroup" aria-label="環境">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="同じ jar と、環境ごとに外から渡す設定、起動の結果">
      <rect class="box accent" x="12" y="50" width="150" height="70" rx="8" />
      <text class="t-strong t-mid" x="87" y="75">app.jar</text>
      <text class="t-sub t-mid" style="font-size: 12px" x="87" y="98">どの環境でも同じ</text>
      <path class="line" d="M250 85 H 170 m 8 -6 l -8 6 l 8 6" />
      <text class="t-sub t-mid" style="font-size: 12px" x="211" y="70">渡す</text>
      <text class="t-sub" style="font-size: 12px" x="258" y="12">環境の設定ファイル</text>
      <rect class="box" x="258" y="24" width="410" height="84" rx="6" />
      <text class="t-sub" style="font-size: 12px" x="560" y="126">リポジトリの外</text>
      <rect class="box dash" x="258" y="114" width="290" height="28" rx="6" />
      <g v-for="(r, i) in rows" :key="r[0]">
        <text class="t-sub" x="274" :y="38 + i * 28 + (i === 3 ? 6 : 0)">{{ r[0] }}</text>
        <text :class="r[2] ? 't-bad t-strong' : ''" x="370" :y="38 + i * 28 + (i === 3 ? 6 : 0)">{{ r[1] }}</text>
      </g>
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="12" y="160" width="656" height="36" rx="6" />
      <text class="t-strong" :class="c.ok ? 't-good' : 't-bad'" x="28" y="178">{{ c.ok ? c.out : `起動しない: ${c.out}` }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
