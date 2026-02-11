<template>
  <div class="flex flex-col h-full bg-white rounded-2xl overflow-hidden">
    <!-- 头部 -->
    <div class="px-5 py-4 border-b border-stone-100 flex items-center justify-between bg-stone-50/30">
        <div class="flex items-center gap-3">
          <span class="relative flex h-2.5 w-2.5">
            <span v-if="isConnected" class="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
            <span class="relative inline-flex rounded-full h-2.5 w-2.5" :class="isConnected ? 'bg-emerald-500' : 'bg-stone-400'"></span>
          </span>
          <span class="font-black text-stone-800 tracking-tight text-sm">实时行情监控</span>
        </div>
        
        <div class="flex items-center gap-4">
           <!-- 刷新频率提示 -->
           <div class="hidden sm:flex items-center gap-1.5 text-[10px] font-bold text-orange-500 bg-orange-50 px-2 py-1 rounded-md">
              <span class="w-1.5 h-1.5 rounded-full bg-orange-400 animate-pulse"></span>
              每 20 秒刷新
           </div>
           <div class="hidden sm:flex items-center gap-2 text-[10px] font-bold text-stone-400 bg-stone-100 px-2 py-1 rounded-md">
              <span class="w-1.5 h-1.5 rounded-full bg-stone-300"></span>
              GMT+08:00
           </div>
           <div class="text-lg font-black font-mono text-stone-700 tracking-tight w-20 text-right">
              {{ currentTime }}
           </div>
           
           <div class="h-4 w-[1px] bg-stone-200 mx-1"></div>
           
           <button 
             @click="toggleConnection" 
             class="text-xs font-bold px-3 py-1 rounded-lg transition-colors"
             :class="isConnected ? 'text-red-500 hover:bg-red-50' : 'text-emerald-600 hover:bg-emerald-50'"
           >
             {{ isConnected ? '断开' : '连接' }}
           </button>
        </div>
    </div>

    <!-- 
      知识点：CSS Grid 布局
      这里把原来的 grid-cols-5 改成了 grid-cols-6，因为我们要多加一列显示数据。
      每一格占据 1fr (等宽份数)。
    -->
    <div class="grid grid-cols-6 gap-4 px-6 py-3 border-b border-stone-100 bg-stone-50 text-[10px] text-stone-500 font-bold uppercase tracking-widest">
      <span class="col-span-1 pl-2">标的资产</span>
      <span class="text-right">现价</span>
      <span class="text-right hidden sm:block">开盘</span>
      <!-- 分拆为两个标题 -->
      <span class="text-right hidden sm:block">当日最高</span>
      <span class="text-right hidden sm:block">当日最低</span>
      <span class="text-right pr-2">涨跌幅</span>
    </div>

    <!-- 列表内容 -->
    <div class="flex-1 overflow-y-auto custom-scrollbar relative">
        <div v-if="!isConnected && stocks.length === 0" class="absolute inset-0 flex flex-col items-center justify-center text-stone-400 gap-3">
             <div class="w-12 h-12 rounded-full bg-stone-100 flex items-center justify-center">
                 <n-icon size="24" class="opacity-50"><stop-circle-outline /></n-icon>
             </div>
             <p class="text-xs font-medium">连接断开</p>
        </div>
        <div v-if="isConnected && stocks.length === 0" class="absolute inset-0 flex flex-col items-center justify-center text-orange-400 gap-3">
             <n-spin size="small" stroke="#fbbf24" />
             <p class="text-xs font-bold animate-pulse">正在接入交易所数据流...</p>
        </div>

        <div class="divide-y divide-stone-50">
            <!-- 
              知识点：数据渲染与栅格同步
              grid-cols-6 需要和上面的表头一一对应。
            -->
            <div 
              v-for="stock in stocks" 
              :key="stock.code"
              class="grid grid-cols-6 gap-4 px-6 py-3.5 hover:bg-orange-50/40 transition-colors duration-200 items-center group cursor-default"
            >
              <!-- 1. 资产名称和代码 -->
              <div class="col-span-1 flex flex-col pl-2">
                <span class="text-sm font-black text-stone-800 font-mono">{{ stock.name }}</span>
                <span class="text-[10px] text-stone-400 font-bold tracking-wider group-hover:text-orange-400 transition-colors">{{ stock.code }}</span>
              </div>
              
              <!-- 2. 现价 (使用了自定义的 getStockColor 控制红绿) -->
              <div class="text-right font-mono font-bold tracking-tight text-base" :class="getStockColor(stock.changePercent)">
                  {{ stock.currentPrice?.toFixed(2) }}
              </div>

              <!-- 3. 开盘价 -->
              <div class="text-right hidden sm:block font-mono text-xs text-stone-500 font-bold">
                  {{ stock.openPrice?.toFixed(2) || '--' }}
              </div>

              <!-- 4. 当日最高 (通常用红色表示上涨或高位) -->
              <div class="text-right hidden sm:block text-xs font-mono font-bold text-red-500">
                  {{ stock.highPrice?.toFixed(2) || '--' }}
              </div>

              <!-- 5. 当日最低 (通常用绿色表示下跌或低位) -->
              <div class="text-right hidden sm:block text-xs font-mono font-bold text-green-500">
                  {{ stock.lowPrice?.toFixed(2) || '--' }}
              </div>

              <!-- 6. 涨跌幅百分比 -->
              <div class="text-right pr-2">
                 <span 
                    class="inline-block px-2.5 py-1 rounded-md text-xs font-black font-mono min-w-[70px] text-center"
                    :class="getBadgeColor(stock.changePercent)"
                 >
                    {{ stock.changePercent >= 0 ? '+' : '' }}{{ stock.changePercent?.toFixed(2) }}%
                 </span>
              </div>
            </div>
        </div>
    </div>
    
    <!-- 底部状态栏 -->
    <div class="px-4 py-2 bg-stone-50 border-t border-stone-100 flex justify-between items-center text-[10px]">
       <span class="text-stone-400 font-mono truncate max-w-[70%]">{{ lastLog || 'System Ready' }}</span>
       <div class="flex items-center gap-1.5 opacity-60">
           <span class="w-1 h-1 rounded-full bg-orange-500"></span>
           <span class="font-bold text-stone-500 uppercase tracking-widest">Live Feed</span>
       </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { NSpin, NIcon } from 'naive-ui'
