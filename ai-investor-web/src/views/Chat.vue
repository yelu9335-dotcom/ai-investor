<template>
  <div 
    ref="panel"
    class="fixed z-[9999] bg-[#1c1917] border border-stone-700 shadow-2xl rounded-lg flex flex-col overflow-hidden"
    :style="panelStyle"
  >
    <!-- 1. 最小化状态 -->
    <div 
      v-if="isMinimized"
      @click="toggleMinimize"
      class="w-full h-full flex items-center justify-center cursor-pointer hover:bg-stone-800 transition-colors group"
      @mousedown="startDrag"
    >
      <n-icon size="28" class="text-amber-500 group-hover:scale-110 transition-transform"><chatbubble-ellipses-outline /></n-icon>
    </div>

    <!-- 2. 展开状态 -->
    <template v-else>
      <!-- 拖拽 Header -->
      <div 
        class="bg-stone-900 h-10 flex items-center justify-between px-3 cursor-move border-b border-stone-800 select-none"
        @mousedown="startDrag"
      >
        <span class="text-xs font-bold text-stone-400">AI TRADING COPILOT</span>
        <div 
            @click.stop="toggleMinimize"
            class="hover:bg-stone-700 p-1 rounded cursor-pointer text-stone-500 hover:text-stone-300"
        >
            <remove-outline class="w-4 h-4" />
        </div>
      </div>

      <!-- 内容区 -->
      <div id="msg-box" class="flex-1 overflow-y-auto p-4 space-y-4 custom-scrollbar bg-[#1c1917]">
         <div v-for="(msg, i) in messages" :key="i" :class="['flex', msg.role==='user'?'justify-end':'justify-start']">
           <div :class="['max-w-[85%] p-2 px-3 text-sm rounded-lg border', msg.role==='user'?'bg-amber-900/30 text-amber-50 border-amber-800/50':'bg-stone-800 text-stone-300 border-stone-700']">
             <v-md-preview v-if="msg.role==='assistant'" :text="msg.content" class="assist-preview" />
             <span v-else>{{ msg.content }}</span>
           </div>
         </div>
      </div>

      <!-- 输入区 -->
      <div class="p-3 bg-stone-900 border-t border-stone-800 flex gap-2">
        <input v-model="inputVal" @keyup.enter="send" :disabled="loading" class="flex-1 bg-stone-800 text-stone-200 text-xs px-2 py-1.5 rounded border border-transparent focus:border-amber-600 focus:outline-none transition-colors" placeholder="指令..." />
        <button @click="send" :disabled="loading" class="px-3 py-1 bg-amber-700 hover:bg-amber-600 text-white text-xs font-bold rounded">发送</button>
      </div>

      <!-- 右下角 Resize 手柄 -->
      <div 
        class="absolute bottom-0 right-0 w-5 h-5 cursor-nwse-resize z-50 flex items-end justify-end p-0.5"
        @mousedown.stop="startResize"
      >
        <svg class="w-3 h-3 text-stone-600 fill-current" viewBox="0 0 24 24"><path d="M22 22H20V20H22V22ZM22 18H18V20H22V18ZM18 22H16V20H18V22ZM14 22H12V20H14V22Z"/></svg>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { NIcon } from 'naive-ui'
import { ChatbubbleEllipsesOutline, RemoveOutline } from '@vicons/ionicons5'

// DOM Ref
const panel = ref(null)

// 状态
const isMinimized = ref(false)
const inputVal = ref('')
const loading = ref(false)
const messages = ref([{ role: 'assistant', content: '您好，请吩咐。' }])

// 核心坐标状态 (不依赖 reactive，直接由 transform 控制视觉)
// 初始位置：右下角
let currentX = 0
let currentY = 0
let currentW = 380
let currentH = 500

// 初始 Style
const panelStyle = computed(() => {
    if (isMinimized.value) {
        return {
            width: '60px',
            height: '60px',
            right: '20px',
            bottom: '100px', // 悬浮球位置
            transform: `translate3d(${currentX}px, ${currentY}px, 0)` // 叠加偏移量
        }
    }
    return {
        width: `${currentW}px`,
        height: `${currentH}px`,
        right: '20px',
        bottom: '20px', // 默认展开在右下角
        transform: `translate3d(${currentX}px, ${currentY}px, 0)`
    }
})

// === 1. 拖拽引擎 (60FPS 高性能) ===
let startPageX = 0, startPageY = 0
let initialTranslateX = 0, initialTranslateY = 0

