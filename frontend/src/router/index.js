import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    children: [
      {
        path: '',
        name: 'FilingList',
        component: () => import('@/views/FilingList.vue')
      },
      {
        path: 'filing/create',
        name: 'FilingCreate',
        component: () => import('@/views/FilingForm.vue')
      },
      {
        path: 'filing/edit/:id',
        name: 'FilingEdit',
        component: () => import('@/views/FilingForm.vue')
      },
      {
        path: 'filing/detail/:id',
        name: 'FilingDetail',
        component: () => import('@/views/FilingDetail.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
