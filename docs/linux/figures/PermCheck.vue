<script setup lang="ts">
// linux/01 全体像:同じファイルでも、誰が開くかで使われる権限の組が変わる
// 値と結果は samples/linux/01/permission.sh の出力
import { computed, ref } from 'vue'

type U = 'root' | 'sato' | 'tanaka'
const u = ref<U>('sato')
const d = computed(() => ({
  root: { group: 'root', hit: 0, why: '所有者なので', r: true, w: true, note: 'root は所有者なので rw-。なお root は、権限の表示にかかわらず、ほとんどのファイルを読み書きできる。' },
  sato: { group: 'sato, app', hit: 1, why: 'app グループの一員なので', r: true, w: false, note: '所有者ではないが、app グループに入っている。読めるが、書き込むと Permission denied になる。' },
  tanaka: { group: 'tanaka', hit: 2, why: 'どちらでもないので', r: false, w: false, note: '所有者でもグループの一員でもない。1 文字も許されていないので、読むこともできない。' }
}[u.value]))
const sets = [{ p: 'rw-', n: '所有者(root)' }, { p: 'r--', n: 'グループ(app)' }, { p: '---', n: 'その他の人' }]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>開く人</span>
      <div class="fx-seg" role="radiogroup" aria-label="ファイルを開く人">
        <button v-for="n in (['root', 'sato', 'tanaka'] as U[])" :key="n" role="radio" :aria-checked="u === n" @click="u = n">{{ n }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 228" role="img" aria-label="order.conf の権限 rw-r----- のうち、選んだ人に使われる 3 文字と、読み書きの結果">
      <text class="t-mono" x="20" y="14">-rw-r----- 1 root app  /opt/order/conf/order.conf</text>
      <g v-for="(s, i) in sets" :key="s.n">
        <rect class="box" :class="d.hit === i ? 'accent' : ''" :x="20 + i * 218" y="32" width="204" height="62" rx="6" />
        <text class="t-strong t-mid" :class="d.hit === i ? 't-accent' : ''" :x="122 + i * 218" y="52">{{ s.p }}</text>
        <text class="t-sub t-mid" :x="122 + i * 218" y="76">{{ s.n }}</text>
      </g>
      <path class="line accent" :d="`M${122 + d.hit * 218} 130 V 98 m -5 8 l 5 -8 l 5 8`" />
      <rect class="box accent" :x="20 + d.hit * 218" y="130" width="204" height="44" rx="6" />
      <text class="t-strong t-mid" :x="122 + d.hit * 218" y="145">{{ u }}</text>
      <text class="t-sub t-mid" :x="122 + d.hit * 218" y="163">グループ: {{ d.group }}</text>
      <rect class="box" :class="d.r ? 'good' : 'bad'" x="20" y="188" width="313" height="34" rx="6" />
      <text class="t-strong t-mid" :class="d.r ? 't-good' : 't-bad'" x="176" y="205">読む: {{ d.r ? 'できる' : 'Permission denied' }}</text>
      <rect class="box" :class="d.w ? 'good' : 'bad'" x="347" y="188" width="313" height="34" rx="6" />
      <text class="t-strong t-mid" :class="d.w ? 't-good' : 't-bad'" x="503" y="205">書く: {{ d.w ? 'できる' : 'Permission denied' }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
