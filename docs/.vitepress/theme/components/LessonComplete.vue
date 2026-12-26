<script setup lang="ts">
// レッスン末尾の完了ボタン。確認問題があるレッスンは全問正解で自動的に完了になる。
import { useData } from 'vitepress'
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { post, where } from '../embed'

const { frontmatter, page } = useData()
const hasQuiz = computed(() => (frontmatter.value.quiz ?? []).length > 0)
const done = ref(false)
const key = () => `sier-curriculum:done:${page.value.relativePath}`
const load = () => { try { done.value = localStorage.getItem(key()) === '1' } catch { done.value = false } }

function complete() {
  if (done.value) return
  done.value = true
  try { localStorage.setItem(key(), '1') } catch {}
  post('complete', { minutes: frontmatter.value.minutes })
}
const onPassed = () => complete()
onMounted(() => { load(); window.addEventListener('lesson-quiz-passed', onPassed) })
onUnmounted(() => window.removeEventListener('lesson-quiz-passed', onPassed))
watch(() => page.value.relativePath, load)
</script>

<template>
  <div class="done">
    <p v-if="done">✓ このレッスンは完了しています</p>
    <p v-else-if="hasQuiz">確認問題に全問正解すると、このレッスンは完了になります。</p>
    <button v-else @click="complete">このレッスンを完了にする</button>
  </div>
</template>

<style scoped>
.done { margin-top: 32px; padding-top: 16px; border-top: 1px solid var(--vp-c-divider) }
.done p { margin: 0; color: var(--vp-c-text-2) }
button { min-height: 44px; padding: 8px 20px; border-radius: 8px; background: var(--vp-c-brand-1); color: var(--vp-c-white); font-weight: 600 }
</style>
