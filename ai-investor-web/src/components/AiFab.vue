<template>
  <div 
    v-if="isVisible"
    ref="panel"
    class="fixed z-[9999] flex flex-col font-sans select-none ai-fab-container"
    :style="panelStyle"
  >
    <!-- 状态 A: 最小化 (悬浮球) -->
    <div 
      v-if="isMinimized"
      class="w-full h-full flex flex-col items-center justify-center cursor-move group relative"
      @mousedown="startDragAction"
    >
      <div class="relative w-16 h-16 rounded-[24px] bg-gradient-to-br from-orange-500 to-amber-500 shadow-[0_8px_24px_rgba(249,115,22,0.3)] flex items-center justify-center border-2 border-white group-hover:scale-105 transition-all duration-300 ease-out">
         <n-icon size="32" color="white">
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><path fill="currentColor" d="M12 2a2 2 0 0 1 2 2c0 .74-.4 1.39-1 1.73V7h1a7 7 0 0 1 7 7h1a1 1 0 0 1 1 1v3a1 1 0 0 1-1 1h-1v1a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-1H2a1 1 0 0 1-1-1v-3a1 1 0 0 1 1-1h1a7 7 0 0 1 7-7V5.73C9.4 5.39 9 4.74 9 4a2 2 0 0 1 2-2M7.5 13A2.5 2.5 0 0 0 5 15.5A2.5 2.5 0 0 0 7.5 18a2.5 2.5 0 0 0 2.5-2.5A2.5 2.5 0 0 0 7.5 13m9 0a2.5 2.5 0 0 0-2.5 2.5a2.5 2.5 0 0 0 2.5 2.5a2.5 2.5 0 0 0 2.5-2.5a2.5 2.5 0 0 0-2.5-2.5M12 11a5 5 0 0 0-5 5v1c0 1.1.9 2 2 2h6a2 2 0 0 0 2-2v-1a5 5 0 0 0-5-5"/></svg>
         </n-icon>
      </div>
      <div class="mt-2 px-3 py-1 bg-white/95 border border-orange-100 text-orange-600 text-[12px] font-bold rounded-full shadow-lg backdrop-blur-sm">
        智能顾问
      </div>
    </div>

    <!-- 状态 B: 展开模式 (聊天窗口) -->
    <div 
      v-else
      class="flex flex-col w-full h-full bg-white rounded-2xl shadow-2xl border border-orange-100 overflow-hidden"
    >
      <!-- 窗口头部 -->
      <div 
        class="h-14 bg-gradient-to-r from-orange-500 to-orange-600 flex items-center justify-between px-5 cursor-move shrink-0 shadow-sm"
        @mousedown="startDragAction"
      >
        <div class="flex items-center gap-2">
            <n-icon size="20" color="white"><hardware-chip-outline /></n-icon>
            <span class="text-white font-bold text-[15px] tracking-wide">AI 投资顾问</span>
        </div>
        <div class="flex items-center gap-1">
            <button @mousedown.stop @click="toggleHistory" class="p-1.5 rounded-lg hover:bg-white/20 text-white transition-colors" title="历史记录">
                <time-outline class="w-5 h-5" />
            </button>
            <button @mousedown.stop @click="isMinimized = true" class="p-1.5 rounded-lg hover:bg-white/20 text-white transition-colors">
                <remove-outline class="w-6 h-6" />
            </button>
        </div>
      </div>

      <!-- 主体内容区 -->
      <div class="flex-1 flex overflow-hidden relative bg-[#fafafa]">
        <!-- 左侧历史记录面板 -->
        <transition name="pop-in">
            <div v-if="showHistory" class="absolute inset-y-0 left-0 w-48 bg-white border-r border-gray-100 z-30 flex flex-col shadow-lg">
                <div class="p-3 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                    <span class="text-xs font-bold text-gray-500">会话历史</span>
                    <button @click="startNewChat" class="bg-orange-500 hover:bg-orange-600 text-white text-xs px-2 py-1 rounded transition-colors">新会话</button>
                </div>
                <div class="flex-1 overflow-y-auto p-2 custom-scrollbar">
                    <div 
                        v-for="h in historyList" 
                        :key="h.sessionId" 
                        @click="handleLoadHistory(h.sessionId)"
                        class="px-3 py-2 text-xs text-gray-600 hover:bg-orange-50 hover:text-orange-600 rounded cursor-pointer truncate mb-1 transition-colors"
                        :class="{'bg-orange-50 text-orange-600 font-bold': conversationId === h.sessionId}"
                    >
                        {{ h.title || '新对话' }}
                    </div>
                </div>
            </div>
        </transition>

        <!-- 对话展示区域 -->
        <div id="msg-box" class="flex-1 overflow-y-auto p-5 space-y-6 custom-scrollbar" @click="showHistory = false">
             <!-- 空状态 -->
             <div v-if="messages.length === 0" class="h-full flex flex-col items-center justify-center space-y-4 opacity-80">
                 <div class="w-16 h-16 bg-white rounded-2xl shadow-sm flex items-center justify-center border border-gray-100">
                    <n-icon size="32" class="text-orange-500"><chatbubble-ellipses-outline /></n-icon>
                 </div>
                 <p class="text-gray-500 font-medium text-sm">有什么可以帮您？</p>
                 <div class="flex flex-wrap gap-2 justify-center max-w-[90%]">
                     <button 
                        v-for="(q, index) in quickQuestions" 
                        :key="index" 
                        @click="handleQuickQuestion(q.text)" 
                        class="px-3 py-1.5 bg-white border border-gray-200 hover:border-orange-400 hover:text-orange-500 hover:bg-orange-50 rounded-full text-xs text-gray-600 transition-all shadow-sm flex items-center gap-1.5"
                     >
                         <n-icon size="14"><component :is="q.icon" /></n-icon>
                         {{ q.text }}
                     </button>
                 </div>
             </div>

             <!-- 消息渲染 -->
             <div 
                v-for="(msg, i) in messages" 
                :key="i"
                class="flex w-full animate-fade-in"
                :class="msg.role === 'user' ? 'justify-end' : 'justify-start items-start'"
             >
                <div v-if="msg.role === 'assistant'" class="w-8 h-8 rounded-lg bg-white border border-gray-100 flex items-center justify-center mr-2 shrink-0 shadow-sm">
                    <img src="https://api.dicebear.com/7.x/bottts/svg?seed=ai-investor&backgroundColor=transparent" class="w-6 h-6" />
                </div>
                <div 
                    class="max-w-[85%] p-3.5 text-sm leading-relaxed shadow-sm"
                    :class="msg.role === 'user' ? 'bg-orange-500 text-white rounded-2xl rounded-tr-sm' : 'bg-white text-gray-800 rounded-2xl rounded-tl-sm border border-gray-100'"
                >
                    <div v-if="msg.role === 'assistant'" class="markdown-body" v-html="renderMarkdown(msg.content)"></div>
                    <span v-else>{{ msg.content }}</span>
                </div>
             </div>

             <div v-if="isTyping && !isAiStreaming" class="flex justify-start items-center ml-10">
                 <div class="bg-gray-100 px-4 py-2 rounded-full flex gap-1">
                     <span class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce"></span>
                     <span class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce delay-150"></span>
                     <span class="w-1.5 h-1.5 bg-gray-400 rounded-full animate-bounce delay-300"></span>
                 </div>
             </div>
        </div>
      </div>

      <!-- 底部输入框 -->
      <div class="p-3 bg-white border-t border-gray-100 flex gap-2 shrink-0 items-center">
        <input 
            v-model="inputText" 
            @keyup.enter="handleSend" 
            class="flex-1 bg-gray-50 text-gray-700 text-[13px] px-4 py-2.5 rounded-lg border border-gray-200 focus:border-orange-500 focus:bg-white focus:outline-none transition-all placeholder-gray-400" 
            placeholder="输入您的问题..." 
        />
        <button 
            @click="handleSend"
            class="w-10 h-10 flex items-center justify-center bg-orange-500 hover:bg-orange-600 text-white rounded-lg shadow-md transition-all disabled:opacity-50"
            :disabled="isTyping || !inputText.trim()"
        >
            <arrow-forward-outline class="w-5 h-5" />
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { v4 as uuidv4 } from 'uuid'
import { useMessage, NIcon } from 'naive-ui'
import { RemoveOutline, TimeOutline, HardwareChipOutline, ArrowForwardOutline, ChatbubbleEllipsesOutline, TrendingUpOutline, CartOutline, WalletOutline, SearchOutline } from '@vicons/ionicons5'
import { marked } from 'marked'
import request from '../api/request'

