<script setup lang="ts">
// test/04 全体像:どのテストケースを実行したかで、行網羅と分岐(C1)の網羅がどう変わるか
// 値は samples/test の ShippingFee で、ケースの組み合わせごとに JaCoCo を実行して確かめた
import { computed, ref } from 'vue'

const cases = [
  { id: 'A', label: '5,000 円・離島', sub: 5000, remote: true },
  { id: 'B', label: '4,999 円・離島以外', sub: 4999, remote: false },
  { id: 'C', label: '5,000 円・離島以外', sub: 5000, remote: false },
  { id: 'D', label: '4,999 円・離島', sub: 4999, remote: true }
]
const on = ref<Record<string, boolean>>({ A: true, B: false, C: false, D: false })
const picked = computed(() => cases.filter(c => on.value[c.id]))
const any = computed(() => picked.value.length > 0)
const b1 = computed(() => ({ t: picked.value.some(c => c.sub >= 5000), f: picked.value.some(c => c.sub < 5000) }))
const b2 = computed(() => ({ t: picked.value.some(c => c.remote), f: picked.value.some(c => !c.remote) }))

type St = 'run' | 'part' | 'miss' | 'none'
const code = computed<{ text: string, st: St, br?: { t: boolean, f: boolean } }[]>(() => [
  { text: 'int fee = 500;', st: any.value ? 'run' : 'miss' },
  { text: 'if (subtotal >= 5000) {', st: !any.value ? 'miss' : (b1.value.t && b1.value.f ? 'run' : 'part'), br: b1.value },
  { text: '    fee = 0;', st: b1.value.t ? 'run' : 'miss' },
  { text: '}', st: 'none' },
  { text: 'if (remoteIsland) {', st: !any.value ? 'miss' : (b2.value.t && b2.value.f ? 'run' : 'part'), br: b2.value },
  { text: '    fee += 1000;', st: b2.value.t ? 'run' : 'miss' },
  { text: '}', st: 'none' },
  { text: 'return fee;', st: any.value ? 'run' : 'miss' }
])
const lines = computed(() => {
  const counted = code.value.filter(l => l.st !== 'none')
  return { hit: counted.filter(l => l.st !== 'miss').length, all: counted.length }
})
const branches = computed(() => {
  if (!any.value) return 0
  return [b1.value.t, b1.value.f, b2.value.t, b2.value.f].filter(Boolean).length
})
const cls = (st: St) => st === 'run' ? 'good' : st === 'part' ? 'accent' : st === 'miss' ? 'bad' : ''
const pct = (a: number, b: number) => Math.round(a / b * 100)
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実行するテストケース</span>
      <div class="fx-seg" role="group" aria-label="実行するテストケース">
        <button v-for="c in cases" :key="c.id" :aria-pressed="on[c.id]" @click="on[c.id] = !on[c.id]">{{ c.label }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 290" role="img" aria-label="送料計算のコードの各行と分岐が、選んだテストケースで実行されたかどうかと、行網羅と C1 の網羅率">
      <g v-for="(l, i) in code" :key="i">
        <rect v-if="l.st !== 'none'" class="box" :class="cls(l.st)" x="20" :y="14 + i * 30" width="330" height="26" rx="3" />
        <text class="t-mono" x="34" :y="27 + i * 30">{{ l.text }}</text>
        <g v-if="l.br && any">
          <text class="t-sub" :class="l.br.t ? 't-good' : 't-bad'" x="362" :y="27 + i * 30">真 {{ l.br.t ? '通った' : '未' }}</text>
          <text class="t-sub" :class="l.br.f ? 't-good' : 't-bad'" x="432" :y="27 + i * 30">偽 {{ l.br.f ? '通った' : '未' }}</text>
        </g>
      </g>

      <text class="t-strong" x="520" y="40">行網羅(Lines)</text>
      <rect class="box" x="520" y="56" width="140" height="16" rx="3" />
      <rect class="box good" x="520" y="56" :width="140 * lines.hit / lines.all" height="16" rx="3" />
      <text class="t-mono" x="520" y="88">{{ lines.hit }} / {{ lines.all }} 行 = {{ pct(lines.hit, lines.all) }}%</text>

      <text class="t-strong" x="520" y="130">C1(分岐)</text>
      <rect class="box" x="520" y="146" width="140" height="16" rx="3" />
      <rect class="box good" x="520" y="146" :width="140 * branches / 4" height="16" rx="3" />
      <text class="t-mono" x="520" y="178">{{ branches }} / 4 分岐 = {{ pct(branches, 4) }}%</text>

      <rect class="box good" x="20" y="262" width="14" height="14" rx="2" />
      <text class="t-sub" x="40" y="269">実行した</text>
      <rect class="box accent" x="110" y="262" width="14" height="14" rx="2" />
      <text class="t-sub" x="130" y="269">実行したが通っていない分岐がある(JaCoCo では黄)</text>
      <rect class="box bad" x="430" y="262" width="14" height="14" rx="2" />
      <text class="t-sub" x="450" y="269">実行していない</text>
    </svg>
    <p class="fx-note">
      「5,000 円・離島」だけでも全行を通る(行網羅 100%)が、2 つの if の「偽」は一度も通っていない(C1 50%)。
      ケースを足して、C1 が 100% になる組み合わせを探してみる。
    </p>
  </div>
</template>
