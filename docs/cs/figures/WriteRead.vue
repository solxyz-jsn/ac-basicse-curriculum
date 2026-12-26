<script setup lang="ts">
// cs/02 全体像:ファイルに入るのはバイトだけ。書いた側と違う決まりで読むと、化ける
// バイトと読んだ結果は、Java 21 の "東京".getBytes(...) と new String(...) で取った値
import { computed, ref } from 'vue'

const cases = [
  { b: 'UTF-8 → UTF-8', w: 'UTF-8', r: 'UTF-8', bytes: ['E6', '9D', 'B1', 'E4', 'BA', 'AC'], out: [{ t: '東', n: 3 }, { t: '京', n: 3 }], ok: true, note: '同じ決まりで読めば、元の文字に戻る。' },
  { b: 'UTF-8 → MS932', w: 'UTF-8', r: 'MS932', bytes: ['E6', '9D', 'B1', 'E4', 'BA', 'AC'], out: [{ t: '譚', n: 2 }, { t: 'ｱ', n: 1 }, { t: '莠', n: 2 }, { t: 'ｬ', n: 1 }], ok: false, note: '3 バイトで 1 文字のところを、2 バイトや 1 バイトで区切ってしまう。「譚」「莠」や半角カナが並んだら、この組み合わせ。' },
  { b: 'MS932 → UTF-8', w: 'MS932', r: 'UTF-8', bytes: ['93', '8C', '8B', '9E'], out: [{ t: '�', n: 1 }, { t: '�', n: 1 }, { t: '�', n: 1 }, { t: '�', n: 1 }], ok: false, note: 'UTF-8 としてあり得ないバイトなので、「読めなかった」という印(U+FFFD)に置き換わる。' }
]
const n = ref(1)
const c = computed(() => cases[n.value])
const pos = computed(() => {
  let at = 0
  return c.value.out.map(o => { const x = at; at += o.n; return { ...o, x } })
})
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>書く → 読む</span>
      <div class="fx-seg" role="radiogroup" aria-label="書いた文字コードと読んだ文字コード">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 206" role="img" aria-label="東京という文字がバイトになり、選んだ文字コードで読み直されるまで">
      <text class="t-sub" x="20" y="28">書いた文字</text>
      <g v-for="(ch, i) in ['東', '京']" :key="ch">
        <rect class="box" :x="180 + i * (c.bytes.length / 2) * 76" y="10" :width="(c.bytes.length / 2) * 76 - 8" height="36" rx="5" />
        <text class="t-strong t-mid" :x="176 + (i + 0.5) * (c.bytes.length / 2) * 76" y="28">{{ ch }}</text>
      </g>
      <text class="t-sub t-accent" x="20" y="62">{{ c.w }} で書く ↓</text>
      <text class="t-sub" x="20" y="98">ファイルの中身</text>
      <g v-for="(b, i) in c.bytes" :key="i">
        <rect class="box accent" :x="180 + i * 76" y="80" width="68" height="36" rx="3" />
        <text class="t-mono t-mid" :x="214 + i * 76" y="98">{{ b }}</text>
      </g>
      <text class="t-sub" :class="c.ok ? 't-good' : 't-bad'" x="20" y="134">{{ c.r }} で読む ↓</text>
      <text class="t-sub" x="20" y="172">読んだ文字</text>
      <g v-for="(o, i) in pos" :key="n + '-' + i">
        <rect class="box" :class="c.ok ? 'good' : 'bad'" :x="180 + o.x * 76" y="154" :width="o.n * 76 - 8" height="36" rx="5" />
        <text class="t-strong t-mid" :x="176 + (o.x + o.n / 2) * 76" y="172">{{ o.t }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ c.note }}</p>
  </div>
</template>
