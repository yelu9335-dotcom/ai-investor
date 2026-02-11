// 🔍 Vue Router: 前端路由
// 作用：根据 URL 显示不同的页面组件，不需要刷新页面
// 类比后端：Spring MVC 的 @RequestMapping

import { createRouter, createWebHistory } from 'vue-router'

// 🔍 路由配置：URL 路径 -> 组件
const routes = [
    {
        path: '/login',
        name: 'Login',
        // 🔍 () => import(): 懒加载，访问这个路由时才加载组件，提升首屏速度
        component: () => import('../views/auth/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/auth/Register.vue')
    },
    {
        path: '/monitor',
        name: 'Monitor',
        component: () => import('../views/MarketMonitor.vue')
    },
    {
        // 🔍 主布局路由，包含顶部导航
        path: '/',
        component: () => import('../layouts/MainLayout.vue'),
        // 🔍 children: 嵌套路由，这些页面都在 MainLayout 里面显示
        children: [
            {
                path: '',  // 默认显示首页
                name: 'Home',
                component: () => import('../views/Home.vue')
            },
            {
                path: 'market',
                name: 'Market',
                component: () => import('../views/Market.vue')
            },
            {
                path: 'holding',
                name: 'Holding',
                component: () => import('../views/Holding.vue')
            },
            {
                path: 'trade-record',
                name: 'TradeRecord',
                component: () => import('../views/TradeRecord.vue')
            },
            {
                path: 'rank',
                name: 'Rank',
                component: () => import('../views/Rank.vue')
            },
            {
                path: 'chat',
                name: 'Chat',
                component: () => import('../views/Chat.vue')
            },
            {
                path: 'admin',
                name: 'Admin',
                component: () => import('../views/Admin.vue'),
                meta: { requiresAdmin: true }  // 标记需要管理员权限
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('../views/Profile.vue')
            },
            {
                path: 'notifications',
                name: 'Notifications',
                component: () => import('../views/Notification.vue')
            }
        ]
    }
]

// 🔍 createRouter: 创建路由实例
// createWebHistory: 使用 HTML5 History 模式（URL 没有 # 号）
const router = createRouter({
    history: createWebHistory(),
    routes
})

// 🔍 路由守卫：每次跳转前检查
// to: 要去的页面，from: 来自的页面
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.path !== '/login' && to.path !== '/register' && !token) {
        next('/login')
    } else {
        next()  // 放行
    }
})

export default router
