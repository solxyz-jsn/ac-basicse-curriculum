<script setup lang="ts">
// git/03 全体像:本番の不具合を、どのブランチから直し、どこへ戻すか
// 状態は samples/git/03 の hotfix.sh と wrong_base.sh で確かめたもの
import { computed, ref } from 'vue'

type C = 'ok' | 'forgot' | 'wrong'
const c = ref<C>('ok')
const r = computed(() => ({
  ok: { v101: '修正だけが入る', v101c: 'good', v110: '修正も新機能も入る', v110c: 'good', note: '本番と同じ main から枝を作り、直したら main と develop の両方に取り込む。' },
  forgot: { v101: '修正だけが入る', v101c: 'good', v110: '不具合が復活する', v110c: 'bad', note: 'develop に戻し忘れると、v1.0.1 で直した不具合が次の版でまた出る。顧客から見れば「前に直したはずのもの」が壊れている。' },
  wrong: { v101: '開発中の機能も本番に出る', v101c: 'bad', v110: '修正も新機能も入る', v110c: 'good', note: 'develop から枝を作ると、テストの終わっていない会員ランクの割引まで一緒に本番へ出る。' }
}[c.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>hotfix の作り方</span>
      <div class="fx-seg" role="radiogroup" aria-label="hotfix の作り方">
        <button role="radio" :aria-checked="c === 'ok'" @click="c = 'ok'">main から作り、両方に戻す</button>
        <button role="radio" :aria-checked="c === 'forgot'" @click="c = 'forgot'">develop に戻し忘れる</button>
        <button role="radio" :aria-checked="c === 'wrong'" @click="c = 'wrong'">develop から作る</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 240" role="img" aria-label="main、hotfix、develop の 3 本のブランチと、v1.0.0、v1.0.1、次の版 v1.1.0 に入る変更">
      <text class="t-strong" x="16" y="50">main</text>
      <text class="t-strong" x="16" y="118">hotfix</text>
      <text class="t-strong" x="16" y="186">develop</text>
      <path class="line" d="M110 50 H 440" />
      <path class="line" d="M110 50 C 150 50, 130 186, 180 186 H 590" />
      <path v-if="c !== 'wrong'" class="line good" d="M110 50 C 200 50, 210 118, 300 118" />
      <path v-else class="line bad" d="M190 186 C 240 186, 250 118, 300 118" />
      <path class="line" :class="c === 'wrong' ? 'bad' : 'good'" d="M300 118 C 360 118, 380 50, 440 50" />
      <path class="line" :class="c === 'forgot' ? 'bad dash' : 'good'" d="M440 50 C 480 50, 460 186, 510 186" />
      <text v-if="c === 'forgot'" class="t-sub t-bad halo" x="490" y="118">取り込んでいない</text>

      <circle class="box" cx="110" cy="50" r="9" />
      <text class="t-sub t-mid" x="110" y="26">v1.0.0(本番)</text>
      <circle class="box accent" cx="190" cy="186" r="9" />
      <text class="t-sub t-mid" x="200" y="210">会員ランク(開発中)</text>
      <circle class="box good" cx="300" cy="118" r="9" />
      <text class="t-sub t-mid halo" x="300" y="94">不具合の修正</text>
      <circle class="box" :class="r.v101c" cx="440" cy="50" r="9" />
      <text class="t-strong" x="460" y="36">v1.0.1(本番)</text>
      <text :class="r.v101c === 'good' ? 't-good' : 't-bad'" x="460" y="56">{{ r.v101 }}</text>
      <circle class="box" :class="r.v110c" cx="590" cy="186" r="9" />
      <text class="t-strong t-end" x="660" y="210">次の版 v1.1.0</text>
      <text class="t-end" :class="r.v110c === 'good' ? 't-good' : 't-bad'" x="660" y="229">{{ r.v110 }}</text>
    </svg>
    <p class="fx-note">{{ r.note }}</p>
  </div>
</template>
