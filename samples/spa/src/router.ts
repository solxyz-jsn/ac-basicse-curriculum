import { createRouter, createWebHistory } from 'vue-router'

// #region routes
export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/orders' },
    { path: '/orders', component: () => import('./pages/OrderList.vue') },
    { path: '/orders/new', component: () => import('./pages/OrderNew.vue') },
    { path: '/orders/:orderNo', component: () => import('./pages/OrderDetail.vue'), props: true },
    { path: '/:rest(.*)*', component: () => import('./pages/NotFound.vue') }
  ]
})
// #endregion routes
