<script setup lang="ts">
// html-css/04 全体像:Tab で移る順番。div のボタンには届かない
// 順番は samples/html-css/04/check.out
import { computed, ref } from 'vue'

const good = ref(false)
const parts = [
  { t: '本文へ移る', x: 20, y: 26, w: 110, only: true },
  { t: '受注検索', x: 150, y: 26, w: 90 },
  { t: '出荷', x: 260, y: 26, w: 70 },
  { t: '数量の入力欄', x: 20, y: 96, w: 150 },
  { t: '保存', x: 190, y: 96, w: 70, button: true },
  { t: '受注を取り消す', x: 280, y: 96, w: 130, button: true }
]
const order = computed(() => good.value ? [0, 1, 2, 3, 4, 5] : [1, 2, 3])
const at = (i: number) => order.value.indexOf(i) + 1
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>画面の作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="画面の作り方">
        <button role="radio" :aria-checked="!good" @click="good = false">div のボタン</button>
        <button role="radio" :aria-checked="good" @click="good = true">button</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 190" role="img" aria-label="受注詳細の画面で、Tab を押すたびに選ばれる部品の順番">
      <g v-for="(p, i) in parts" :key="p.t">
        <template v-if="good || !p.only">
          <rect class="box" :class="at(i) ? 'good' : 'bad'" :x="p.x" :y="p.y" :width="p.w" height="36" rx="5" />
          <text class="t-mid" :x="p.x + p.w / 2" :y="p.y + 18">{{ p.t }}</text>
          <text v-if="at(i)" class="t-strong t-good" :x="p.x" :y="p.y - 11">{{ at(i) }}</text>
          <text v-else class="t-sub t-bad" :x="p.x" :y="p.y - 11">届かない</text>
        </template>
      </g>
      <rect class="box" x="440" y="26" width="220" height="106" rx="6" />
      <text class="t-sub" x="454" y="44">キーボードだけの人は</text>
      <text class="t-strong" :class="good ? 't-good' : 't-bad'" x="454" y="70">{{ good ? '保存できる' : '保存できない' }}</text>
      <text class="t-strong" :class="good ? 't-good' : 't-bad'" x="454" y="94">{{ good ? '取り消せる' : '取り消せない' }}</text>
      <text class="t-sub" x="454" y="118">今いる場所の枠: {{ good ? '見える' : '見えない' }}</text>
      <text class="t-mono" x="20" y="168">{{ good ? '<button type="submit">保存</button>' : '<div class="button" id="save">保存</div>' }}</text>
    </svg>
    <p class="fx-note">{{ good ? '番号は Tab を押した順番。button と a は、書いた順に届き、Enter や Space で動く。' : '入力はできるのに、保存ができない。マウスで試している限り、この不具合には気づけない。' }}</p>
  </div>
</template>
