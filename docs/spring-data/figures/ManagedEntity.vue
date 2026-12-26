<script setup lang="ts">
// spring-data/02 全体像:変更が保存されるとき。samples/spring-data/02/run.out の A001(あり)と A003(なし)
import { computed, ref } from 'vue'

const tx = ref(true)
const steps = computed(() => [
  { t: 'findById', s: 'SELECT が出る', c: '' },
  { t: 'order.ship()', s: 'SQL は出ない', c: 'accent' },
  { t: 'メソッドの終わり', s: tx.value ? '写しと比べて、UPDATE' : '何も起きない', c: tx.value ? 'good' : 'bad' }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>@Transactional</span>
      <div class="fx-seg" role="radiogroup" aria-label="トランザクションの有無">
        <button role="radio" :aria-checked="tx" @click="tx = true">あり</button>
        <button role="radio" :aria-checked="!tx" @click="tx = false">なし</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 232" role="img" aria-label="処理の流れと、手元のオブジェクト、JPA の写し、DB の値">
      <g v-for="(s, i) in steps" :key="s.t">
        <rect class="box" :class="s.c" :x="20 + i * 222" y="8" width="196" height="52" rx="6" />
        <text class="t-mid" :class="s.c ? 't-' + s.c : ''" :x="118 + i * 222" y="26">{{ s.t }}</text>
        <text class="t-sub t-mid" :x="118 + i * 222" y="46">{{ s.s }}</text>
        <path v-if="i < 2" class="line" :d="`M${219 + i * 222} 34 H ${238 + i * 222} m -6 -5 l 6 5 l -6 5`" />
      </g>
      <text class="t-strong" x="20" y="88">終わった後の状態</text>
      <rect class="box accent" x="20" y="104" width="196" height="62" rx="6" />
      <text class="t-sub" x="34" y="122">手元のオブジェクト</text>
      <text class="t-mono t-accent" x="34" y="146">SHIPPED</text>
      <rect class="box" :class="tx ? '' : 'dash'" x="242" y="104" width="196" height="62" rx="6" />
      <text class="t-sub" x="256" y="122">JPA が持つ、読んだときの写し</text>
      <text :class="tx ? 't-mono' : 't-sub'" x="256" y="146">{{ tx ? 'RECEIVED' : 'もう持っていない' }}</text>
      <rect class="box" :class="tx ? 'good' : 'bad'" x="464" y="104" width="196" height="62" rx="6" />
      <text class="t-sub" x="478" y="122">DB の値</text>
      <text class="t-mono" :class="tx ? 't-good' : 't-bad'" x="478" y="146">{{ tx ? 'SHIPPED' : 'RECEIVED' }}</text>
      <path v-if="tx" class="line accent" d="M118 170 V 184 H 340 V 172" />
      <text v-if="tx" class="t-accent t-mid halo" x="229" y="184">違う</text>
      <rect class="box" :class="tx ? 'good' : 'bad'" x="20" y="198" width="640" height="30" rx="6" />
      <text class="t-strong" :class="tx ? 't-good' : 't-bad'" x="36" y="213">{{ tx ? 'save を呼んでいないのに、保存された' : '変えたのに、保存されていない。エラーも出ない' }}</text>
    </svg>
    <p class="fx-note">{{ tx ? '写しと違うところを見つけて、JPA が UPDATE を作る。だから、表示のためだけに値を変えてはいけない。' : 'findById が終わった時点で、覚えておく場所が消えた。手元のオブジェクトは、ただの Java のオブジェクトになっている。' }}</p>
  </div>
</template>
