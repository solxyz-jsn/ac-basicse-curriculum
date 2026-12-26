<script setup lang="ts">
// db-design/02 全体像:打ち間違い SHIPED を入れたときの結果。samples/db-design/02 の status.out と code_master.out
import { computed, ref } from 'vue'

const ways = [
  { b: 'ただの文字', stop: 3, who: 'だれも止めない', add: '何もしなくても入る', name: 'プログラムの中', n: '数か月後、「出荷済の件数が合わない」と言われて気づく。' },
  { b: 'CHECK', stop: 1, who: 'DB が、登録のときに断る', add: '表の定義を変える', name: 'プログラムの中', n: '値が少なく、めったに変わらないものに向く。表を見るだけで、入る値が分かる。' },
  { b: '区分ごとの表', stop: 1, who: 'DB が、登録のときに断る', add: '1 行足す', name: '区分の表', n: '名前や並び順も一緒に持てる。画面の選択肢も、この表から作れる。' },
  { b: 'コードマスタ', stop: 2, who: '別の区分の値だと、止まらない', add: '1 行足す', name: 'コードマスタ', n: '受注の状態に、支払方法の「3: 手形」が入っても通る。種類まで確かめる外部キーが書けない。' }
]
const n = ref(0)
const w = computed(() => ways[n.value])
const cls = computed(() => w.value.stop === 1 ? 'good' : 'bad')
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>持ち方</span>
      <div class="fx-seg" role="radiogroup" aria-label="区分の持ち方">
        <button v-for="(x, i) in ways" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="打ち間違えた値が、DB で止まるか、表に入ってしまうか">
      <rect class="box" x="20" y="14" width="150" height="50" rx="6" />
      <text class="t-sub t-mid" x="95" y="29">打ち間違えた値</text>
      <text class="t-mono t-mid" x="95" y="49">{{ n === 3 ? "'3'" : "'SHIPED'" }}</text>
      <path class="line" d="M174 39 H 222 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="cls" x="230" y="14" width="200" height="50" rx="6" />
      <text class="t-strong t-mid" :class="w.stop === 1 ? 't-good' : 't-bad'" x="330" y="39">{{ w.stop === 1 ? '断る' : '通す' }}</text>
      <path class="line" :class="w.stop === 1 ? 'dash' : 'bad'" d="M434 39 H 482 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="w.stop === 1 ? '' : 'bad'" x="490" y="14" width="170" height="50" rx="6" />
      <text class="t-mid" :class="w.stop === 1 ? 't-sub' : 't-bad'" x="575" y="39">{{ w.stop === 1 ? '表は正しいまま' : '誤った値が残る' }}</text>
      <g v-for="(r, i) in [['気づくのは', w.who], ['値を足すには', w.add], ['名前がある場所', w.name]]" :key="r[0]">
        <text class="t-sub" x="20" :y="94 + i * 26">{{ r[0] }}</text>
        <text x="150" :y="94 + i * 26">{{ r[1] }}</text>
      </g>
    </svg>
    <p class="fx-note">{{ w.n }}</p>
  </div>
</template>
