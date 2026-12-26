<script setup lang="ts">
// 図の外枠。図そのものは slot に入れる(SVG、HTML、図用の Vue 部品)。
// caption は図の下に出す説明、alt は画面読み上げ用の要約。
defineProps<{ caption: string; alt?: string }>()
</script>

<template>
  <figure class="fig" role="group" :aria-label="alt ?? caption">
    <div class="fig-body"><slot /></div>
    <figcaption>{{ caption }}</figcaption>
  </figure>
</template>

<style scoped>
.fig { margin: 24px 0; padding: 16px; border: 1px solid var(--vp-c-divider); border-radius: 12px; background: var(--vp-c-bg) }
.fig-body { overflow-x: auto }
.fig-body :deep(svg) { display: block; width: 100%; height: auto; min-width: 520px }
figcaption { margin-top: 12px; font-size: 13px; color: var(--vp-c-text-2) }
</style>
