<template>
  <div class="monitor-container text-gray-200 h-screen flex flex-col overflow-hidden">
    <!-- 顶部导航栏 -->
    <header class="h-14 bg-black/40 backdrop-blur-md border-b border-white/10 flex items-center justify-between px-6 shrink-0 relative z-50">
      <div class="flex items-center gap-4">
        <n-icon size="24" color="#0ea5e9" class="animate-pulse"><pulse-outline /></n-icon>
        <h1 class="text-xl font-bold tracking-[0.2em] bg-gradient-to-r from-sky-400 to-indigo-500 bg-clip-text text-transparent">
          市场 // 监控
        </h1>
      </div>
      
      <div class="flex items-center gap-6">
        <div class="text-xs text-gray-500 flex items-center gap-2">
            <span class="w-1.5 h-1.5 rounded-full bg-green-500 animate-ping"></span>
            实时在线
        </div>
        <div class="font-bold text-lg text-white font-numeric">{{ currentTime }}</div>
        <div class="h-4 w-[1px] bg-white/20"></div>
        <n-button secondary round size="small" type="error" @click="exitMonitor">
          <template #icon><n-icon><log-out-outline /></n-icon></template>
          退出系统
        </n-button>
      </div>
    </header>

    <!-- 主体内容区 -->
    <main class="flex-1 flex gap-4 p-4 overflow-hidden relative z-10">
      
      <!-- 左侧：行情表格 (占据大部分宽度) -->
      <section class="flex-1 flex flex-col gap-4 min-w-0">
        <!-- 核心指标卡片 -->
        <div class="grid grid-cols-4 gap-4 shrink-0">
            <div v-for="(stat, i) in marketStats" :key="i" 
                 class="bg-[#0f172a]/80 border border-white/5 p-4 rounded-lg relative overflow-hidden hover:border-sky-500/30 transition-all group">
                <p class="text-[10px] text-gray-400 uppercase tracking-wider mb-1">{{ stat.label }}</p>
                <div class="text-2xl font-bold font-numeric" :class="stat.color">
                    {{ stat.value.toFixed(2) }}
                </div>
                <!-- 装饰图标 -->
                <n-icon :size="60" :color="stat.iconColor" class="absolute -right-2 -bottom-2 opacity-10 rotate-12 group-hover:scale-110 transition-transform">
                    <component :is="stat.icon" />
                </n-icon>
            </div>
        </div>

        <!-- 实时列表 -->
        <div class="flex-1 bg-[#0f172a]/80 border border-white/5 rounded-lg overflow-hidden flex flex-col">
          <div class="p-3 border-b border-white/5 flex justify-between items-center bg-white/5">
            <h3 class="font-bold text-sm text-sky-400 flex items-center gap-2">
              <n-icon><list-outline /></n-icon> 实时行情
            </h3>
            <div class="flex gap-2">
               <n-tag size="small" :bordered="false" class="bg-sky-500/20 text-sky-400 text-[10px]">自动更新</n-tag>
            </div>
          </div>
          <div class="flex-1 overflow-hidden relative">
             <n-data-table
               :columns="columns"
               :data="stocks"
               :bordered="false"
               :single-line="false"
               :loading="stocks.length === 0"
               class="monitor-table h-full"
               flex-height
               :row-class-name="() => 'monitor-row'"
             />
          </div>
        </div>
      </section>

      <!-- 右侧：趋势图与异动 (侧边栏) -->
      <aside class="w-80 flex flex-col gap-4 shrink-0">
        <!-- 分时走势图 (使用 ECharts) -->
        <div class="h-64 bg-[#0f172a]/80 border border-white/5 rounded-lg p-4 flex flex-col">
           <h3 class="text-xs font-bold text-gray-400 mb-2 flex items-center gap-2">
             <n-icon class="text-yellow-500"><show-chart-outline /></n-icon> 指数趋势
           </h3>
           <div ref="chartRef" class="flex-1 w-full"></div>
        </div>

        <!-- WebSocket 控制台 -->
        <WebSocketConsole />
      </aside>

    </main>

    <!-- 背景装饰 -->
    <div class="absolute inset-0 z-0 pointer-events-none grid-bg opacity-20"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, h, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { NButton, NIcon, NDataTable, NTag } from 'naive-ui'
