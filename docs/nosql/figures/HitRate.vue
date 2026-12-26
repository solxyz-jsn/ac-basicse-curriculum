<script setup lang="ts">
// nosql/03 全体像:samples/nosql/03/Main.java(1 秒に 1,000 回、DB の上限 400 回)と expected.txt
import { computed, ref } from 'vue'

const rates = [0, 50, 90, 99]
const n = ref(2)
const hit = computed(() => rates[n.value])
const toDb = computed(() => (1000 * (100 - hit.value)) / 100)
const ms = ['50.0', '26.0', '6.0', '1.5']
const w = (v: number) => v * 0.48
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>キャッシュに当たる割合</span>
      <div class="fx-seg" role="radiogroup" aria-label="キャッシュに当たる割合">
        <button v-for="(r, i) in rates" :key="r" role="radio" :aria-checked="n === i" @click="n = i">{{ r === 0 ? '使わない' : r + '%' }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="DB に届く回数を、ふだんと、キャッシュが止まったときで比べた図">
      <text x="16" y="42">ふだん</text>
      <rect class="box" :class="toDb <= 400 ? 'good' : 'bad'" x="150" y="26" :width="Math.max(w(toDb), 3)" height="32" rx="3" />
      <text class="halo" :x="158 + w(toDb) > 560 ? 540 : 158 + w(toDb)" y="42">{{ toDb }} 回 / 秒</text>
      <text x="16" y="94">キャッシュが停止</text>
      <rect class="box bad" x="150" y="78" :width="w(1000)" height="32" rx="3" />
      <text class="halo" x="540" y="94">1000 回 / 秒</text>
      <line class="line dash" :x1="150 + w(400)" :x2="150 + w(400)" y1="16" y2="118" />
      <text class="t-sub t-mid" :x="150 + w(400)" y="130">DB の上限 400 回</text>
      <text class="t-strong" :class="toDb <= 400 ? 't-good' : 't-bad'" x="16" y="154">平均の応答 {{ ms[n] }} ミリ秒。DB は{{ toDb <= 400 ? '足りる' : 'あふれる' }}</text>
    </svg>
    <p class="fx-note">{{ hit === 0 ? 'キャッシュなしでは、DB があふれる。ここで初めて、入れる理由ができる。' : hit === 50 ? '半分当たっても、まだ足りない。何を置けば当たる割合が上がるかを、先に調べる。' : '速くなり、DB も足りる。ただし、キャッシュが止まった瞬間に、DB へ ' + 1000 / toDb + ' 倍の量が押し寄せる。よく効くほど、止まったときの落差が大きい。' }}</p>
  </div>
</template>
