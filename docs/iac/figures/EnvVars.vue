<script setup lang="ts">
// iac/03 全体像:samples/iac/03/envs/*.tfvars と envs.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'stg.tfvars', v: ['stg', '1', '3'], ok: true, n: '検証環境は小さく作る。形は本番と同じなので、ここで試したことが本番でも通じる。' },
  { b: 'prod.tfvars', v: ['prod', '4', '30'], ok: true, n: '同じコードに、本番の値を渡す。違いは、この 3 行を見れば全部分かる。' },
  { b: '本番の値を間違えた', v: ['prod', '4', '3'], ok: false, n: '検証環境の値を写し間違えた。変数に付けた条件が、計画の段階で止める。' }
]
const n = ref(2)
const c = computed(() => cases[n.value])
const keys = ['env', 'ap_count', 'backup_days']
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>渡す値</span>
      <div class="fx-seg" role="radiogroup" aria-label="渡す値のファイル">
        <button v-for="(k, i) in cases" :key="k.b" role="radio" :aria-checked="n === i" @click="n = i">{{ k.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="環境ごとの値を、同じコードに渡して環境を作る様子">
      <rect class="box accent" x="16" y="20" width="190" height="112" rx="8" />
      <text class="t-strong" x="30" y="40">環境ごとの値</text>
      <text v-for="(k, i) in keys" :key="k" class="t-mono" :class="!c.ok && i === 2 ? 't-bad' : ''" x="30" :y="66 + i * 22">{{ k }} = {{ c.v[i] }}</text>
      <path class="line" d="M212 76 H 250 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" x="258" y="20" width="176" height="112" rx="8" />
      <text class="t-strong" x="272" y="40">main.tf(1 つだけ)</text>
      <text class="t-sub" x="272" y="70">prod なら</text>
      <text class="t-mono" x="272" y="92">backup_days >= 14</text>
      <path class="line" :class="c.ok ? '' : 'bad'" d="M440 76 H 478 m -7 -5 l 7 5 l -7 5" />
      <rect class="box" :class="c.ok ? 'good' : 'bad'" x="486" y="20" width="178" height="112" rx="8" />
      <template v-if="c.ok">
        <text class="t-strong" x="500" y="40">できる環境</text>
        <text x="500" y="70">AP サーバー {{ c.v[1] }} 台</text>
        <text x="500" y="92">バックアップ {{ c.v[2] }} 日</text>
      </template>
      <template v-else>
        <text class="t-strong t-bad" x="500" y="40">作られない</text>
        <text class="t-sub" x="500" y="70">本番のバックアップは、</text>
        <text class="t-sub" x="500" y="92">14 日以上にする。</text>
      </template>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
