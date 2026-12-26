<script setup lang="ts">
// 確認問題。問題はレッスンの frontmatter の quiz: に書く(書式は AGENTS.md)。
import { useData } from 'vitepress'
import { computed, reactive, watch } from 'vue'
import { post } from '../embed'

type Q = { q: string; choices: string[]; answer: number; explain?: string }
const { frontmatter, page } = useData()
const qs = computed<Q[]>(() => frontmatter.value.quiz ?? [])
const picked = reactive<Record<number, number>>({})
const reset = () => Object.keys(picked).forEach(k => delete picked[+k])
watch(() => page.value.relativePath, reset)

const answered = computed(() => Object.keys(picked).length)
const correct = computed(() => qs.value.filter((q, i) => picked[i] === q.answer).length)
const allDone = computed(() => qs.value.length > 0 && answered.value === qs.value.length)

watch(allDone, done => {
  if (!done) return
  const score = correct.value / qs.value.length
  post('progress', { kind: 'quiz', score, correct: correct.value, total: qs.value.length })
  if (score === 1) window.dispatchEvent(new CustomEvent('lesson-quiz-passed'))
})
</script>

<template>
  <div v-if="qs.length" class="quiz">
    <div v-for="(q, i) in qs" :key="i" class="q">
      <p class="qt"><b>Q{{ i + 1 }}.</b> {{ q.q }}</p>
      <button v-for="(c, j) in q.choices" :key="j" class="c"
        :class="{ ok: i in picked && j === q.answer, ng: picked[i] === j && j !== q.answer }"
        :disabled="i in picked" @click="picked[i] = j">{{ c }}</button>
      <p v-if="i in picked" class="ex">
        <b>{{ picked[i] === q.answer ? '正解' : '不正解' }}</b>
        <span v-if="q.explain"> — {{ q.explain }}</span>
      </p>
    </div>
    <div v-if="allDone" class="sum">
      {{ correct }} / {{ qs.length }} 問正解
      <button v-if="correct < qs.length" class="retry" @click="reset">もう一度解く</button>
    </div>
  </div>
</template>

<style scoped>
.quiz { margin: 16px 0 }
.q { border: 1px solid var(--vp-c-divider); border-radius: 8px; padding: 12px 16px; margin: 12px 0 }
.qt { margin: 0 0 8px }
.c { display: block; width: 100%; text-align: left; min-height: 44px; margin: 6px 0; padding: 8px 12px; border: 1px solid var(--vp-c-divider); border-radius: 6px; background: var(--vp-c-bg-soft) }
.c:not(:disabled):hover { border-color: var(--vp-c-brand-1) }
.c.ok { border-color: var(--vp-c-green-1); background: var(--vp-c-green-soft) }
.c.ng { border-color: var(--vp-c-red-1); background: var(--vp-c-red-soft) }
.ex { margin: 8px 0 0; font-size: 14px }
.sum { font-weight: 600; margin-top: 8px }
.retry { margin-left: 12px; padding: 4px 12px; border: 1px solid var(--vp-c-divider); border-radius: 6px }
</style>
