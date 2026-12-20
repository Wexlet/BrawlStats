import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import App from './App.vue'
import HomeView from './views/HomeView.vue'
import PlayerView from './views/PlayerView.vue'
import WinrateView from './views/WinrateView.vue'
import './style.css'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: HomeView },
    { path: '/player/:tag', component: PlayerView },
    { path: '/winrate/:tag', component: WinrateView }
  ]
})

createApp(App).use(router).mount('#app')
