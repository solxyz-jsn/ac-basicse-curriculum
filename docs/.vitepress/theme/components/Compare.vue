<script setup lang="ts">
// 悪い例と良い例を並べる。本文の「よくある間違い」で使う。
// <Compare>
//   <template #bad> ```java ... ``` </template>
//   <template #good> ```java ... ``` </template>
//   <template #why> なぜ悪いか(任意) </template>
// </Compare>
withDefaults(defineProps<{ bad?: string; good?: string }>(), { bad: '悪い例', good: '良い例' })
</script>

<template>
  <div class="cmp">
    <div class="pane bad">
      <p class="tag">{{ bad }}</p>
      <slot name="bad" />
    </div>
    <div class="pane good">
      <p class="tag">{{ good }}</p>
      <slot name="good" />
    </div>
    <div v-if="$slots.why" class="why"><slot name="why" /></div>
  </div>
</template>

<style scoped>
.cmp { container-type: inline-size; display: grid; grid-template-columns: minmax(0, 1fr); gap: 12px; margin: 16px 0 24px }
@container (min-width: 760px) { .cmp { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) } .why { grid-column: 1 / -1 } }
.pane { border-radius: 10px; padding: 10px 12px 2px; border: 1px solid }
.pane.bad { border-color: var(--fx-bad-line); background: color-mix(in srgb, var(--fx-bad-bg) 40%, transparent) }
.pane.good { border-color: var(--fx-good-line); background: color-mix(in srgb, var(--fx-good-bg) 40%, transparent) }
.tag { margin: 0 0 6px; font-size: 13px; font-weight: 600 }
.bad .tag { color: var(--fx-bad-text) }
.good .tag { color: var(--fx-good-text) }
.pane :deep(div[class*='language-']) { margin: 0 0 10px !important; border-radius: 6px }
.why { font-size: 14px; color: var(--vp-c-text-2) }
.why :deep(p) { margin: 0 }
</style>
