<script setup lang="ts">
// ai-assist/04 全体像:依頼に書き足すと、決まっていないことが減る。題材は samples/ai-assist/04 の出荷予定日
import { computed, ref } from 'vue'

const qs = [
  { q: '土日や休業日はどう数えるか', by: 1 }, { q: '15 時以降の受注はどうするか', by: 1 },
  { q: '休みの日に来た受注はどうするか', by: 1 }, { q: 'メソッドの形と、使う型', by: 2 },
  { q: 'ライブラリーを足してよいか', by: 2 }, { q: '15:00 ちょうどは、どちらか', by: 3 }
]
const levels = [
  { b: '一言だけ', n: '「受注日時から出荷予定日を計算するメソッドを書いて」。6 つとも AI が決める。しかも、決めたことを教えてくれるとは限らない。' },
  { b: '+ 設計書の決まり', n: '業務の決まりが伝わった。形やライブラリーは、まだ AI の好みになる。' },
  { b: '+ 規約', n: 'チームのコードに合う形になった。「以降」に 15:00 ちょうどを含むかは、言葉だけでは取り違えが残る。' },
  { b: '+ 確かめ方の例', n: '「15:00 → 12/10」の 1 行で、取り違えようがなくなった。この例は、返ってきたコードの確認にも使える。' }
]
const n = ref(0)
const open = computed(() => qs.filter(q => q.by > n.value).length)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>依頼の中身</span>
      <div class="fx-seg" role="radiogroup" aria-label="依頼に書くこと">
        <button v-for="(x, i) in levels" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="出荷予定日の計算で、依頼に書かれていることと、AI が決めてしまうこと">
      <g v-for="(q, i) in qs" :key="q.q">
        <rect class="box" :class="q.by <= n ? 'good' : 'bad'" :x="20 + (i % 2) * 324" :y="8 + Math.floor(i / 2) * 44" width="316" height="36" rx="5" />
        <text :class="q.by <= n ? 't-good' : 't-bad'" :x="34 + (i % 2) * 324" :y="26 + Math.floor(i / 2) * 44">{{ q.by <= n ? '○' : '?' }} {{ q.q }}</text>
      </g>
      <text class="t-strong" x="20" y="166">AI が想像で決めること: {{ open }}</text>
    </svg>
    <p class="fx-note">{{ levels[n].n }}</p>
  </div>
</template>
