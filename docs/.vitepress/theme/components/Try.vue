<script setup lang="ts">
// 「手を動かす」の囲み。中身は番号付きの手順(Markdown の 1. 2. 3.)を書く。
defineProps<{ minutes?: number; dir?: string }>()
</script>

<template>
  <section class="try" aria-label="手を動かす">
    <header>
      <span class="label">やってみる</span>
      <span v-if="minutes" class="meta">目安 {{ minutes }} 分</span>
      <code v-if="dir" class="meta">{{ dir }}</code>
    </header>
    <div class="body"><slot /></div>
  </section>
</template>

<style scoped>
.try { margin: 16px 0 24px; border: 1px solid var(--fx-accent); border-radius: 12px; overflow: hidden }
header { display: flex; flex-wrap: wrap; align-items: center; gap: 12px; padding: 8px 16px; background: var(--fx-accent-bg) }
.label { font-weight: 600; color: var(--fx-accent) }
.meta { font-size: 13px; color: var(--vp-c-text-2) }
.body { padding: 4px 16px 8px }
.body :deep(ol) { padding-left: 1.4em }
.body :deep(li + li) { margin-top: 10px }
</style>
