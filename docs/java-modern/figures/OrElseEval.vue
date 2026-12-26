<script setup lang="ts">
// java-modern/02:orElse の引数は、値があっても先に計算される
// 動く・動かないは samples/java-modern/02/Main.java と、C02 に変えて実行した結果
import { ref } from 'vue'

const has = ref(true)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>メールアドレス</span>
      <div class="fx-seg" role="radiogroup" aria-label="メールアドレスの有無">
        <button role="radio" :aria-checked="has" @click="has = true">登録あり(C01)</button>
        <button role="radio" :aria-checked="!has" @click="has = false">登録なし(C02)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 150" role="img" aria-label="orElse と orElseGet で、defaultMail が呼ばれるかどうか">
      <text class="t-sub" x="300" y="12">DB を読む defaultMail()</text>
      <text class="t-sub" x="510" y="12">結果</text>
      <text class="t-mono" x="20" y="46">.orElse(defaultMail())</text>
      <rect class="box" :class="has ? 'bad' : 'good'" x="290" y="28" width="196" height="36" rx="6" />
      <text class="t-strong" :class="has ? 't-bad' : 't-good'" x="304" y="46">{{ has ? '動く(結果は捨てる)' : '動く' }}</text>
      <text class="t-mono" x="20" y="104">.orElseGet(Main::defaultMail)</text>
      <rect class="box" :class="has ? '' : 'good'" x="290" y="86" width="196" height="36" rx="6" />
      <text class="t-strong" :class="has ? '' : 't-good'" x="304" y="104">{{ has ? '動かない' : '動く' }}</text>
      <text class="t-mono" x="510" y="46">{{ has ? 'sato@example.com' : 'info@example.com' }}</text>
      <text class="t-mono" x="510" y="104">{{ has ? 'sato@example.com' : 'info@example.com' }}</text>
    </svg>
    <p class="fx-note">{{ has ? '結果は同じなので、テストでは気づきにくい。一覧の 1,000 件で呼べば、使わない検索が 1,000 回走る。' : '値がないときは、どちらも同じ動きになる。' }}</p>
  </div>
</template>
