<script setup lang="ts">
// java-basic/05 全体像:同じ一瞬を、型ごとにどう表すか。タイムゾーンを変えると Local の値が変わる
import { computed, ref } from 'vue'

const zone = ref<'Asia/Tokyo' | 'UTC'>('Asia/Tokyo')
const v = computed(() => zone.value === 'Asia/Tokyo'
  ? { zdt: '2025-04-01T01:00+09:00[Asia/Tokyo]', ldt: '2025-04-01T01:00', ld: '2025-04-01' }
  : { zdt: '2025-03-31T16:00Z[UTC]', ldt: '2025-03-31T16:00', ld: '2025-03-31' })
const rows = computed(() => [
  { type: 'Instant', val: '2025-03-31T16:00:00Z', note: '世界で 1 つの時点', kind: 'box' },
  { type: 'ZonedDateTime', val: v.value.zdt, note: '時点 + タイムゾーン', kind: 'box' },
  { type: 'LocalDateTime', val: v.value.ldt, note: 'ゾーンを捨てた日時', kind: 'box accent' },
  { type: 'LocalDate', val: v.value.ld, note: '日付だけ', kind: 'box accent' }
])
</script>

<template>
  <div>
    <div class="fx-controls">
      <span>タイムゾーン</span>
      <div class="fx-seg" role="radiogroup" aria-label="タイムゾーン">
        <button role="radio" :aria-checked="zone === 'Asia/Tokyo'" @click="zone = 'Asia/Tokyo'">Asia/Tokyo</button>
        <button role="radio" :aria-checked="zone === 'UTC'" @click="zone = 'UTC'">UTC</button>
      </div>
    </div>
    <svg class="fx" viewBox="0 0 680 250" role="img" aria-label="同じ一瞬を Instant、ZonedDateTime、LocalDateTime、LocalDate で表した値">
      <g v-for="(r, i) in rows" :key="r.type">
        <rect :class="r.kind" x="20" :y="14 + i * 58" width="160" height="44" rx="8" />
        <text class="t-strong t-mid" x="100" :y="36 + i * 58">{{ r.type }}</text>
        <text class="t-mono" x="200" :y="29 + i * 58">{{ r.val }}</text>
        <text class="t-sub" x="200" :y="46 + i * 58">{{ r.note }}</text>
      </g>
      <path class="line dash" d="M640 94 L652 94 L652 210 L640 210" />
      <text class="t-sub t-end" x="636" y="152">ゾーンで変わる</text>
    </svg>
    <p class="fx-note">
      Instant は切り替えても変わらない。LocalDate は、どのタイムゾーンで見るかで
      <b>{{ v.ld }}</b> になる。サーバが UTC だと、日本の 4 月 1 日の朝 1 時が「3 月 31 日」になる。
    </p>
  </div>
</template>
