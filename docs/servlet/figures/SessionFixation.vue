<script setup lang="ts">
// servlet/02:ログインの前後で番号を変えないと、先に番号を知っていた人も入れてしまう
// changeSessionId の有無で動かした結果(番号は短くした例)
import { ref } from 'vue'

const change = ref(false)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>ログインしたとき</span>
      <div class="fx-seg" role="radiogroup" aria-label="ログインしたときのセッション ID の扱い">
        <button role="radio" :aria-checked="!change" @click="change = false">番号を変えない</button>
        <button role="radio" :aria-checked="change" @click="change = true">番号を変える</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="攻撃者が用意した番号で利用者がログインした後、攻撃者が同じ番号を送った結果">
      <rect class="box" x="20" y="10" width="640" height="40" rx="6" />
      <text x="36" y="30">1. 攻撃者が、自分の知っている番号 X1 を、利用者のブラウザーに持たせる</text>
      <rect class="box" x="20" y="60" width="640" height="40" rx="6" />
      <text x="36" y="80">2. 利用者がログインする</text>
      <text class="t-mono t-end" :class="change ? 't-good' : 't-bad'" x="644" y="80">{{ change ? '番号は X1 → Y7 に変わる' : 'X1 = aoba さん' }}</text>
      <rect class="box" :class="change ? 'good' : 'bad'" x="20" y="110" width="640" height="64" rx="6" />
      <text x="36" y="130">3. 攻撃者が、X1 を付けて /me を開く</text>
      <text class="t-strong" :class="change ? 't-good' : 't-bad'" x="36" y="154">{{ change ? 'ログインしていません' : 'aoba さん(なりすまし成功)' }}</text>
    </svg>
    <p class="fx-note">{{ change ? '古い番号は使えなくなる。利用者のほうには、新しい番号が Cookie で届くので、何も困らない。' : 'パスワードは一度も漏れていない。それでも入れてしまう。セッション固定攻撃と呼ばれる。' }}</p>
  </div>
</template>
