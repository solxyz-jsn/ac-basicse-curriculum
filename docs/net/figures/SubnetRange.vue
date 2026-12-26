<script setup lang="ts">
// net/02 全体像:プレフィックス長を変えると、同じネットワークに入る範囲が変わる
import { computed, ref } from 'vue'

const p = ref(24)
const me = 130
const hosts = [10, 100, 140, 180, 200]
const size = computed(() => 2 ** (32 - p.value))
const lo = computed(() => Math.floor(me / size.value) * size.value)
const hi = computed(() => lo.value + size.value - 1)
const x = (n: number) => 20 + n * 2.5
const same = (n: number) => n >= lo.value && n <= hi.value
const mask = computed(() => `255.255.255.${256 - size.value}`)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>自分の設定</span>
      <div class="fx-seg" role="radiogroup" aria-label="プレフィックス長">
        <button v-for="n in [24, 25, 26, 27]" :key="n" role="radio" :aria-checked="p === n" @click="p = n">192.168.10.130/{{ n }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 188" role="img" aria-label="192.168.10.0 から 255 までのうち、自分と同じネットワークに入る範囲と、ほかの機械の位置">
      <text class="t-mono" x="20" y="14">192.168.10.0</text>
      <text class="t-mono t-end" x="660" y="14">192.168.10.255</text>
      <rect class="box" x="20" y="28" width="640" height="44" rx="4" />
      <rect class="box good" :x="x(lo)" y="28" :width="size * 2.5" height="44" rx="4" />
      <path class="line accent" :d="`M${x(me)} 28 V 72`" />
      <text class="t-strong t-mid t-accent" :x="x(me)" y="14">自分 .130</text>
      <g v-for="h in hosts" :key="h">
        <circle class="box" :class="same(h) ? 'good' : 'bad'" :cx="x(h)" cy="50" r="7" />
        <path class="line dash" :d="`M${x(h)} 58 V 90`" />
        <text class="t-mono t-mid" :x="x(h)" y="102">.{{ h }}</text>
        <text class="t-sub t-mid" :class="same(h) ? 't-good' : 't-bad'" :x="x(h)" y="120">{{ same(h) ? '直接' : 'GW 経由' }}</text>
      </g>
      <text x="20" y="150">サブネットマスク {{ mask }}</text>
      <text class="t-end" x="660" y="150">機械に使えるアドレス {{ size - 2 }} 個</text>
      <text x="20" y="174">ネットワークアドレス .{{ lo }}</text>
      <text class="t-end" x="660" y="174">ブロードキャストアドレス .{{ hi }}</text>
    </svg>
    <p class="fx-note">
      緑の範囲が、自分と同じネットワーク。範囲の中の相手には直接送り、外の相手にはデフォルトゲートウェイ(GW)に任せる。/{{ p }} は「先頭の {{ p }} ビットが同じなら同じネットワーク」という意味。
    </p>
  </div>
</template>
