<script setup lang="ts">
// spring-core/02 全体像:NoticeAutoConfiguration の条件の判定。結果は samples/spring-core/02/conditions.out
import { computed, ref } from 'vue'

const cases = [
  { b: 'そのまま', prop: true, own: false, res: 'コンソールに出す', from: '自動構成の Bean', n: '何も書いていないのに、使えるものが用意される。' },
  { b: '自分で Bean を作る', prop: true, own: true, res: 'メールで送る', from: '自分の Bean', n: '自分の Bean が先に登録されるので、2 つ目の条件で止まる。「自分で作れば、自動構成は引き下がる」。' },
  { b: '設定で止める', prop: false, own: false, res: 'Bean がない', from: 'notice.enabled=false', n: '最初の条件で止まり、中身は調べもしない。' }
]
const n = ref(0)
const c = computed(() => cases[n.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>アプリの側</span>
      <div class="fx-seg" role="radiogroup" aria-label="アプリの側でしたこと">
        <button v-for="(x, i) in cases" :key="x.b" role="radio" :aria-checked="n === i" @click="n = i">{{ x.b }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 186" role="img" aria-label="自動構成の 2 つの条件と、使われる Bean">
      <text class="t-mono" x="20" y="14">NoticeAutoConfiguration</text>
      <rect class="box" :class="c.prop ? 'good' : 'bad'" x="20" y="30" width="290" height="60" rx="6" />
      <text x="34" y="50">止める設定がないか</text>
      <text class="t-mono t-sub" x="34" y="73">@ConditionalOnProperty</text>
      <text class="t-strong t-end" :class="c.prop ? 't-good' : 't-bad'" x="298" y="50">{{ c.prop ? '○' : '×' }}</text>
      <path class="line" :class="c.prop ? 'accent' : 'dash'" d="M314 60 H 360 m -8 -6 l 8 6 l -8 6" />
      <rect class="box" :class="!c.prop ? '' : c.own ? 'bad' : 'good'" :opacity="c.prop ? 1 : 0.4" x="368" y="30" width="292" height="60" rx="6" />
      <text x="382" y="50" :opacity="c.prop ? 1 : 0.5">まだ、だれも作っていないか</text>
      <text class="t-mono t-sub" x="382" y="73" :opacity="c.prop ? 1 : 0.5">@ConditionalOnMissingBean</text>
      <text v-if="c.prop" class="t-strong t-end" :class="c.own ? 't-bad' : 't-good'" x="648" y="50">{{ c.own ? '×' : '○' }}</text>
      <rect class="box accent" x="20" y="118" width="640" height="56" rx="8" />
      <text class="t-sub" x="36" y="136">使われる NoticeSender: {{ c.from }}</text>
      <text class="t-strong t-accent" x="36" y="158">{{ c.res }}</text>
    </svg>
    <p class="fx-note">{{ c.n }}</p>
  </div>
</template>
