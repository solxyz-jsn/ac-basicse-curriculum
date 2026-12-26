<script setup lang="ts">
// tx/04 全体像:鍵を取る順番。samples/tx/04 の deadlock.out(9 と 9)と same_order.out(8 と 8)
import { ref } from 'vue'

const same = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>B の更新の順</span>
      <div class="fx-seg" role="radiogroup" aria-label="B が更新する順番">
        <button role="radio" :aria-checked="!same" @click="same = false">A と逆(P002 → P001)</button>
        <button role="radio" :aria-checked="same" @click="same = true">A と同じ(P001 → P002)</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 226" role="img" aria-label="A と B が、2 つの行の鍵を持ち、待っている関係">
      <rect class="box accent" x="20" y="68" width="110" height="50" rx="8" />
      <text class="t-strong t-mid" x="75" y="93">A</text>
      <rect class="box" x="275" y="10" width="130" height="50" rx="8" />
      <text class="t-strong t-mid" x="340" y="35">P001 の行</text>
      <rect class="box" x="275" y="126" width="130" height="50" rx="8" />
      <text class="t-strong t-mid" x="340" y="151">P002 の行</text>
      <rect class="box accent" x="550" y="68" width="110" height="50" rx="8" />
      <text class="t-strong t-mid" x="605" y="93">B</text>
      <path class="line good" d="M271 38 L 134 80" />
      <text class="t-good t-mid halo" x="200" y="48">持っている</text>
      <path class="line" :class="same ? 'good' : 'bad'" d="M134 106 L 271 148 m -10 2 l 10 -2 l -8 -8" />
      <text class="t-mid halo" :class="same ? 't-good' : 't-bad'" x="200" y="140">{{ same ? '取れる' : '待つ' }}</text>
      <template v-if="!same">
        <path class="line good" d="M409 148 L 546 106" />
        <text class="t-good t-mid halo" x="480" y="140">持っている</text>
      </template>
      <path class="line" :class="same ? 'dash' : 'bad'" d="M546 80 L 409 38 m 10 -2 l -10 2 l 8 8" />
      <text class="t-mid halo" :class="same ? 't-sub' : 't-bad'" x="480" y="48">待つ</text>
      <rect class="box" :class="same ? 'good' : 'bad'" x="20" y="184" width="640" height="36" rx="6" />
      <text class="t-strong" :class="same ? 't-good' : 't-bad'" x="36" y="202">{{ same ? 'A が終われば、B が進む。両方とも成功する' : '待ちが輪になった。DB が片方を取り消す' }}</text>
    </svg>
    <p class="fx-note">{{ same ? 'B は、P002 の鍵を取る前に P001 で待つ。だから、A の邪魔をしない。' : 'A → P002 → B → P001 → A と、矢印をたどると元に戻る。この輪が、デッドロックの形。' }}</p>
  </div>
</template>