const route = useRoute()
const userStore = useUserStore()
const message = useMessage()
const isVisible = computed(() => !['Login', 'Register'].includes(route.name))
const isMinimized = ref(true) // 🔒 默认必须最小化，绝对不让它自动弹出来
const showHistory = ref(false)

const messages = ref([])
const inputText = ref('')
const isTyping = ref(false)
const isAiStreaming = ref(false)
const conversationId = ref(uuidv4())
const historyList = ref([])
const isLoadingHistory = ref(false)

// --- 交互与拖拽逻辑 ---
const panel = ref(null)
const curX = ref(0)
const curY = ref(0)
const curW = ref(380)
const curH = ref(580)
const moves = ref(0)

const panelStyle = computed(() => ({
    width: isMinimized.value ? '64px' : `${curW.value}px`,
    height: isMinimized.value ? '64px' : `${curH.value}px`,
    right: '32px',
    bottom: '40px',
    transform: `translate3d(${curX.value}px, ${curY.value}px, 0)`,
    // 拖拽过程中禁用 transition 保证性能和“跟手”感
    transition: moves.value > 0 ? 'none' : 'all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1)'
}))

const startDragAction = (e) => {
    if (e.target.closest('button, input')) return
    e.preventDefault()
    moves.value = 0
    const startX = e.clientX
    const startY = e.clientY
    const initX = curX.value
    const initY = curY.value

    const onMove = (me) => {
        moves.value++
        curX.value = initX + (me.clientX - startX)
        curY.value = initY + (me.clientY - startY)
    }

    const onUp = () => {
        document.removeEventListener('mousemove', onMove)
        document.removeEventListener('mouseup', onUp)
        if (moves.value < 5 && isMinimized.value) isMinimized.value = false
        // 延迟清空 moves，给 transition 恢复预留一点点时间
        setTimeout(() => { moves.value = 0 }, 50)
    }
    document.addEventListener('mousemove', onMove)
    document.addEventListener('mouseup', onUp)
}

