<script setup lang="ts">
// thymeleaf/01 全体像:データごとにできる HTML。samples/thymeleaf/01/list.out と同じ変換(0 件、記号を含む名前)
import { computed, ref } from 'vue'

const cases = [
  { b: 'ふつうの 2 件', data: ['"青葉商事"', '"若松工業"'], html: ['<tr><td>青葉商事</td></tr>', '<tr><td>若松工業</td></tr>'], n: '<tr> が、データの数だけ繰り返された。見本の文字は消えている。' },
  { b: '0 件', data: ['(空の一覧)'], html: ['<p>条件に合う受注はありません</p>'], n: 'th:unless の付いた表は、丸ごと出ない。代わりに、th:if の付いた文が出る。' },
  { b: '記号を含む名前', data: ['"A&B <商会>"'], html: ['<tr><td>A&amp;B &lt;商会&gt;</td></tr>'], n: 'タグと間違えられる記号が、安全な書き方に変わった。画面には、元の「A&B <商会>」のまま見える。' }
]
const tpl = ['<p th:if="${orders.isEmpty()}">…ありません</p>', '<table th:unless="${orders.isEmpty()}">', '  <tr th:each="order : ${orders}">', '    <td th:text="${order.customer()}">見本の会社</td>']
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>渡すデータ</span>
      <div class="fx-seg" role="radiogroup" aria-label="テンプレートに渡すデータ">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 254" role="img" aria-label="テンプレートとデータから、ブラウザーに届く HTML ができる様子">
      <text class="t-sub" x="20" y="12">テンプレート(list.html)</text>
      <rect class="box" x="20" y="22" width="420" height="100" rx="6" />
      <text v-for="(t, i) in tpl" :key="i" class="t-mono" x="32" :y="39 + i * 22" style="white-space: pre">{{ t }}</text>
      <text class="t-sub" x="460" y="12">データ(model の orders)</text>
      <rect class="box accent" x="460" y="22" width="200" height="100" rx="6" />
      <text v-for="(d, i) in c.data" :key="d" class="t-mono" x="474" :y="46 + i * 26">{{ d }}</text>
      <path class="line" d="M340 126 V 150 m -5 -7 l 5 7 l 5 -7" />
      <text class="t-sub" x="20" y="166">ブラウザーに届く HTML</text>
      <rect class="box good" x="20" y="178" width="640" height="66" rx="6" />
      <text v-for="(h, i) in c.html" :key="h" class="t-mono" x="32" :y="(c.html.length === 1 ? 211 : 199) + i * 26">{{ h }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
