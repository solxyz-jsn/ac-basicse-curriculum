<script setup lang="ts">
// thymeleaf/02 全体像:レイアウトと画面の組み立て。内容は samples/thymeleaf/02/layout.out
import { computed, ref } from 'vue'

const pages = [
  { b: '受注一覧', file: 'orders/list.html', h: '受注一覧', p: '3 件', m: 0 },
  { b: '得意先一覧', file: 'customers/list.html', h: '得意先一覧', p: '12 件', m: 1 }
]
const n = ref(0)
const p = computed(() => pages[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>開く画面</span>
      <div class="fx-seg" role="radiogroup" aria-label="開く画面">
        <button v-for="(x, i) in pages" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 252" role="img" aria-label="画面のファイルが、題名と中身をレイアウトに渡し、1 つの HTML になる様子">
      <text class="t-mono" x="20" y="12">{{ p.file }}</text>
      <rect class="box accent" x="20" y="24" width="220" height="216" rx="8" />
      <text class="t-sub" x="34" y="44">題名</text>
      <text class="t-strong" x="34" y="66">{{ p.b }}</text>
      <text class="t-sub" x="34" y="102">中身(main)</text>
      <rect class="box accent" x="34" y="116" width="192" height="76" rx="5" />
      <text class="t-strong" x="48" y="140">{{ p.h }}</text>
      <text x="48" y="168">{{ p.p }}</text>
      <path class="line accent" d="M244 66 C 290 66 290 34 332 34 m -8 -5 l 8 5 l -8 5" />
      <path class="line accent" d="M244 154 H 332 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mono" x="340" y="12">layout.html</text>
      <rect class="box" x="340" y="24" width="320" height="216" rx="8" />
      <text class="t-accent" x="354" y="42">{{ p.b }} - 受注管理</text>
      <rect class="box" x="354" y="58" width="292" height="34" rx="4" />
      <text :class="p.m === 0 ? 't-strong t-accent' : 't-sub'" x="368" y="75">受注{{ p.m === 0 ? '(今ここ)' : '' }}</text>
      <text :class="p.m === 1 ? 't-strong t-accent' : 't-sub'" x="490" y="75">得意先{{ p.m === 1 ? '(今ここ)' : '' }}</text>
      <rect class="box accent" x="354" y="102" width="292" height="84" rx="5" />
      <text class="t-strong" x="368" y="128">{{ p.h }}</text>
      <text x="368" y="158">{{ p.p }}</text>
      <rect class="box" x="354" y="196" width="292" height="34" rx="4" />
      <text class="t-sub" x="368" y="213">お問い合わせ: 内線 1234</text>
    </svg>
    <p class="fx-note">青いところだけが、画面のファイルから来る。灰色のところは、どの画面でも同じ 1 つのファイルから来る。</p>
  </div>
</template>
