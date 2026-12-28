<script setup lang="ts">
// はじめに 図 2:55 本の全体図。選んだものの前に要るものを、frontmatter の prerequisites をたどって示す
import { withBase } from 'vitepress'
import { computed, ref } from 'vue'
import { allNeeds, KIND, LEVELS, node, nodes, stages } from './nodes'

const cur = ref('spring-core')
const sel = computed(() => node(cur.value))
const needs = computed(() => allNeeds(cur.value))
const next = computed(() => nodes.filter(n => n.needs.includes(cur.value)))
const at = (stage: string, level: number) => nodes.filter(n => n.stage === stage && n.level === level)
const state = (id: string) => id === cur.value ? 'cur' : needs.value.has(id) ? 'need' : ''
const hours = computed(() => [...needs.value].reduce((a, i) => a + node(i).hours, 0))
</script>

<template>
  <div>
    <div class="info" aria-live="polite">
      <p><a :href="withBase(`/${sel.id}/`)">{{ sel.title }}</a>({{ LEVELS[sel.level - 1].t }}、{{ KIND[sel.kind] }}、目安 {{ sel.hours }} 時間)</p>
      <p><b>できるようになること:</b> {{ sel.goal }}</p>
      <p v-if="needs.size"><b>先に終えておくもの:</b> 青い枠の {{ needs.size }} 本(目安 {{ hours }} 時間)。直前に要るのは、{{ sel.needs.map(i => node(i).title).join('、') }}</p>
      <p v-else><b>先に終えておくもの:</b> なし。ここから始められる</p>
      <p><b>この後に続くもの:</b> {{ next.length ? next.map(n => n.title).join('、') : 'なし。ここが行き先の 1 つ' }}</p>
    </div>
    <div class="map" role="radiogroup" aria-label="カリキュラムを選ぶと、先に終えておくものが分かる">
      <span class="hd"></span>
      <span v-for="l in LEVELS" :key="l.v" class="hd">{{ l.t }}</span>
      <template v-for="s in stages" :key="s.key">
        <span class="st">{{ s.order }}. {{ s.title }}</span>
        <div v-for="l in LEVELS" :key="l.v" class="cell">
          <button v-for="n in at(s.key, l.v)" :key="n.id" role="radio" :aria-checked="cur === n.id"
            :data-s="state(n.id)" :data-k="n.kind" @click="cur = n.id">
            <span v-if="state(n.id) === 'need'" class="mk">先に</span>{{ n.title }}
          </button>
        </div>
      </template>
    </div>
  </div>
</template>

<style scoped>
.map { display: grid; grid-template-columns: 9em repeat(3, minmax(150px, 1fr)); min-width: 620px; font-size: 13px }
.map > * { padding: 6px; border-bottom: 1px solid var(--vp-c-divider) }
.hd { font-weight: 600; text-align: center }
.st { font-weight: 600; line-height: 1.5 }
.cell { display: flex; flex-wrap: wrap; gap: 6px; align-content: flex-start; border-left: 1px solid var(--vp-c-divider) }
.cell button { padding: 3px 8px; font-size: 13px; line-height: 1.5; text-align: left; border: 1px solid var(--fx-neutral-line); border-radius: 6px; background: var(--fx-neutral-bg) }
.cell button:not([data-k="must"]) { border-style: dashed }
.cell button[data-s="need"] { background: var(--fx-accent-bg); border-color: var(--fx-accent) }
.cell button[data-s="cur"] { background: var(--fx-accent); border-color: var(--fx-accent); color: var(--vp-c-bg); font-weight: 600 }
.mk { margin-right: 4px; font-size: 12px; font-weight: 600; color: var(--fx-accent) }
.info { margin-bottom: 12px; font-size: 14px; min-height: 11em }
.info p { margin: 4px 0; line-height: 1.7 }
</style>
