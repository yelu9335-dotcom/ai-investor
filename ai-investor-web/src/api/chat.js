// AI 对话相关 API
import request from './request'

// 获取会话列表
// GET /api/chat/historys
export const getSessionList = () => {
    return request.get('/chat/historys')
}

// 获取会话历史消息
// GET /api/chat/history/{session_id}
export const getSessionMessages = (sessionId) => {
    return request.get(`/chat/history/${sessionId}`)
}

// 发送消息（SSE 流式）
// GET /api/chat?message=xxx&conversationId=xxx
// 返回 text/event-stream
export const sendMessageStream = async (message, conversationId, onChunk, onDone) => {
    const token = localStorage.getItem('token')

    try {
        const response = await fetch(`/api/chat?message=${encodeURIComponent(message)}&conversationId=${conversationId}`, {
            method: 'GET',
            headers: {
                'Authorization': token
            }
        })

        if (!response.ok) {
            throw new Error('请求失败')
        }

        const reader = response.body.getReader()
        const decoder = new TextDecoder()

        while (true) {
            const { done, value } = await reader.read()
            if (done) {
                onDone && onDone()
                break
            }

            const text = decoder.decode(value)
            // SSE 直接是文本内容
            onChunk && onChunk(text)
        }
    } catch (error) {
        console.error('SSE 连接失败:', error)
        throw error
    }
}
