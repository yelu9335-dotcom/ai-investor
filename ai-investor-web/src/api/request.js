// 🔍 Axios: HTTP 请求库
// 作用：发送 HTTP 请求到后端
// 类比后端：RestTemplate / WebClient

import axios from 'axios'
import router from '../router'

// 🔍 创建 axios 实例，配置基础 URL 和超时时间
const request = axios.create({
    baseURL: '/api',     // 所有请求自动加上 /api 前缀
    timeout: 30000       // 超时时间 30 秒（AI 对话可能比较久）
})

// 🔍 请求拦截器：每次发请求前执行
// 类比后端：Spring 的 HandlerInterceptor.preHandle()
request.interceptors.request.use(
    (config) => {
        // 从 localStorage 获取 token（不用 pinia 是因为拦截器可能在 pinia 初始化前执行）
        const token = localStorage.getItem('token')
        if (token) {
            // 🔍 在请求头加上 Authorization，后端用这个验证身份
            config.headers['Authorization'] = token
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 🔍 响应拦截器：每次收到响应后执行
// 类比后端：Spring 的 HandlerInterceptor.postHandle()
request.interceptors.response.use(
    (response) => {
        // 🔍 后端返回的数据结构：{ code: 200, message: "xxx", data: {...} }
        const res = response.data

        // 后端返回 code 不是 200，说明出错了
        if (res.code !== 200) {
            // 可以在这里统一处理错误提示
            console.error('请求失败:', res.message)

            // 401 表示未登录或 token 过期
            if (res.code === 401) {
                // 清除本地 token，跳转登录页
                localStorage.removeItem('token')
                router.push('/login')
            }

            return Promise.reject(new Error(res.message || '请求失败'))
        }

        // 成功就返回 data 部分
        return res
    },
    (error) => {
        console.error('网络错误:', error)
        return Promise.reject(error)
    }
)

export default request
