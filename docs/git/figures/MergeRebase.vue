<script setup lang="ts">
// git/01:枝分かれした履歴を、merge と rebase でまとめた形の違い
// コミット ID は samples/git/01 の merge.sh と rebase.sh の出力
import { computed, ref } from 'vue'

type M = 'before' | 'merge' | 'rebase'
const m = ref<M>('before')
interface C { id: string, t: string, x: number, y: number, cls?: string, from: [number, number][] }
const graph = computed<C[]>(() => {
  const base: C = { id: '3465207', t: '送料の計算', x: 70, y: 110, from: [] }
  const readme: C = { id: '387e787', t: 'README', x: 230, y: 110, from: [[70, 110]] }
  if (m.value === 'rebase') return [base, readme,
    { id: '32d8350', t: '離島の仕様', x: 390, y: 110, cls: 'accent', from: [[230, 110]] },
    { id: '94298df', t: '対象地域', x: 550, y: 110, cls: 'accent', from: [[390, 110]] }]
  const r: C[] = [base, readme,
    { id: 'feddcdb', t: '離島の仕様', x: 230, y: 40, from: [[70, 110]] },
    { id: 'a894f28', t: '対象地域', x: 390, y: 40, from: [[230, 40]] }]
  if (m.value === 'merge') r.push({ id: 'ae39150', t: 'まとめる', x: 550, y: 110, cls: 'accent', from: [[230, 110], [390, 40]] })
  return r
})
const tips = computed(() => m.value === 'before'
  ? [{ n: 'main', x: 230, y: 150 }, { n: 'feature/remote-fee', x: 530, y: 40 }]
  : [{ n: m.value === 'merge' ? 'main' : 'main、feature/remote-fee', x: 550, y: 150 }])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>まとめ方</span>
      <div class="fx-seg" role="radiogroup" aria-label="履歴のまとめ方">
        <button role="radio" :aria-checked="m === 'before'" @click="m = 'before'">まとめる前</button>
        <button role="radio" :aria-checked="m === 'merge'" @click="m = 'merge'">merge</button>
        <button role="radio" :aria-checked="m === 'rebase'" @click="m = 'rebase'">rebase</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 170" role="img" aria-label="コミットを箱、親子関係を線で表した履歴。選んだまとめ方で形が変わる">
      <template v-for="c in graph" :key="c.id">
        <path v-for="(f, i) in c.from" :key="i" class="line" :d="`M${f[0]} ${f[1]} C ${(f[0] + c.x) / 2} ${f[1]}, ${(f[0] + c.x) / 2} ${c.y}, ${c.x} ${c.y}`" />
      </template>
      <g v-for="c in graph" :key="'b' + c.id">
        <rect class="bg" :x="c.x - 55" :y="c.y - 22" width="110" height="44" rx="8" />
        <rect class="box" :class="c.cls" :x="c.x - 55" :y="c.y - 22" width="110" height="44" rx="8" />
        <text class="t-mono t-mid" :x="c.x" :y="c.y - 8">{{ c.id }}</text>
        <text class="t-sub t-mid" :x="c.x" :y="c.y + 10">{{ c.t }}</text>
      </g>
      <text v-for="t in tips" :key="t.n" class="t-strong t-mid t-good" :x="t.x" :y="t.y">{{ t.n }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="m === 'before'">main に README が入った後も、feature/remote-fee は古い main から枝分かれしたまま進んでいる。</template>
      <template v-else-if="m === 'merge'">2 本の枝をつなぐコミット(ae39150)が 1 つ増える。元のコミットは ID も中身もそのまま残る。</template>
      <template v-else>main の先端の後ろに、コミットを作り直して並べる。中身は同じでも ID が変わり(feddcdb → 32d8350)、別のコミットになる。</template>
    </p>
  </div>
</template>

<style scoped>
.bg { fill: var(--vp-c-bg) }
</style>
