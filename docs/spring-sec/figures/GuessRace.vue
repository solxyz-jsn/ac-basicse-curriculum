<script setup lang="ts">
// spring-sec/04 全体像:試すのにかかる時間の計算。1 回の時間は、書いた人の PC で HashDemo full を動かした値
// SHA-256 は 100 万回で 0.127 秒、BCrypt(強さ 10)は 1 回 0.057 秒。専用の機械を使う攻撃者は、もっと速い
import { computed, ref } from 'vue'

const users = 50000
const words = 1000000
const modes = [
  { b: 'そのまま', sum: 0, calc: '計算しなくてよい', same: 'パスワードが、そのまま読める', t: '0 秒', c: 'bad', n: '漏れた瞬間に、全員のパスワードが分かる。同じものを使っている、ほかのサービスにも入られる。' },
  { b: 'SHA-256', sum: words * 0.127e-6, calc: '100 万回(1 回計算すれば、全員と比べられる)', same: '同じパスワードの人は、同じ文字になる', t: '約 0.1 秒', c: 'bad', n: '「元に戻せない」ことは、守りにならない。攻撃者は戻さずに、順に試して比べる。' },
  { b: 'BCrypt(強さ 10)', sum: words * users * 0.057, calc: '100 万回 × 5 万人分(人ごとに計算し直す)', same: '同じパスワードでも、人ごとに違う文字になる', t: '約 90 年', c: 'good', n: '1 人だけを狙っても、約 16 時間かかる。知らせて、決め直してもらう時間ができる。' }
]
const n = ref(1)
const m = computed(() => modes[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>保存の仕方</span>
      <div class="fx-seg" role="radiogroup" aria-label="パスワードの保存の仕方">
        <button v-for="(x, i) in modes" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="漏れた値の例と、攻撃者が行う計算の量と時間">
      <text class="t-sub" x="20" y="14">漏れた DB(佐藤と鈴木は、同じパスワード)</text>
      <g v-for="(u, i) in ['佐藤', '鈴木']" :key="u">
        <rect class="box" :class="m.c" x="20" :y="28 + i * 38" width="400" height="32" rx="5" />
        <text x="34" :y="44 + i * 38">{{ u }}</text>
        <text class="t-mono" :class="'t-' + m.c" x="84" :y="44 + i * 38">{{ n === 0 ? 'sato-pass' : n === 1 ? 'bb4b00ad6c2dbfb6…' : i ? '$2a$10$(鈴木だけの値)…' : '$2a$10$(佐藤だけの値)…' }}</text>
      </g>
      <text class="t-sub" x="436" y="44" style="font-size: 12px">{{ m.same.slice(0, 16) }}</text>
      <text class="t-sub" x="436" y="64" style="font-size: 12px">{{ m.same.slice(16) }}</text>
      <text class="t-sub" x="20" y="122">攻撃者の計算</text>
      <text x="120" y="122">{{ m.calc }}</text>
      <rect class="box" :class="m.c" x="20" y="138" width="640" height="40" rx="6" />
      <text class="t-strong" :class="'t-' + m.c" x="36" y="158">全部を試すのに: {{ m.t }}</text>
      <text class="t-sub t-end" x="644" y="158">ふつうの PC 1 台、1 つずつ計算した場合</text>
    </svg>
    <p class="fx-note">{{ m.n }}</p>
  </div>
</template>