import { 
  LogOutOutline, PulseOutline, ListOutline, 
  GlobeOutline, BarChartOutline, TrendingUpOutline, AlertCircleOutline 
} from '@vicons/ionicons5'
// 假设 ShowChartOutline 实际上是用 TrendingUpOutline 代替，或者你需要确认图标库
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import request from '../api/request'
import WebSocketConsole from '../components/dashboard/WebSocketConsole.vue'
import { useWebSocketStore } from '../stores/websocket'

const wsStore = useWebSocketStore()

const router = useRouter()
const chartRef = ref(null)
let chartInstance = null

const timer = setInterval(() => {
  currentTime.value = dayjs().format('HH:mm:ss')
}, 1000)

// 使用 Store 中的行情数据
const stocks = computed(() => Array.from(wsStore.marketData.values()))
// const socket = ref(null) // 移除本地 socket

// 市场指标
const marketStats = ref([
  { label: 'AI 指数', value: 3247.41, color: 'text-sky-400', icon: GlobeOutline, iconColor: '#38bdf8' },
  { label: '成交量 (万)', value: 8913.10, color: 'text-amber-400', icon: BarChartOutline, iconColor: '#fbbf24' },
  { label: '市场情绪', value: 78.5, color: 'text-pink-400', icon: PulseOutline, iconColor: '#f472b6' },
  { label: '预警信号', value: 12, color: 'text-red-400', icon: AlertCircleOutline, iconColor: '#f87171' }
])

const columns = [
  { title: '代码', key: 'code', width: 80, render: r => h('span', { class: 'text-gray-500 font-numeric' }, r.code) },
  { title: '名称', key: 'name', width: 100, render: r => h('span', { class: 'text-gray-200 font-bold' }, r.name) },
  { 
    title: '现价', 
    key: 'currentPrice', 
    align: 'right',
    width: 100,
    render: r => h('span', { 
      class: ['text-lg font-bold font-numeric', r.changePercent >= 0 ? 'text-up' : 'text-down']
    }, r.currentPrice?.toFixed(2)) 
  },
  { 
    title: '开盘', 
    key: 'openPrice', 
    align: 'right',
    width: 80,
    render: r => h('span', { class: 'text-stone-400 font-numeric' }, r.openPrice?.toFixed(2) || '--') 
  },
  { 
    title: '最高', 
    key: 'highPrice', 
    align: 'right',
    width: 80,
    render: r => h('span', { class: 'text-up font-numeric' }, r.highPrice?.toFixed(2) || '--') 
  },
  { 
    title: '最低', 
    key: 'lowPrice', 
    align: 'right',
    width: 80,
    render: r => h('span', { class: 'text-down font-numeric' }, r.lowPrice?.toFixed(2) || '--') 
  },
  { 
    title: '涨跌幅', 
    key: 'changePercent', 
    align: 'right',
    width: 100,
    render: r => {
      const isUp = (r.changePercent || 0) >= 0
      return h(NTag, { 
        bordered: false,
        round: true,
        size: 'small',
        class: [isUp ? 'bg-up' : 'bg-down', 'font-black font-numeric px-3 shadow-sm']
      }, { default: () => `${isUp ? '+' : ''}${r.changePercent?.toFixed(2)}%` })
    }
  },
  {
    title: '振幅',
    key: 'amp',
    align: 'right',
    width: 80,
    render: r => {
         if(!r.highPrice || !r.lowPrice || !r.openPrice) return h('span', {class: 'text-gray-600'}, '-')
         return h('span', { class: 'text-gray-400 font-numeric text-xs' }, 
            ((r.highPrice - r.lowPrice)/r.openPrice * 100).toFixed(2) + '%'
         )
    }
  }
]

// ECharts 初始化
const initChart = () => {
    if (!chartRef.value) return
    chartInstance = echarts.init(chartRef.value)
    
    // 生成模拟分时数据
    let data = []
    let base = 3200
    for(let i=0; i<240; i++) {
        base += (Math.random() - 0.5) * 5
        data.push(base)
    }

    const option = {
        grid: { top: 10, bottom: 0, left: 0, right: 0 },
        xAxis: { type: 'category', show: false,  data: new Array(240).fill(0) },
        yAxis: { type: 'value', show: false, min: 'dataMin', max: 'dataMax' },
        series: [{
            data: data,
            type: 'line',
            smooth: true,
            symbol: 'none',
            lineStyle: { width: 1, color: '#0ea5e9' },
            areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: 'rgba(14, 165, 233, 0.3)' },
                  { offset: 1, color: 'rgba(14, 165, 233, 0)' }
                ])
            }
        }]
    }
    chartInstance.setOption(option)

    // 让图表动起来
    setInterval(() => {
        const last = data[data.length - 1]
        data.shift()
        data.push(last + (Math.random() - 0.5) * 5)
        chartInstance.setOption({ series: [{ data: data }] })
    }, 2000)
    
    window.addEventListener('resize', () => chartInstance.resize())
}

