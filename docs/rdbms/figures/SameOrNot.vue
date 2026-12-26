<script setup lang="ts">
// rdbms/03 全体像:同じ文字と見なすか。結果は samples/rdbms/03/compare.out(MySQL の側は、似た比べ方を PostgreSQL で作ったもの)
import { computed, ref } from 'vue'

const pairs = [
  { a: 'abc', b: 'ABC', s: true, w: '大文字と小文字', n: 'ログイン ID なら、区別しないほうが親切なことが多い。パスワードなら、区別しないと困る。' },
  { a: 'ハハ', b: 'パパ', s: true, w: '濁点と半濁点', n: '「ハハ」を探して「パパ」が出る。一意の列なら、「ハハ」がいると「パパ」を登録できない。' },
  { a: 'びよういん', b: 'ビヨウイン', s: true, w: 'ひらがなとカタカナ', n: '読みの検索では、打ち方がまちまちでも見つかるので、助かる。' },
  { a: '佐藤', b: '斎藤', s: false, w: '別の漢字', n: '別の字は、どちらでも別のもの。どこまでを同じと見るかの話で、何でも同じになるわけではない。' }
]
const n = ref(1)
const p = computed(() => pairs[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>比べる組</span>
      <div class="fx-seg" role="radiogroup" aria-label="比べる組">
        <button v-for="(x, i) in pairs" :key="x.a" role="radio" :aria-checked="n === i" @click="n = i">{{ x.a }} / {{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 178" role="img" aria-label="2 つの文字を、2 通りの決まりで比べた結果">
      <rect class="box" x="150" y="10" width="150" height="44" rx="6" />
      <text class="t-strong t-mid" x="225" y="32">{{ p.a }}</text>
      <rect class="box" x="380" y="10" width="150" height="44" rx="6" />
      <text class="t-strong t-mid" x="455" y="32">{{ p.b }}</text>
      <text class="t-sub t-mid" x="340" y="70">違い: {{ p.w }}</text>
      <rect class="box" :class="p.s ? 'accent' : ''" x="20" y="88" width="310" height="82" rx="6" />
      <text class="t-sub" x="36" y="108">MySQL のはじめの設定に似た比べ方</text>
      <text class="t-strong" :class="p.s ? 't-accent' : ''" style="font-size: 18px" x="36" y="142">{{ p.s ? '同じ' : '違う' }}</text>
      <text class="t-sub t-end" x="314" y="142">{{ p.s ? '両方は登録できない' : '両方を登録できる' }}</text>
      <rect class="box" x="350" y="88" width="310" height="82" rx="6" />
      <text class="t-sub" x="366" y="108">PostgreSQL のはじめの設定</text>
      <text class="t-strong" style="font-size: 18px" x="366" y="142">違う</text>
      <text class="t-sub t-end" x="644" y="142">両方を登録できる</text>
    </svg>
    <p class="fx-note">{{ p.n }}</p>
  </div>
</template>
