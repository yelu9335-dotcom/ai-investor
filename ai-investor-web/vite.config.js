import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 🔍 defineConfig: Vite 的配置函数
export default defineConfig({
  plugins: [vue()],

  // 🔍 server.proxy: 开发环境代理配置
  // 为什么需要：前端跑在 5173 端口，后端跑在 8080 端口
  // 浏览器有"同源策略"，不同端口算跨域，请求会被拦截
  // 解决方案：前端请求发给自己（5173），Vite 帮你转发给后端（8080）
  server: {
    proxy: {
      // 所有 /api 开头的请求，转发到后端
      '/api': {
        target: 'http://localhost:8080',  // 你的 Spring Boot 地址
        changeOrigin: true,  // 修改请求头的 Origin，让后端以为是同源请求
      },
      // WebSocket 代理
      '/ws': {
        target: 'ws://localhost:8080',
        ws: true,  // 启用 WebSocket 代理
      }
    }
  }
})
