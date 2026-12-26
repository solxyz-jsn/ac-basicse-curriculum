import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import StockList from './StockList.vue'
import StockNew from './StockNew.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/stocks', component: StockList },
    { path: '/stocks/new', component: StockNew },
    { path: '/:rest(.*)*', redirect: '/stocks' }
  ]
})
createApp(App).use(router).mount('#app')
