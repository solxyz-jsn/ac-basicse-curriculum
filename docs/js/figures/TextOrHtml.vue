<script setup lang="ts">
// js/01:同じ入力でも、innerHTML は HTML として読み、textContent は文字として入れる
// 結果は samples/js/01/check.out
import { ref } from 'vue'

const safe = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>画面への入れ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="画面への入れ方">
        <button role="radio" :aria-checked="!safe" @click="safe = false">HTML として入れる</button>
        <button role="radio" :aria-checked="safe" @click="safe = true">textContent</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 172" role="img" aria-label="タグを含む商品名を入力したとき、画面で起きること">
      <text class="t-sub" x="20" y="12">商品名に入力された文字</text>
      <rect class="box" x="20" y="24" width="640" height="34" rx="4" />
      <text class="t-mono" x="34" y="41">&lt;img src=x onerror="…プログラム…"&gt;</text>
      <path class="line" d="M340 62 V 90 m -5 -7 l 5 7 l 5 -7" />
      <text class="t-mono" x="354" y="77">{{ safe ? 'td.textContent = product' : 'td.innerHTML = product' }}</text>
      <rect class="box" :class="safe ? 'good' : 'bad'" x="20" y="96" width="640" height="64" rx="6" />
      <text class="t-strong" :class="safe ? 't-good' : 't-bad'" x="34" y="116">{{ safe ? '入力したとおりの文字が、表に出る' : '画像の部品ができ、プログラムが動く' }}</text>
      <text class="t-sub" x="34" y="140">{{ safe ? 'タグは、ただの文字として扱われる' : '見ている人の権限で、画面の書き換えや、情報の持ち出しができてしまう' }}</text>
    </svg>
    <p class="fx-note">{{ safe ? '利用者が入力した値や、API から届いた値は、必ずこちらで入れる。' : 'この商品名が DB に保存されると、一覧を開いた全員の画面で動く。クロスサイトスクリプティング(XSS)と呼ばれる攻撃。' }}</p>
  </div>
</template>
