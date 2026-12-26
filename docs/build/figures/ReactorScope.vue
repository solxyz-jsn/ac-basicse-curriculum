<script setup lang="ts">
// build/03 全体像:どの範囲をビルドするかで、order-batch が使う order-core の出どころが変わる
// 結果は samples/build/03 で各コマンドを実行したもの
import { computed, ref } from 'vue'

type C = 'all' | 'pl' | 'am' | 'stale'
const c = ref<C>('all')
const label: Record<C, string> = {
  all: 'mvn verify', pl: 'mvn -pl order-batch verify', am: 'mvn -pl order-batch -am verify', stale: 'install 済み+ -pl'
}
const coreBuilt = computed(() => c.value === 'all' || c.value === 'am')
const m2 = computed(() => c.value === 'stale' ? '以前の install で置いた jar' : 'なし')
const res = computed(() => ({
  all: { cls: 'good', t: 'BUILD SUCCESS' },
  am: { cls: 'good', t: 'BUILD SUCCESS' },
  pl: { cls: 'bad', t: 'Could not find artifact com.example.order:order-core:jar:1.0.0' },
  stale: { cls: 'bad', t: 'BUILD SUCCESS(ただし、古い order-core を使っている)' }
}[c.value]))
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>実行のしかた</span>
      <div class="fx-seg" role="radiogroup" aria-label="実行するコマンド">
        <button v-for="k in (['all', 'pl', 'am', 'stale'] as C[])" :key="k" role="radio" :aria-checked="c === k" @click="c = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="order-parent の中の order-core と order-batch、自分の PC の保管場所のうち、order-batch がどこの order-core を使うか">
      <rect class="box" x="20" y="10" width="640" height="104" rx="8" />
      <text class="t-strong" x="34" y="28">order-parent</text>
      <text class="t-sub" x="138" y="28">同じソースツリー(リアクター)</text>

      <g :opacity="coreBuilt ? 1 : 0.5">
        <rect class="box" :class="coreBuilt ? 'good' : ''" x="40" y="46" width="230" height="54" rx="6" />
        <text class="t-strong t-mid" x="155" y="64">order-core</text>
        <text class="t-sub t-mid" x="155" y="84">{{ coreBuilt ? '1 番目にビルドする' : c === 'stale' ? '変更したがビルドしない' : 'ビルドしない' }}</text>
      </g>
      <rect class="box accent" x="410" y="46" width="230" height="54" rx="6" />
      <text class="t-strong t-mid" x="525" y="64">order-batch</text>
      <text class="t-sub t-mid" x="525" y="84">{{ coreBuilt ? '2 番目にビルドする' : 'これだけビルドする' }}</text>

      <path v-if="coreBuilt" class="line good" d="M270 73 H 410" />
      <text v-if="coreBuilt" class="t-sub t-mid halo" x="340" y="73">今のソース</text>
      <path v-else class="line bad" :class="c === 'pl' ? 'dash' : ''" d="M270 152 C 420 152, 525 150, 525 100" />
      <text v-if="!coreBuilt" class="t-sub t-mid t-bad halo" x="440" y="143">{{ c === 'stale' ? '古い jar' : '見つからない' }}</text>

      <rect class="box" :class="c === 'stale' ? 'bad' : ''" x="40" y="128" width="230" height="50" rx="6" />
      <text class="t-mono t-mid" x="155" y="144">~/.m2/repository</text>
      <text class="t-sub t-mid" x="155" y="163">order-core:{{ m2 }}</text>

      <rect class="box" :class="res.cls" x="20" y="198" width="640" height="40" rx="6" />
      <text class="t-mono" :class="res.cls === 'good' ? 't-good' : 't-bad'" x="34" y="218">{{ res.t }}</text>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'all'">親のフォルダで実行すると、依存の順(core → batch)に両方ビルドし、batch は今のソースから作った core を使う。</template>
      <template v-else-if="c === 'pl'">-pl で batch だけを選ぶと、core は同じツリーにあっても使われない。~/.m2 やリポジトリから jar を探し、見つからずに失敗する。</template>
      <template v-else-if="c === 'am'">-am を付けると、選んだモジュールが必要とするモジュール(core)も一緒にビルドする。</template>
      <template v-else>以前に mvn install していると、その jar が見つかるので成功する。core を変更していても気づけない。失敗よりたちが悪い。</template>
    </p>
  </div>
</template>
