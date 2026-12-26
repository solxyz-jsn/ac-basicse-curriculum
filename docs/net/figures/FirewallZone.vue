<script setup lang="ts">
// net/06 全体像:FW は「どこから・どこへ・何番ポート」の組で、通すか捨てるかを決める
import { computed, ref } from 'vue'

type C = 'user' | 'direct' | 'app' | 'ssh'
const c = ref<C>('user')
const label: Record<C, string> = { user: '利用者 → web 443', direct: '利用者 → DB 5432', app: 'web → DB 5432', ssh: '利用者 → web 22' }
const rules = [
  { from: 'すべて', to: 'web', port: '443', k: 'user' },
  { from: 'web', to: 'DB', port: '5432', k: 'app' },
  { from: 'すべて', to: 'すべて', port: 'すべて', k: 'deny' }
]
const hit = computed(() => c.value === 'user' ? 0 : c.value === 'app' ? 1 : 2)
const ok = computed(() => hit.value < 2)
const paths: Partial<Record<C, string>> = {
  user: 'M130 62 H 284 m -8 -5 l 8 5 l -8 5', ssh: 'M130 62 H 214',
  app: 'M396 62 H 534 m -8 -5 l 8 5 l -8 5'
}
const cross = computed(() => c.value === 'ssh' ? [206, 62] : [208, 108])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>通信</span>
      <div class="fx-seg" role="radiogroup" aria-label="通そうとする通信">
        <button v-for="k in (['user', 'ssh', 'direct', 'app'] as C[])" :key="k" role="radio" :aria-checked="c === k" @click="c = k">{{ label[k] }}</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 264" role="img" aria-label="社外、DMZ、社内の 3 つの区画と、選んだ通信が FW のどの規則に当たるか">
      <text class="t-sub t-mid" x="90" y="14">社外</text>
      <text class="t-sub t-mid" x="340" y="14">DMZ(公開用の区画)</text>
      <text class="t-sub t-mid" x="590" y="14">社内</text>
      <path class="line dash" d="M208 6 V 126 M466 6 V 126" />
      <text class="t-sub t-mid halo" x="208" y="30">FW</text>
      <text class="t-sub t-mid halo" x="466" y="30">FW</text>
      <rect class="box" x="50" y="40" width="80" height="44" rx="6" />
      <text class="t-strong t-mid" x="90" y="62">利用者</text>
      <rect class="box" x="286" y="40" width="110" height="44" rx="6" />
      <text class="t-strong t-mid" x="341" y="62">web</text>
      <rect class="box" x="536" y="40" width="110" height="44" rx="6" />
      <text class="t-strong t-mid" x="591" y="62">DB</text>
      <path v-if="ok" class="line good" :d="paths[c]" />
      <template v-else>
        <path class="line bad" :d="c === 'ssh' ? paths.ssh : 'M110 84 C 120 108, 160 108, 208 108'" />
        <path class="line bad" :d="`M${cross[0] - 9} ${cross[1] - 9} l 18 18 m 0 -18 l -18 18`" />
      </template>

      <text class="t-sub" x="34" y="144">規則(上から順に調べる)</text>
      <g v-for="(r, i) in rules" :key="r.k">
        <rect class="box" :class="hit === i ? (i < 2 ? 'good' : 'bad') : ''" x="20" :y="156 + i * 34" width="640" height="28" rx="4" />
        <text class="t-mono" x="34" :y="170 + i * 34">{{ r.from }} → {{ r.to }}</text>
        <text class="t-mono" x="300" :y="170 + i * 34">ポート {{ r.port }}</text>
        <text class="t-strong t-end" :class="hit === i ? (i < 2 ? 't-good' : 't-bad') : ''" x="646" :y="170 + i * 34">{{ i < 2 ? '許可' : '捨てる' }}</text>
      </g>
    </svg>
    <p class="fx-note">
      <template v-if="c === 'user'">公開しているのは web の 443 番だけ。1 つ目の規則に当たり、通る。</template>
      <template v-else-if="c === 'ssh'">同じ web でも、22 番を許可した規則はない。最後の「すべて捨てる」に当たる。利用者からは、返事がないように見える。</template>
      <template v-else-if="c === 'direct'">DB を許可しているのは web からだけ。社外から直接つなごうとしても捨てられる。</template>
      <template v-else>2 つ目の規則に当たり、通る。利用者の要求は、web を通してだけ DB に届く。</template>
    </p>
  </div>
</template>
