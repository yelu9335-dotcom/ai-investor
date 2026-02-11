// 🔍 createApp: Vue 3 的入口函数，创建应用实例
import { createApp } from 'vue'

// 🔍 createPinia: Pinia 状态管理，类似全局变量存储
import { createPinia } from 'pinia'

// 🔍 naive-ui: 组件库，提供现成的 UI 组件
import naive from 'naive-ui'

// 引入路由配置
import router from './router'

// 引入全局样式
import './style.css'

// 引入根组件
import App from './App.vue'

// 🔍 创建应用的流程：
// 1. createApp(App) - 创建应用实例，App 是根组件
// 2. use(pinia) - 安装 Pinia 插件（状态管理）
// 3. use(router) - 安装路由插件
// 4. use(naive) - 安装 Naive UI 组件库
// 5. mount('#app') - 挂载到 index.html 的 <div id="app">

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)    // 状态管理
app.use(router)   // 路由
app.use(naive)    // UI组件库

app.mount('#app')