import { StopCircleOutline } from '@vicons/ionicons5'
import { useWebSocketStore } from '../../stores/websocket'
import dayjs from 'dayjs'

const wsStore = useWebSocketStore()

const isConnected = computed(() => wsStore.isConnected)
const stocks = computed(() => Array.from(wsStore.marketData.values()))
const lastLog = computed(() => {
  if (wsStore.logs.length === 0) return null
  const latest = wsStore.logs[wsStore.logs.length - 1]
  return `[${dayjs(latest.timestamp).format('HH:mm:ss')}] ${latest.content}`
})

const currentTime = ref(dayjs().format('HH:mm:ss'))
let timer = null

const toggleConnection = () => {
  if (isConnected.value) {
    wsStore.disconnect()
  } else {
    wsStore.connect()
  }
}

const getStockColor = (percent) => {
    if (percent > 0) return 'text-red-500'
    if (percent < 0) return 'text-green-500'
    return 'text-stone-500'
}

const getBadgeColor = (percent) => {
    if (percent > 0) return 'bg-red-50 text-red-600'
    if (percent < 0) return 'bg-green-50 text-green-600'
    return 'bg-stone-100 text-stone-500'
}

onMounted(() => {
  timer = setInterval(() => {
    currentTime.value = dayjs().format('HH:mm:ss')
  }, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.online {
  background: #22c55e;
  box-shadow: 0 0 10px rgba(34, 197, 94, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.2); opacity: 0.7; }
  100% { transform: scale(1); opacity: 1; }
}

.status-dot.offline {
  background: #ef4444;
}

/* Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #e7e5e4;
  border-radius: 2px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #d6d3d1;
}
</style>