const exitMonitor = () => {
    // 关闭当前标签页 (window.close 只能关闭 script 打开的页面，如果用户手动打开可能无效)
    // 作为一个友好的功能，我们尝试关闭，如果不行就提示
    window.close()
    // 如果是在当前页路由跳转进来的，也可以回退
    // router.push('/') 
}

// WebSocket 逻辑
const tableContainer = ref(null)

// 自动滚动逻辑
let scrollTimer = null
const startAutoScroll = () => {
    // 获取 n-data-table 内部的滚动容器（Naive UI 的结构）
    const scrollEl = document.querySelector('.monitor-table .n-data-table-base-table-body')
    if (!scrollEl) return
    
    let scrollTop = 0
    const scroll = () => {
        scrollTop += 0.5 // 滚动速度
        if (scrollTop >= scrollEl.scrollHeight - scrollEl.clientHeight) {
            scrollTop = 0 // 到底回顶，或者可以做无缝滚动（需要复制一份数据，略复杂，暂且回顶）
        }
        scrollEl.scrollTop = scrollTop
        scrollTimer = requestAnimationFrame(scroll)
    }
    scrollTimer = requestAnimationFrame(scroll)
    
    scrollEl.addEventListener('mouseenter', () => cancelAnimationFrame(scrollTimer))
    scrollEl.addEventListener('mouseleave', () => scrollTimer = requestAnimationFrame(scroll))
}

const initData = () => {
  // 不再主动从接口请求，因为后端 MarketPriceTask 每 5 秒会广播全量数据
  // 只需要在大屏上显示等待连接的反馈，一旦 WebSocket 推送过来，数据会自动填充
  console.log('Monitor System Initialized. Waiting for market broadcast...')
  
  // 数据渲染后开启自动滚动逻辑 (给推送留一点缓冲时间)
  setTimeout(startAutoScroll, 2000)
}

// 移除本地 WebSocket 逻辑，统一使用 Store
// const connectWs = ... 

onMounted(() => {
    initData()
    wsStore.connect() // 确保连接
    nextTick(() => initChart())
})

onUnmounted(() => {
    clearInterval(timer)
    // clearInterval(flashTimer) // Already removed
    // if (socket.value) socket.value.close() // Removed
    if (chartInstance) chartInstance.dispose()
})
</script>

<style scoped>
.monitor-container {
    background: #0f172a; /* Slate-900 */
    color: #e2e8f0;
    /* font-family: 'Inter', sans-serif; // Inherited from global body */
}

.grid-bg {
    background-image: 
      linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
    background-size: 40px 40px;
}

.font-numeric {
    /* 使用全局等宽字体或仅开启表格数字特性 */
    font-family: var(--font-mono);
    font-variant-numeric: tabular-nums;
    letter-spacing: -0.05em;
}

/* 自定义表格样式 */
:deep(.monitor-table) {
  --n-th-color: rgba(255,255,255,0.05) !important;
  --n-th-text-color: #94a3b8 !important;
  --n-td-color: transparent !important;
  --n-td-text-color: #e2e8f0 !important;
  --n-border-color: rgba(255,255,255,0.05) !important;
  --n-td-color-hover: rgba(56, 189, 248, 0.1) !important;
  background: transparent;
}

:deep(.monitor-row:hover td) {
    color: #38bdf8 !important;
    text-shadow: 0 0 10px rgba(56, 189, 248, 0.5);
}

.custom-scrollbar::-webkit-scrollbar {
    width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
    background: rgba(255,255,255,0.1);
    border-radius: 2px;
}

@keyframes slideIn {
    from { opacity: 0; transform: translateX(20px); }
    to { opacity: 1; transform: translateX(0); }
}
.animate-slide-in {
    animation: slideIn 0.3s ease-out;
}
</style>
