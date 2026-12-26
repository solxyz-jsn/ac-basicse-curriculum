<script setup lang="ts">
import { withBase } from 'vitepress'
import { computed, ref } from 'vue'
import roadmap from '../../../../data/roadmap.json'
import { data as curricula } from '../curricula.data'

const KIND: Record<string, string> = { must: '必須', rec: '推奨', opt: '選択', legacy: '保守' }
const LEVEL: Record<number, string> = { 1: '新人', 2: '若手', 3: '中堅' }
const STATUS: Record<string, string> = { seed: '未執筆', draft: '執筆中', review: 'レビュー中', published: '公開' }
const byId = Object.fromEntries((curricula as any[]).map(c => [c.roadmapId, c]))
const level = ref(0)
const stages = computed(() => roadmap.stages.map(s => ({ ...s, nodes: s.nodes.filter(n => !level.value || n.level === level.value) })).filter(s => s.nodes.length))
const published = (curricula as any[]).filter(c => c.status === 'published').length
</script>

<template>
  <p class="count">公開済み {{ published }} / {{ (curricula as any[]).length }} カリキュラム</p>
  <div class="lv">
    <button v-for="(t, v) in ['すべて', '新人', '若手', '中堅']" :key="v" :aria-pressed="level === v" @click="level = v">{{ t }}</button>
  </div>
  <section v-for="s in stages" :key="s.key" class="st">
    <h2 :id="s.key">{{ s.order }}. {{ s.title }}</h2>
    <p class="sum">{{ s.summary }}</p>
    <ul>
      <li v-for="n in s.nodes" :key="n.id">
        <a :href="withBase(`/${n.id}/`)">{{ n.title }}</a>
        <span class="tag" :data-k="n.kind">{{ KIND[n.kind] }}</span>
        <span class="tag">{{ LEVEL[n.level] }}</span>
        <span class="st-s" :data-s="byId[n.id]?.status">{{ STATUS[byId[n.id]?.status] ?? '未作成' }}</span>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.count { color: var(--vp-c-text-2) }
.lv { display: flex; gap: 8px; flex-wrap: wrap; margin: 12px 0 8px }
.lv button { min-height: 40px; padding: 4px 16px; border: 1px solid var(--vp-c-divider); border-radius: 20px }
.lv button[aria-pressed="true"] { background: var(--vp-c-brand-1); color: var(--vp-c-white); border-color: var(--vp-c-brand-1) }
.sum { color: var(--vp-c-text-2); margin-top: 0 }
ul { padding-left: 0; list-style: none }
li { display: flex; flex-wrap: wrap; align-items: center; gap: 6px 10px; padding: 8px 0; border-bottom: 1px solid var(--vp-c-divider); margin: 0 }
li a { font-weight: 600; margin-right: auto }
.tag { font-size: 12px; padding: 0 8px; border-radius: 8px; background: var(--vp-c-default-soft) }
.tag[data-k="must"] { background: var(--vp-c-brand-soft); color: var(--vp-c-brand-1) }
.st-s { font-size: 12px; color: var(--vp-c-text-3); min-width: 5em; text-align: right }
.st-s[data-s="published"] { color: var(--vp-c-green-1) }
</style>
