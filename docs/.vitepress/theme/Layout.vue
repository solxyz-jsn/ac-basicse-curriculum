<script setup lang="ts">
import DefaultTheme from 'vitepress/theme'
import { useData, withBase } from 'vitepress'
import { computed } from 'vue'
import LessonComplete from './components/LessonComplete.vue'
import { data as curricula } from './curricula.data'

const { frontmatter } = useData()
const KIND: Record<string, string> = { must: '必須', rec: '推奨', opt: '選択', legacy: '保守で必要' }
const LEVEL: Record<number, string> = { 1: '新人', 2: '若手', 3: '中堅' }
const STATUS: Record<string, string> = { seed: '種(未執筆)', draft: '執筆中', review: 'レビュー中', published: '公開' }
const isLesson = computed(() => !!frontmatter.value.curriculum)
const isCurriculum = computed(() => !!frontmatter.value.roadmapId)
const tools = computed<string[]>(() => (curricula as any[]).find(c => c.roadmapId === (frontmatter.value.roadmapId ?? frontmatter.value.curriculum))?.tools ?? [])
</script>

<template>
  <DefaultTheme.Layout>
    <template #doc-before>
      <div v-if="isCurriculum || isLesson" class="meta">
        <span v-if="frontmatter.status && frontmatter.status !== 'published'" class="badge" :data-s="frontmatter.status">{{ STATUS[frontmatter.status] }}</span>
        <span v-if="frontmatter.kind">{{ KIND[frontmatter.kind] }}</span>
        <span v-if="frontmatter.level">{{ LEVEL[frontmatter.level] }}向け</span>
        <span v-if="frontmatter.hours">目安 {{ frontmatter.hours }} 時間</span>
        <span v-if="frontmatter.minutes">目安 {{ frontmatter.minutes }} 分</span>
      </div>
      <p v-if="tools.length" class="tools">このカリキュラムのサンプルに使う道具: <b>{{ tools.join('、') }}</b>(<a :href="withBase('/setup')">入れ方</a>)</p>
    </template>
    <template #doc-after>
      <LessonComplete v-if="isLesson" />
      <p class="fiction">この教材の例に出てくる会社名、人名、商品名、電話番号、メールアドレス、接続先の URL は、説明のための架空のものです。実在のものとは関係ありません。実在の製品名は、各社の商標または登録商標です。</p>
    </template>
  </DefaultTheme.Layout>
</template>

<style scoped>
.meta { display: flex; flex-wrap: wrap; gap: 8px 14px; font-size: 13px; color: var(--vp-c-text-2); margin-bottom: 12px }
.tools { margin: -4px 0 12px; font-size: 13px; color: var(--vp-c-text-2) }
.tools a { color: var(--vp-c-brand-1); text-decoration: underline }
.badge { padding: 1px 10px; border-radius: 10px; background: var(--vp-c-warning-soft); color: var(--vp-c-warning-1) }
.badge[data-s="review"] { background: var(--vp-c-tip-soft); color: var(--vp-c-tip-1) }
.fiction { margin-top: 24px; font-size: 12px; line-height: 1.7; color: var(--vp-c-text-2) }
</style>
