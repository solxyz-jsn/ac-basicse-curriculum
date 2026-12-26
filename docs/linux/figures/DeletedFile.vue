<script setup lang="ts">
// linux/02:rm で消えるのは名前だけ。開いているプロセスがある間は、中身の領域は空かない
// 値は samples/linux/02/deleted.out
import { computed, ref } from 'vue'

const s = ref(0)
const steps = ['消す前', 'rm した後', 'プロセスを終えた後']
const d = computed(() => [
  { df: '11M(66%)', du: 'trace.log を含む', name: true, data: true, proc: true, note: 'プロセスが trace.log を開いて書き込んでいる。名前からも、プロセスからも、中身につながっている。' },
  { df: '11M(66%)', du: '440K', name: false, data: true, proc: true, note: '名前は消えたので ls にも du にも出ない。しかしプロセスが開いたままなので、中身は残り、空きは増えない。' },
  { df: '440K(3%)', du: '440K', name: false, data: false, proc: false, note: '最後に開いていたプロセスが終わると、中身も消えて空きが増える。' }
][s.value])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>時点</span>
      <div class="fx-seg" role="radiogroup" aria-label="時点">
        <button v-for="(x, i) in steps" :key="x" role="radio" :aria-checked="s === i" @click="s = i">{{ x }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 160" role="img" aria-label="ファイルの名前、プロセス、ディスク上の中身のつながりと、df と du の値">
      <g :opacity="d.name ? 1 : 0.35">
        <rect class="box" x="20" y="10" width="200" height="44" rx="6" />
        <text class="t-mono t-mid" x="120" y="32">{{ d.name ? 'trace.log(名前)' : '名前はもうない' }}</text>
      </g>
      <g :opacity="d.proc ? 1 : 0.35">
        <rect class="box accent" x="20" y="66" width="200" height="44" rx="6" />
        <text class="t-mono t-mid" x="120" y="88">{{ d.proc ? '開いているプロセス' : 'プロセスは終了' }}</text>
      </g>
      <path v-if="d.name" class="line" d="M220 32 L 414 52 m -9 -6 l 9 6 l -10 3" />
      <path v-if="d.proc" class="line accent" d="M220 88 L 414 68 m -10 -4 l 10 4 l -9 6" />
      <g :opacity="d.data ? 1 : 0.35">
        <rect class="box" :class="d.data ? 'bad' : ''" x="420" y="24" width="240" height="72" rx="6" />
        <text class="t-strong t-mid" x="540" y="50">ディスク上の中身</text>
        <text class="t-sub t-mid" x="540" y="74">{{ d.data ? '約 10 MB を使っている' : '空きに戻った' }}</text>
      </g>
      <text class="t-strong" :class="s < 2 ? 't-bad' : 't-good'" x="20" y="142">df(使用中の量): {{ d.df }}</text>
      <text class="t-strong t-end" x="660" y="142">du(見えるファイルの合計): {{ d.du }}</text>
    </svg>
    <p class="fx-note">{{ d.note }}</p>
  </div>
</template>