const startDrag = (e) => {
    e.preventDefault()
    startPageX = e.clientX
    startPageY = e.clientY
    initialTranslateX = currentX
    initialTranslateY = currentY
    
    document.addEventListener('mousemove', onDrag)
    document.addEventListener('mouseup', stopDrag)
}

const onDrag = (e) => {
    const dx = e.clientX - startPageX
    const dy = e.clientY - startPageY
    currentX = initialTranslateX + dx
    currentY = initialTranslateY + dy
    // 直接操作 DOM，跳过 Vue 渲染周期，极致丝滑
    if(panel.value) {
        panel.value.style.transform = `translate3d(${currentX}px, ${currentY}px, 0)`
    }
}

const stopDrag = () => {
    document.removeEventListener('mousemove', onDrag)
    document.removeEventListener('mouseup', stopDrag)
}

// === 2. Resize 引擎 ===
let startW = 0, startH = 0

const startResize = (e) => {
    e.preventDefault()
    startPageX = e.clientX
    startPageY = e.clientY
    startW = currentW
    startH = currentH
    document.addEventListener('mousemove', onResize)
    document.addEventListener('mouseup', stopResize)
}

const onResize = (e) => {
    // 往右下拖动是增加尺寸，往左上是减小
    // 注意：因为我们参照物是 right/bottom 定位的，所以逻辑要反过来？
    // 不，我们现在用的是 fixed + right/bottom。
    // 如果往右拉 (clientX 变大)，因为是 right 定位，其实宽应该变大。
    // 等等，Resize 最好还是用左上角定位。
    // 为了稳妥，我们用最简单的逻辑：Resize 只改变 width/height。
    
    const dx = e.clientX - startPageX
    const dy = e.clientY - startPageY
    
    // 逻辑修正：因为是 right: 20px, bottom: 20px 作为基准点
    // 鼠标往右移 (dx > 0) -> 宽度应该减小? 不，这反直觉。
    // 让我们用更直观的方式：Resize 时只加当前的 dx。
    
    // 只有当宽度增加时，窗口向左生长（因为 right 固定）。这很怪。
    // 修正：我们动态修改 width/heigh。
    const newW = startW + dx
    const newH = startH + dy
    
    if(newW > 300) currentW = newW
    if(newH > 400) currentH = newH
    
    if(panel.value) {
        panel.value.style.width = `${currentW}px`
        panel.value.style.height = `${currentH}px`
    }
}

const stopResize = () => {
    document.removeEventListener('mousemove', onResize)
    document.removeEventListener('mouseup', stopResize)
}

const toggleMinimize = () => {
    isMinimized.value = !isMinimized.value
    // 状态切换时，Vue 会重新渲染 style，我们需要把手动改写的值同步回去
    // 其实 Style computed 已经引用了 currentX/Y/W/H，但因为它们不是 reactive，所以这里需要强制 update
    // 这里的 trick 是：我们切换 isMinimized 本身就会触发重绘，所以 computed 会重新计算并应用当前的 currentX 等值。
    // 完美。
}

// === 业务逻辑 ===
const send = async () => {
    const text = inputVal.value.trim()
    if(!text || loading.value) return
    messages.value.push({ role: 'user', content: text })
    inputVal.value = ''
    loading.value = true
    await scroll()
    
    try {
        const res = await fetch(`/api/chat?message=${encodeURIComponent(text)}&conversationId=1`, { headers: { 'Authorization': `Bearer ${localStorage.getItem('token')}` }})
        const reader = res.body.getReader()
        const decoder = new TextDecoder()
        let aiMsg = null
        while(true) {
            const {done, value} = await reader.read()
            if(done) break
            const chunk = decoder.decode(value)
            const lines = chunk.split('\n')
            for(const line of lines) {
                if(line.startsWith('data:')) {
                    let content = line.slice(5).trim()
                     if(content === '[DONE]') continue
                    if(!aiMsg) { aiMsg = { role: 'assistant', content: ''}; messages.value.push(aiMsg) }
                    aiMsg.content += content
                    scroll()
                }
            }
        }
        if(aiMsg && aiMsg.content.includes('成功') && (aiMsg.content.includes('买') || aiMsg.content.includes('卖'))) {
             setTimeout(() => window.dispatchEvent(new CustomEvent('trade-success')), 500)
        }
    } catch(e) { messages.value.push({ role: 'assistant', content: '连接中断。'}) } 
    finally { loading.value = false; scroll() }
}
const scroll = async () => { await nextTick(); const el=document.getElementById('msg-box'); if(el) el.scrollTop=el.scrollHeight }
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #444; border-radius: 2px; }
.assist-preview :deep(.github-markdown-body) { font-size: 13px; color: #d6d3d1; background: transparent; padding: 0; }
</style>
