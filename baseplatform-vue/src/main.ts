import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import App from './App.vue'
import './styles/global.css'

/**
 * 路由配置——使用 hash 模式，配合后端 PageController 做 SPA 回退。
 */
const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/login',
      name: 'Login',
      component: () => import('./views/Login.vue'),
    },
    {
      path: '/drones',
      name: 'DroneList',
      component: () => import('./views/DroneList.vue'),
    },
    {
      path: '/drones/new',
      name: 'DroneCreate',
      component: () => import('./views/DroneForm.vue'),
    },
    {
      path: '/drones/:id/edit',
      name: 'DroneEdit',
      component: () => import('./views/DroneForm.vue'),
    },
  ],
})

const app = createApp(App)
app.use(router)
app.mount('#app')
