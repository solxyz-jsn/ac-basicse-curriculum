<script setup lang="ts">
// net/01:4 つの階層が、それぞれ何を宛先として付けるか
import { ref } from 'vue'

const layers = [
  { n: 'アプリケーション層', p: 'HTTP、DNS', add: 'GET /orders', who: '何をしてほしいか', tool: 'ブラウザ、curl、アプリのログ' },
  { n: 'トランスポート層', p: 'TCP、UDP', add: '宛先ポート 80', who: 'その機械の、どのプロセスか', tool: 'nc、netstat、ss' },
  { n: 'インターネット層', p: 'IP', add: '宛先 172.28.10.20', who: 'どの機械か', tool: 'ping、traceroute、ip route' },
  { n: 'ネットワークインターフェース層', p: 'イーサネット、Wi-Fi', add: '宛先 MAC アドレス', who: '次に渡す、隣の機器はどれか', tool: 'ケーブル、リンクランプ、ip link' }
]
const s = ref(0)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>見る階層</span>
      <div class="fx-seg" role="radiogroup" aria-label="見る階層">
        <button v-for="(l, i) in layers" :key="l.n" role="radio" :aria-checked="s === i" @click="s = i">{{ l.p }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="HTTP のリクエストを、TCP、IP、イーサネットの順に包み、それぞれの階層が宛先を付け足す様子">
      <g v-for="i in [3, 2, 1, 0]" :key="i">
        <rect class="box" :class="s === i ? 'accent' : ''" :x="20 + (3 - i) * 150" :y="10 + (3 - i) * 10" :width="640 - (3 - i) * 160" :height="122 - (3 - i) * 20" rx="6" />
        <text class="t-sub" :x="32 + (3 - i) * 150" y="62">{{ layers[i].p.split('、')[0] }}</text>
        <text class="t-mono" :x="32 + (3 - i) * 150" y="82">{{ layers[i].add }}</text>
      </g>
      <text class="t-strong" x="20" y="154">{{ layers[s].n }}</text>
      <text x="20" y="176">決めること:{{ layers[s].who }}</text>
      <text class="t-sub t-end" x="660" y="176">調べる道具:{{ layers[s].tool }}</text>
    </svg>
    <p class="fx-note">アプリの要求を、下の階層が順に宛先を付けて包む。受け取った側は、外側から順に開けていく。下の階層が届いていなければ、上の階層をいくら調べても原因は見つからない。</p>
  </div>
</template>
