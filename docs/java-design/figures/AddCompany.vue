<script setup lang="ts">
// java-design/02 全体像:運送会社が増えたとき。計算は samples/java-design/02/Main.java
import { ref } from 'vue'

const n = ref(0)
const opts = ['if で分ける', '部品に分ける']
const notes = [
  '同じメソッドを直すので、A と B の行も、壊していないかを試し直す。同じ if が別の場所にもあれば、そこも直す。',
  '新しい部品を 1 つ作り、選ぶ表に 1 行足す。A と B の計算には、手を触れない。'
]
const rows = [
  { c: 'A', t: '800 円 + 1 kg ごとに 50 円', d: 0 }, { c: 'B', t: '900 円。離島は 1,500 円', d: 0 }, { c: 'C', t: '一律 1,000 円', d: 1 }
]
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="作り方">
        <button v-for="(x, i) in opts" :key="x" role="radio" :aria-checked="n === i" @click="n = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="C 社を足すときに、変わる場所と試し直す場所">
      <rect v-if="n === 0" class="box bad" x="20" y="10" width="640" height="142" rx="8" />
      <text class="t-sub" :class="n === 0 ? 't-bad' : ''" x="36" y="28">{{ n === 0 ? 'feeBefore メソッド(1 つを直す)' : '会社ごとの部品' }}</text>
      <g v-for="(r, i) in rows" :key="r.c">
        <rect class="box" :class="r.d ? 'accent' : n === 0 ? 'bad' : ''" x="36" :y="42 + i * 36" width="330" height="30" rx="4" />
        <text class="t-strong" :class="r.d ? 't-accent' : ''" x="50" :y="57 + i * 36">{{ r.c }}</text>
        <text :class="r.d ? 't-accent' : ''" style="font-size: 13px" x="80" :y="57 + i * 36">{{ r.t }}</text>
        <rect class="box" :class="r.d ? 'accent' : n === 0 ? 'bad' : 'good'" x="384" :y="42 + i * 36" width="260" height="30" rx="4" />
        <text class="t-mid" :class="r.d ? 't-accent' : n === 0 ? 't-bad' : 't-good'" x="514" :y="57 + i * 36">{{ r.d ? '足した。試す' : n === 0 ? '触っていないが、試し直す' : '変わらない。試し直さない' }}</text>
      </g>
      <rect class="box" :class="n === 0 ? 'bad' : 'good'" x="20" y="164" width="640" height="36" rx="6" />
      <text class="t-strong" :class="n === 0 ? 't-bad' : 't-good'" x="36" y="182">{{ n === 0 ? '試す会社: 3 社(次に増えたら 4 社)' : '試す会社: 1 社(次に増えても 1 社)' }}</text>
    </svg>
    <p class="fx-note">{{ notes[n] }}</p>
  </div>
</template>
