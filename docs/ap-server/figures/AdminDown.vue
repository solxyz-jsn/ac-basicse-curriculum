<script setup lang="ts">
// ap-server/03 全体像:WebLogic のドメイン。動きは公式の説明(管理サーバーが止まっても、管理対象サーバーは動き続ける。設定は変えられない)から
import { computed, ref } from 'vue'

const cases = [
  { b: 'なし', biz: '使える', conf: 'できる', n: '管理の画面から変えた設定が、管理対象サーバーに配られる。業務のリクエストは、管理サーバーを通らない。' },
  { b: '管理サーバー', biz: '使える', conf: 'できない', n: '業務は続いている。急いで全部を再起動するより、管理サーバーだけを戻す。' },
  { b: '業務 1', biz: '使える(残りの 1 台で)', conf: 'できる', n: 'クラスターの残りが引き受ける。1 台で全部を受けられるかは、ふだんの使い方しだい。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>止まったもの</span>
      <div class="fx-seg" role="radiogroup" aria-label="止まったもの">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 236" role="img" aria-label="WebLogic の管理サーバーと、管理対象サーバーのクラスター">
      <rect class="box" x="150" y="8" width="380" height="170" rx="8" />
      <text class="t-sub" x="166" y="26">ドメイン</text>
      <rect class="box" :class="n === 1 ? 'bad' : 'accent'" x="166" y="40" width="150" height="46" rx="6" />
      <text class="t-strong t-mid" x="241" y="56">管理サーバー</text>
      <text class="t-mid" :class="n === 1 ? 't-bad' : 't-sub'" style="font-size: 12px" x="241" y="74">{{ n === 1 ? '停止' : 'config.xml を持つ' }}</text>
      <rect class="box dash" x="336" y="28" width="182" height="140" rx="6" />
      <text class="t-sub t-mid" style="font-size: 12px" x="427" y="44">クラスター</text>
      <rect class="box" :class="n === 2 ? 'bad' : 'good'" x="350" y="58" width="154" height="44" rx="6" />
      <text class="t-mid" :class="n === 2 ? 't-bad' : ''" x="427" y="80">{{ n === 2 ? '業務 1(停止)' : '業務 1' }}</text>
      <rect class="box good" x="350" y="112" width="154" height="44" rx="6" />
      <text class="t-mid" x="427" y="134">業務 2</text>
      <path class="line" :class="n === 1 ? 'dash' : 'accent'" d="M241 90 V 134 H 332 m -8 -6 l 8 6 l -8 6" />
      <text class="t-mid" :class="n === 1 ? 't-sub' : 't-accent'" style="font-size: 12px" x="286" y="152">{{ n === 1 ? '配れない' : '設定を配る' }}</text>
      <text class="t-sub" x="20" y="46">運用の担当</text>
      <path class="line" d="M92 64 H 162 m -8 -6 l 8 6 l -8 6" />
      <text class="t-sub t-end" x="660" y="88">利用者</text>
      <path class="line good" d="M646 104 H 510 m 8 -6 l -8 6 l 8 6" />
      <rect class="box good" x="20" y="194" width="312" height="34" rx="6" />
      <text class="t-good" x="36" y="211">業務の画面: {{ c.biz }}</text>
      <rect class="box" :class="n === 1 ? 'bad' : 'good'" x="348" y="194" width="312" height="34" rx="6" />
      <text :class="n === 1 ? 't-bad' : 't-good'" x="364" y="211">設定の変更: {{ c.conf }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
