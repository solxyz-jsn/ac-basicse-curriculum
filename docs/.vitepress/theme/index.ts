import DefaultTheme from 'vitepress/theme'
import type { Theme } from 'vitepress'
import Layout from './Layout.vue'
import Quiz from './components/Quiz.vue'
import Figure from './components/Figure.vue'
import Compare from './components/Compare.vue'
import Try from './components/Try.vue'
import CurriculumCatalog from './components/CurriculumCatalog.vue'
import { initEmbed } from './embed'
import './style.css'

export default {
  extends: DefaultTheme,
  Layout,
  enhanceApp({ app, router }) {
    app.component('Quiz', Quiz)
    app.component('Figure', Figure)
    app.component('Compare', Compare)
    app.component('Try', Try)
    app.component('CurriculumCatalog', CurriculumCatalog)
    if (typeof window !== 'undefined') initEmbed(router)
  }
} satisfies Theme
