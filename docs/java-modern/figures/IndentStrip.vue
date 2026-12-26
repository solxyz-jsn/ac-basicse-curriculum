<script setup lang="ts">
// java-modern/05 全体像:閉じる """ の位置で、取り除かれる字下げと、最後の改行が決まる
// 文字列の中身は samples/java-modern/05/Main.java の出力(·= 空白、⏎ = 改行)
import { computed, ref } from 'vue'

type P = 'same' | 'left' | 'tail'
const p = ref<P>('same')
const names: Record<P, string> = { same: '文字とそろえる', left: '文字より左', tail: '最後の行に続ける' }
const CW = 9
const X = 20
const d = computed(() => ({
  same: { cut: 8, close: 8, out: ['FROM·orders⏎', '··WHERE·id·=·?⏎'], note: '一番左にある行(ここでは FROM と閉じる """)までの空白が取り除かれる。行どうしの字下げの差は残る。' },
  left: { cut: 4, close: 4, out: ['····FROM·orders⏎', '······WHERE·id·=·?⏎'], note: '閉じる """ も、一番左を決める行に数えられる。4 つ左に置いたので、中身に空白が 4 つ残る。' },
  tail: { cut: 8, close: -1, out: ['FROM·orders⏎', '··WHERE·id·=·?'], note: '字下げの扱いは変わらない。違うのは、最後に改行が付かないこと。' }
}[p.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>閉じる """ の位置</span>
      <div class="fx-seg" role="radiogroup" aria-label="閉じる引用符の位置">
        <button v-for="n in (['same', 'left', 'tail'] as P[])" :key="n" role="radio" :aria-checked="p === n" @click="p = n">{{ names[n] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 176" role="img" aria-label="ソースコードの字下げのうち取り除かれる範囲と、できあがる文字列">
      <text class="t-strong" x="20" y="14">ソースコード</text>
      <rect class="box" x="20" y="28" width="330" height="116" rx="6" />
      <rect class="box bad" :x="X" y="62" :width="d.cut * CW" height="76" />
      <text class="t-mono" :x="X + 36" y="46">String s = """</text>
      <text class="t-mono" :x="X + 8 * CW + 4" y="74">FROM orders</text>
      <text class="t-mono" :x="X + 10 * CW + 4" y="100">WHERE id = ?{{ p === 'tail' ? '""";' : '' }}</text>
      <text v-if="d.close >= 0" class="t-mono t-accent" :x="X + d.close * CW + 4" y="126">""";</text>
      <text class="t-sub t-bad" x="20" y="162">赤い範囲が取り除かれる</text>
      <path class="line" d="M358 86 H 384 m -7 -5 l 7 5 l -7 5" />
      <text class="t-strong" x="392" y="14">できあがる文字列</text>
      <rect class="box good" x="392" y="28" width="268" height="116" rx="6" />
      <text v-for="(o, i) in d.out" :key="i" class="t-mono" x="406" :y="74 + i * 26">{{ o }}</text>
      <text class="t-sub" x="392" y="162">· は空白、⏎ は改行</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
