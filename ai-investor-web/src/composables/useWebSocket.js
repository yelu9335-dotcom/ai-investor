import { ref, onUnmounted } from 'vue'

export function useWebSocket(url) {
    const ws = ref(null)
    const isConnected = ref(false)
    const messages = ref([])
    // 存储最新的股票数据 map: code -> data
    const marketData = ref(new Map())

    let reconnectTimer = null

    const connect = () => {
        // 处理协议：如果是 https 就用 wss，否则 ws
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        // 如果是开发环境代理，直接用 ws://localhost:8080/ws/market
        // 这里的 url 传入 /ws/market
        const wsUrl = `${protocol}//${window.location.host}${url}`
        // 开发环境由 vite 代理转发，直接用相对路径或配置好的代理路径
        // 实际上我们在 vite.config.js 配置了 /ws -> ws://localhost:8080
        // 所以客户端连接 ws://localhost:5173/ws/market 就会被转发

        // 获取 token
        // 获取 token
        const token = localStorage.getItem('token')
        const fullUrl = token ? `${url}?token=${token}` : url

        ws.value = new WebSocket(fullUrl) // 传入完整的 url 或者 path

        ws.value.onopen = () => {
            console.log('WebSocket 连接成功')
            isConnected.value = true
            // 清除重连定时器
            if (reconnectTimer) {
                clearInterval(reconnectTimer)
                reconnectTimer = null
            }
        }

        ws.value.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data)
                // 假设后端推过来的是股票列表或单个股票更新
                // 更新 marketData
                if (data.type === 'Trade' || data.type === 'TRADE_SUCCESS') {
                    // 交易通知（兼容 AI 下单的 TRADE_SUCCESS 类型）
                    if (window.$notification) {
                        window.$notification.success({
                            content: data.title || '交易成功',
                            meta: data.content || 'AI 交易已完成',
                            duration: 3000,
                            keepAliveOnHover: true
                        })
                    }
                    // 刷新通知列表
                    if (window.$notificationStore) {
                        window.$notificationStore.fetchNotifications()
                    }
                } else if (data.type === 'Notify') {
                    // 系统通知
                    if (window.$notification) {
                        window.$notification.info({
                            content: data.title || '系统通知',
                            meta: data.content,
                            duration: 3000,
                            keepAliveOnHover: true
                        })
                    }
                } else if (Array.isArray(data)) {
                    data.forEach(stock => {
                        marketData.value.set(stock.code, stock)
                    })
                } else {
                    if (data.code) {
                        marketData.value.set(data.code, data)
                    }
                }
                // console.log('收到消息:', data)
            } catch (e) {
                console.error('WebSocket 解析消息失败:', e)
            }
        }

        ws.value.onclose = () => {
            console.log('WebSocket 连接断开')
            isConnected.value = false
            // 尝试重连
            reconnect()
        }

        ws.value.onerror = (error) => {
            console.error('WebSocket 错误:', error)
            ws.value.close()
        }
    }

    const reconnect = () => {
        if (reconnectTimer) return
        console.log('尝试重连...')
        reconnectTimer = setInterval(() => {
            connect()
        }, 5000) // 5秒重连一次
    }

    const close = () => {
        if (ws.value) {
            ws.value.close()
        }
    }

    // 组件卸载时自动断开
    onUnmounted(() => {
        close()
    })

    return {
        connect,
        close,
        isConnected,
        marketData
    }
}