const startResizeAction = (e) => {
    e.preventDefault()
    const sW = curW.value
    const sH = curH.value
    const sX = e.clientX
    const sY = e.clientY
    
    const onResizing = (me) => {
        curW.value = Math.max(320, sW + (me.clientX - sX))
        curH.value = Math.max(450, sH + (me.clientY - sY))
    }
    
    const onStop = () => {
        document.removeEventListener('mousemove', onResizing)
        document.removeEventListener('mouseup', onStop)
    }
    document.addEventListener('mousemove', onResizing)
    document.addEventListener('mouseup', onStop)
}

const quickQuestions = [
    { text: '项目用了哪些技术？', icon: HardwareChipOutline },
    { text: '什么是市盈率PE？', icon: ChatbubbleEllipsesOutline },
    { text: '推荐今日潜力股', icon: TrendingUpOutline },
    { text: '帮我买100股茅台', icon: CartOutline },
    { text: '什么是K线图？', icon: SearchOutline },
    { text: '查看我的持仓', icon: WalletOutline }
]

// 🔍 懒加载列表：只有用户主动点击时才去查
const toggleHistory = () => {
    showHistory.value = !showHistory.value
    if (showHistory.value) {
        fetchHistory()
    }
}

const fetchHistory = async () => {
    if (!localStorage.getItem('token')) return
    
    isLoadingHistory.value = true
    try {
        const res = await request.get('/chat/historys')
        historyList.value = res.data || []
    } catch(e) { 
        console.error('获取历史记录失败:', e) 
    } finally {
        isLoadingHistory.value = false
    }
}

const handleLoadHistory = async (id) => {
    if (!id) return
    try {
        const res = await request.get(`/chat/history/${id}`)
        messages.value = (res.data || []).map(m => ({ 
            role: m.role, 
            content: m.content 
        }))
        conversationId.value = id
        showHistory.value = false
        // 恢复历史时不自动展开，保持用户当前状态
        scroll()
    } catch(e) { console.error('加载对话详情失败:', e) }
}

