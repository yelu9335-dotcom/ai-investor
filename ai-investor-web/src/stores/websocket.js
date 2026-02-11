// WebSocket 全局 Store
// 用于管理整个应用的 WebSocket 连接，避免重复连接
import { defineStore } from 'pinia'
import { ref, reactive, onUnmounted } from 'vue'

export const useWebSocketStore = defineStore('websocket', () => {
    const ws = ref(null)
    const isConnected = ref(false)
    const logs = ref([]) // 消息日志，用于控制台展示
    const marketData = reactive(new Map()) // 行情数据，使用 reactive 包裹 Map 以支持响应式

    let reconnectTimer = null

    // 添加日志
    const addLog = (type, content) => {
        const timestamp = new Date().toLocaleTimeString('zh-CN', { hour12: false })
        logs.value.push({ type, content, timestamp })
        // 限制日志条数，避免内存溢出
        if (logs.value.length > 100) {
            logs.value.shift()
        }
    }

    const connect = () => {
        if (ws.value && ws.value.readyState === WebSocket.OPEN) {
            addLog('info', '已经连接，无需重复连接')
            return
        }

        const token = localStorage.getItem('token')
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        const wsUrl = `${protocol}//${window.location.host}/ws/market${token ? '?token=' + token : ''}`

        addLog('info', `正在连接 ${wsUrl}...`)

        ws.value = new WebSocket(wsUrl)

        ws.value.onopen = () => {
            addLog('success', '连接成功！')
            isConnected.value = true
            if (reconnectTimer) {
                clearInterval(reconnectTimer)
                reconnectTimer = null
            }
        }

        ws.value.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data)

                // 行情数据预处理（保持原始数据，信任后端计算成果）
                const processStock = (stock) => {
                    // 1. 优先使用后端计算好的字段
                    if (stock.changePercent !== undefined && stock.changePercent !== null) {
                        return stock
                    }
                    // 2. 如果后端没给，前端根据昨日收盘或今日开盘手动保底计算一次
                    const refPrice = stock.closePrice || stock.openPrice
                    if (stock.currentPrice && refPrice && refPrice !== 0) {
                        stock.changePercent = ((stock.currentPrice - refPrice) / refPrice) * 100
                    } else {
                        stock.changePercent = 0
                    }
                    return stock
                }

                if (data.type === 'Trade' || data.type === 'TRADE_SUCCESS') {
                    // 交易成功通知
                    addLog('trade', `交易通知: ${data.title || '交易成功'}`)

                    // 1. 权限校验：确保只刷新当前用户的页面
                    const currentUser = localStorage.getItem('user')
                    let currentUserId = null
                    if (currentUser) {
                        try { currentUserId = JSON.parse(currentUser).id } catch (e) { }
                    }

                    // 如果消息里指定了 userId，且与当前登录用户不符，则忽略
                    if (data.userId && currentUserId && data.userId !== currentUserId) {
                        return
                    }

                    // 2. 核心：触发全局事件，通知 Profile.vue 和 TradeRecord.vue 刷新数据
                    window.dispatchEvent(new Event('trade-success'))

                    // 3. 弹窗提示
                    if (window.$notification) {
                        window.$notification.success({
                            content: data.title || '交易成功',
                            description: data.content || '您的交易请求已成功执行，资产数据已刷新。',
                            duration: 3000,
                            keepAliveOnHover: true
                        })
                    }
                } else if (data.type === 'Notify') {
                    addLog('notify', `系统通知: ${data.title || ''} - ${data.content || ''}`)
                    if (window.$notification) {
                        window.$notification.info({
                            content: data.title || '系统通知',
                            meta: data.content,
                            duration: 3000
                        })
                    }
                } else if (Array.isArray(data)) {
                    // 批量行情
                    data.forEach(stock => {
                        marketData.set(stock.code, processStock(stock))
                    })
                    addLog('data', `收到 ${data.length} 条行情数据`)
                } else if (data.code) {
                    // 单条行情
                    marketData.set(data.code, processStock(data))
                    addLog('data', `行情更新: ${data.code}`)
                } else {
                    addLog('info', `收到消息: ${JSON.stringify(data).substring(0, 50)}...`)
                }
            } catch (e) {
                addLog('error', `解析失败: ${e.message}`)
            }
        }

        ws.value.onclose = () => {
            addLog('warn', '连接断开')
            isConnected.value = false
            reconnect()
        }

        ws.value.onerror = (error) => {
            addLog('error', '发生错误')
            ws.value.close()
        }
    }

    const reconnect = () => {
        if (reconnectTimer) return
        addLog('info', '5秒后尝试重连...')
        reconnectTimer = setInterval(() => {
            connect()
        }, 5000)
    }

    const disconnect = () => {
        if (ws.value) {
            ws.value.close()
            ws.value = null
            addLog('info', '已手动断开连接')
        }
        if (reconnectTimer) {
            clearInterval(reconnectTimer)
            reconnectTimer = null
        }
    }

    const clearLogs = () => {
        logs.value = []
    }

    return {
        isConnected,
        logs,
        marketData,
        connect,
        disconnect,
        clearLogs
    }
})
