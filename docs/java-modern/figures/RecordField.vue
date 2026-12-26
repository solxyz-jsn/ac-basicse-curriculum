<script setup lang="ts">
// java-modern/03 全体像:項目を足したとき、手書きの equals は直し忘れるが、record は自動で変わる
// 結果は samples/java-modern/03/Main.java の出力(項目が 1 つのときは、どちらも同じ商品なら等しい)
import { ref } from 'vue'

const added = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>在庫を見分ける項目</span>
      <div class="fx-seg" role="radiogroup" aria-label="在庫を見分ける項目">
        <button role="radio" :aria-checked="!added" @click="added = false">商品だけ</button>
        <button role="radio" :aria-checked="added" @click="added = true">倉庫を足す</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 252" role="img" aria-label="手書きのクラスと record で、項目を足したときに equals が比べる項目">
      <g v-for="(k, i) in ['手書きのクラス', 'record']" :key="k">
        <text class="t-strong" :x="20 + i * 330" y="14">{{ k }}</text>
        <rect class="box" :x="20 + i * 330" y="28" width="310" height="122" rx="8" />
        <text class="t-sub" :x="34 + i * 330" y="46">項目</text>
        <text class="t-mono" :x="130 + i * 330" y="46">productId{{ added ? ', warehouse' : '' }}</text>
        <text class="t-sub" :x="34 + i * 330" y="72">equals</text>
        <text class="t-mono" :class="added ? (i ? 't-good' : 't-bad') : ''" :x="130 + i * 330" y="72">productId{{ added && i ? ', warehouse' : '' }}</text>
        <text class="t-sub" :x="34 + i * 330" y="98">hashCode</text>
        <text class="t-mono" :class="added ? (i ? 't-good' : 't-bad') : ''" :x="130 + i * 330" y="98">productId{{ added && i ? ', warehouse' : '' }}</text>
        <text class="t-sub" :x="34 + i * 330" y="130">{{ i ? '項目から自動で作られる' : '自分で書いた。自分で直す' }}</text>
      </g>
      <text class="t-sub" x="20" y="172">比べる 2 つ</text>
      <text class="t-mono" x="110" y="172">{{ added ? '(P01, 東京) と (P01, 大阪)' : '(P01) と (P01)' }}</text>
      <rect class="box" :class="added ? 'bad' : 'good'" x="20" y="192" width="310" height="48" rx="6" />
      <text class="t-strong" :class="added ? 't-bad' : 't-good'" x="34" y="216">{{ added ? 'true(別の在庫が、同じものになる)' : 'true(同じ在庫)' }}</text>
      <rect class="box good" x="350" y="192" width="310" height="48" rx="6" />
      <text class="t-strong t-good" x="364" y="216">{{ added ? 'false(別の在庫)' : 'true(同じ在庫)' }}</text>
    </svg>
    <p class="fx-note">{{ added ? '手書きのほうは、倉庫を足したのに equals を直し忘れている。エラーは出ず、Map のキーにすると、東京と大阪の在庫が混ざる。' : 'はじめは、どちらも正しく動く。「倉庫を足す」に切り替えると差が出る。' }}</p>
  </div>
</template>