const startNewChat = () => {
    conversationId.value = uuidv4()
    messages.value = []
    showHistory.value = false
}

const handleQuickQuestion = (text) => {
    inputText.value = text
    handleSend()
}

const handleSend = async () => {
    const text = inputText.value.trim()
    if (!text || isTyping.value) return
    
    messages.value.push({ role: 'user', content: text })
    inputText.value = ''
    isTyping.value = true
    isAiStreaming.value = false
    await scroll()

    try {
        const token = localStorage.getItem('token')
        const response = await fetch(`/api/chat?message=${encodeURIComponent(text)}&conversationId=${conversationId.value}`, {
            headers: { 'Authorization': token || '' }
        })
        
        if (!response.ok) throw new Error('网络异常')

        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        let aiIndex = -1
        let buffer = ''
        let fullContent = ''
        let hasRefreshed = false

        while (true) {
            const { done, value } = await reader.read()
            if (done) break
            
            buffer += decoder.decode(value, { stream: true })
            const lines = buffer.split('\n')
            buffer = lines.pop()

            for (const line of lines) {
                if (line.startsWith('data:')) {
                    const content = line.slice(5)
                    if (content.trim() === '[DONE]') continue
                    
                    if (aiIndex === -1) {
                        isAiStreaming.value = true
                        messages.value.push({ role: 'assistant', content: '' })
                        aiIndex = messages.value.length - 1
                    }
                    messages.value[aiIndex].content += content
                    fullContent += content
                    scroll()

                    // 🔍 智能刷新机制：检测到成交关键词时，执行“多段刷新策略”
                    if (!hasRefreshed && (
                        fullContent.includes('成功') || 
                        fullContent.includes('已为您执行') || 
                        fullContent.includes('交易完成') ||
                        fullContent.includes('成交')
                    )) {
                        hasRefreshed = true
                        console.log('检测到交易成功，触发多级刷新...')
                        
                        // 1. 弹出通知 (这是之前缺失的)
                        message.success('AI 交易指令已发送，正在同步数据...', { duration: 3000 })
                        
                        // 2. 触发全局刷新事件
                        window.dispatchEvent(new Event('trade-success'))
                        
                        // 3. 延迟多次刷新 (给数据库一点时间)
                        setTimeout(() => window.dispatchEvent(new Event('trade-success')), 800)
                        setTimeout(() => window.dispatchEvent(new Event('trade-success')), 2000)
                    }
                }
            }
        }
    } catch (e) {
        messages.value.push({ role: 'assistant', content: '抱歉，暂时无法连接 AI 助理。' })
    } finally {
        isTyping.value = false
        isAiStreaming.value = false
        if (showHistory.value) fetchHistory()
    }
}

const renderMarkdown = (t) => marked(t || '')
const scroll = async () => { 
    await nextTick()
    const b = document.getElementById('msg-box')
    if (b) b.scrollTo({ top: b.scrollHeight, behavior: 'smooth' }) 
}

// 💡 核心修复：防串号机制 (Data Isolation)
// 监听用户 ID 变化。一旦 ID 变了（比如退出登录变为 undefined，或者换人登录），
// 立即清空所有屏幕上的聊天记录，防止下一个用户看到上一个人的隐私。
watch(() => userStore.userInfo?.id, (newId, oldId) => {
    if (newId !== oldId) {
        console.log('用户身份变更，清理会话状态...')
        messages.value = []
        historyList.value = []
        conversationId.value = uuidv4()
        isMinimized.value = true // 换人登录后，自动收起窗口，保持整洁
    }
}, { immediate: true })

onMounted(() => {
    // ❌ 删除原来的自动恢复逻辑，不再自动加载任何历史
    // 保持界面干净，只有用户想看的时候才看
})
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #d1d5db; border-radius: 4px; }
.markdown-body :deep(p) { margin-bottom: 0.8rem; line-height: 1.6; }
.markdown-body :deep(strong) { color: #ea580c; }
@keyframes slideUp { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.animate-fade-in { animation: slideUp 0.3s ease-out both; }
.pop-in-enter-active { transition: all 0.2s ease-out; }
.pop-in-enter-from { transform: translateX(-100%); opacity: 0; }
</style>
