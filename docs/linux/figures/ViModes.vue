<script setup lang="ts">
// linux/04 全体像:vi はモードによって、同じキーの働きが変わる
import { computed, ref } from 'vue'

type M = 'normal' | 'insert' | 'cmd'
const m = ref<M>('normal')
const label: Record<M, string> = { normal: 'ノーマル', insert: '挿入', cmd: 'コマンドライン' }
const d = computed(() => ({
  normal: { x: 'カーソルの 1 文字を消す', i: '挿入モードに移る', colon: 'コマンドラインに移る', bar: '(何も出ない)', note: '開いた直後はこのモード。キーは命令として働くので、文字は入らない。迷ったら Esc を押して、ここに戻る。' },
  insert: { x: '文字 x が入る', i: '文字 i が入る', colon: '文字 : が入る', bar: '-- INSERT --', note: '文字を入力するモード。画面の一番下に -- INSERT -- と出る。「:wq」と打って本文に入ってしまうのは、Esc を押し忘れているため。' },
  cmd: { x: ':x(保存して終わる)になる', i: '命令の一部になる', colon: '命令の一部になる', bar: ':wq', note: '保存や終了の命令を打つモード。画面の一番下に打った命令が出る。Enter で実行、Esc で取りやめ。' }
}[m.value]))
const box: Record<M, number> = { insert: 20, normal: 250, cmd: 480 }
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>今のモード</span>
      <div class="fx-seg" role="radiogroup" aria-label="vi のモード">
        <button v-for="k in (['normal', 'insert', 'cmd'] as M[])" :key="k" role="radio" :aria-checked="m === k" @click="m = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 222" role="img" aria-label="vi の 3 つのモードの移り方と、選んだモードで x、i、コロンのキーを押したときの働き">
      <g v-for="k in (['insert', 'normal', 'cmd'] as M[])" :key="k">
        <rect class="box" :class="m === k ? 'accent' : ''" :x="box[k]" y="16" width="180" height="56" rx="8" />
        <text class="t-strong t-mid" :class="m === k ? 't-accent' : ''" :x="box[k] + 90" y="44">{{ label[k] }}</text>
      </g>
      <path class="line" d="M250 34 H 204 m 8 -5 l -8 5 l 8 5 M200 56 H 246 m -8 -5 l 8 5 l -8 5 M430 34 H 476 m -8 -5 l 8 5 l -8 5 M480 56 H 434 m 8 -5 l -8 5 l 8 5" />
      <text class="t-mono t-mid" x="225" y="20">i A o</text>
      <text class="t-mono t-mid" x="225" y="74">Esc</text>
      <text class="t-mono t-mid" x="455" y="20">:</text>
      <text class="t-mono t-mid" x="455" y="74">Esc</text>
      <g v-for="(r, i) in [['x', d.x], ['i', d.i], [':', d.colon]]" :key="r[0]">
        <rect class="box" x="20" :y="96 + i * 30" width="30" height="24" rx="4" />
        <text class="t-mono t-mid" x="35" :y="108 + i * 30">{{ r[0] }}</text>
        <text x="62" :y="108 + i * 30">を押すと → {{ r[1] }}</text>
      </g>
      <text class="t-sub t-end" x="660" y="108">画面の一番下の表示</text>
      <text class="t-mono t-end t-accent" x="660" y="132">{{ d.bar }}</text>
      <text class="t-sub" x="20" y="204">困ったとき: Esc を押してから、:q! Enter で、保存せずに終われる</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
