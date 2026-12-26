<script setup lang="ts">
// java-modern/03:record が持つのは「リストの場所」。外でリストを変えると、record の中身も変わる
// 値は samples/java-modern/03/Main.java の出力
import { ref } from 'vue'

const copy = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>リストの受け取り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="リストの受け取り方">
        <button role="radio" :aria-checked="!copy" @click="copy = false">そのまま持つ</button>
        <button role="radio" :aria-checked="copy" @click="copy = true">List.copyOf で写す</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 168" role="img" aria-label="record と外の変数が、同じリストを指すか、別のリストを指すか">
      <rect class="box" x="20" y="20" width="170" height="44" rx="6" />
      <text class="t-mono" x="34" y="42">ids(外の変数)</text>
      <rect class="box accent" x="20" y="104" width="170" height="44" rx="6" />
      <text class="t-mono" x="34" y="126">{{ copy ? 'Cart' : 'SharedCart' }}(record)</text>
      <path class="line" d="M194 42 H 322 m -7 -5 l 7 5 l -7 5" />
      <path v-if="copy" class="line good" d="M194 126 H 322 m -7 -5 l 7 5 l -7 5" />
      <path v-else class="line bad" d="M194 126 L 322 56 m -8 -1 l 8 1 l -4 8" />
      <rect class="box" :class="copy ? '' : 'bad'" x="328" y="20" width="332" height="44" rx="6" />
      <text class="t-mono" x="342" y="42">P01, P02, P99</text>
      <text class="t-sub t-end" x="648" y="42">あとから P99 を足した</text>
      <template v-if="copy">
        <rect class="box good" x="328" y="104" width="332" height="44" rx="6" />
        <text class="t-mono" x="342" y="126">P01, P02</text>
        <text class="t-sub t-end" x="648" y="126">変更できない写し</text>
      </template>
    </svg>
    <p class="fx-note">{{ copy ? '作ったときの中身のまま。外から何をしても変わらない。' : 'record の項目は書き換えられないが、「同じリストを指し続ける」という意味でしかない。リストの中身は、外から変えられる。' }}</p>
  </div>
</template>
