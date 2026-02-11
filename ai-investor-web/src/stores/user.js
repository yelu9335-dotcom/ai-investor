// 🔍 Pinia Store: 状态管理
// 作用：存储全局数据，类似后端的 ThreadLocal 或 Session
// 比如：用户信息、token，任何组件都能访问

import { defineStore } from 'pinia'
import { ref } from 'vue'

// 🔍 defineStore: 定义一个 store
// 第一个参数 'user' 是 store 的唯一 ID
export const useUserStore = defineStore('user', () => {
    // 🔍 ref: Vue 3 响应式数据，值变化时页面自动更新
    const token = ref(localStorage.getItem('token') || '')
    const userInfo = ref(null)

    // 🔍 登录成功后调用，保存 token
    // 关键修复：必须先写 localStorage，再更新响应式状态
    // 否则组件监听到状态变化时，request 拦截器读到的还是旧 token
    const setToken = (tokenStr) => {
        // 兼容性处理：如果传进来的是对象（比如 {token: 'xxx'}），提取 token
        const finalToken = (typeof tokenStr === 'object' && tokenStr !== null) ? (tokenStr.token || tokenStr) : tokenStr

        localStorage.setItem('token', finalToken)
        token.value = finalToken
    }

    // 🔍 保存用户信息
    const setUserInfo = (info) => {
        userInfo.value = info
    }

    // 🔍 退出登录
    const logout = () => {
        token.value = ''
        userInfo.value = null
        localStorage.removeItem('token')
    }

    // 🔍 重新获取用户信息（比如交易后刷新余额）
    const fetchUserInfo = async () => {
        try {
            // 注意：因为 request.js 引用了 store，为了避免循环依赖，我们在调用时引入 API
            const { getUserInfo } = await import('../api/user')
            const res = await getUserInfo()
            if (res.data) {
                userInfo.value = res.data
            }
        } catch (e) {
            console.error('获取用户信息失败:', e)
        }
    }

    // 🔍 返回需要暴露的数据和方法
    return {
        token,
        userInfo,
        setToken,
        setUserInfo,
        logout,
        fetchUserInfo
    }
})

