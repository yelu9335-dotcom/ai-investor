<template>
  <div class="space-y-8 animate-fade-in py-6 px-4 sm:px-6 max-w-7xl mx-auto">
    <!-- 顶部：核心资产看板 -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- 核心资产 (占 2 栏) -->
        <div class="lg:col-span-2 card relative overflow-hidden group">
            <!-- 顶部装饰条 -->
            <div class="absolute top-0 left-0 w-full h-1 bg-gradient-to-r from-amber-400 via-orange-500 to-amber-600"></div>
            <!-- 背景辅助光效 -->
            <div class="absolute -right-32 -top-32 w-96 h-96 bg-amber-100/20 rounded-full blur-[100px] group-hover:bg-amber-100/30 transition-all duration-1000"></div>
            <div class="absolute -left-20 -bottom-20 w-80 h-80 bg-orange-100/10 rounded-full blur-[80px]"></div>
            
            <div class="p-8 sm:p-10 relative z-10 flex flex-col justify-between h-full">
                <!-- 用户及系统状态 -->
                <div class="flex items-center justify-between">
                    <div class="flex items-center gap-5">
                        <div class="relative">
                            <n-avatar
                              :size="68"
                              :src="userStore.userInfo?.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${userStore.userInfo?.username}`"
                              class="rounded-2xl border-[3px] border-white shadow-xl shadow-stone-200/50"
                            />
                            <div class="absolute -bottom-1 -right-1 w-5 h-5 bg-emerald-500 border-2 border-white rounded-full"></div>
                        </div>
                        <div>
                            <h2 class="text-2xl font-black text-stone-800 tracking-tight leading-none mb-2">
                               {{ greeting }}，{{ userStore.userInfo?.username }}
                            </h2>
                            <div class="flex items-center gap-2">
                                <span class="text-[11px] font-bold text-stone-400 uppercase tracking-widest">智投旗舰版用户</span>
                                <span class="w-1 h-1 rounded-full bg-stone-300"></span>
                                <span class="text-[11px] font-bold text-emerald-600 uppercase tracking-widest">核心引擎就绪</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 资产核心区域 -->
                <div class="mt-10 flex flex-col md:flex-row md:items-end justify-between gap-10">
                    <div class="flex-1 min-w-0">
                        <div class="flex items-center gap-2 mb-3 text-stone-400">
                             <span class="text-[11px] uppercase font-black tracking-[0.2em] opacity-80">总资产预估 (CNY)</span>
                             <n-icon size="14" class="cursor-help opacity-50 hover:opacity-100 transition-opacity"><InformationCircleOutline /></n-icon>
                        </div>
                        <div class="text-[40px] lg:text-[52px] font-black text-stone-900 tracking-tighter tabular-nums drop-shadow-sm leading-none truncate">
                            {{ assets.totalAssets.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }) }}
                        </div>
                    </div>
                    
                    <div class="flex flex-col items-start md:items-end min-w-fit md:min-w-[220px] border-t md:border-t-0 md:border-l border-stone-100 pt-6 md:pt-0 md:pl-10">
                         <div class="flex items-center gap-4 mb-2">
                             <div class="text-2xl font-black tabular-nums leading-none tracking-tight" :class="assets.profit >= 0 ? 'text-rose-500' : 'text-emerald-500'">
                                 {{ assets.profit >= 0 ? '+' : '' }}{{ assets.profit.toLocaleString(undefined, { minimumFractionDigits: 2 }) }}
                             </div>
                             <div class="text-[11px] font-black py-1 px-2.5 rounded-lg border leading-none shadow-sm" :class="assets.profit >= 0 ? 'bg-rose-50 border-rose-100 text-rose-600' : 'bg-emerald-50 border-emerald-100 text-emerald-600'">
                                 {{ assets.profitRate }}%
                             </div>
                         </div>
                         <div class="text-[10px] text-stone-400 font-bold uppercase tracking-[0.2em] flex items-center gap-2">
                             <span class="w-1.5 h-1.5 rounded-full" :class="assets.profit >= 0 ? 'bg-rose-500' : 'bg-emerald-500'"></span>
                             今日资产损益变动
                         </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 快速功能面板 (占 1 栏) -->
        <div class="grid grid-rows-4 gap-3">
             <div 
               v-for="item in quickActions" 
               :key="item.path" 
               @click="router.push(item.path)"
               class="card p-4 flex items-center justify-between cursor-pointer group hover:border-orange-200 hover:shadow-lg hover:bg-white/90 transition-all duration-300 relative overflow-hidden"
             >
                 <div class="flex items-center gap-4 relative z-10">
                     <div class="w-12 h-12 rounded-2xl flex items-center justify-center transition-all duration-300 shadow-sm" :class="[item.bg, item.color, item.hover]">
                         <n-icon size="22"><component :is="item.icon" /></n-icon>
                     </div>
                     <span class="text-sm font-bold text-stone-600 group-hover:text-stone-900 transition-colors">{{ item.name }}</span>
                 </div>
                 <div class="w-8 h-8 rounded-full flex items-center justify-center bg-transparent group-hover:bg-stone-100 text-stone-300 group-hover:text-stone-600 transition-all">
                      <ArrowForwardOutline class="w-4 h-4 group-hover:translate-x-0.5 transition-transform" />
                 </div>
             </div>
        </div>
    </div>

    <!-- 中间：四个核心指标 -->
    <n-grid x-gap="24" y-gap="24" cols="2 m:4" responsive="screen">
        <n-grid-item v-for="(stat, index) in statItems" :key="index">
            <div class="card p-5 relative group flex flex-col h-36 justify-between hover:-translate-y-1 transition-transform duration-300 overflow-hidden">
                <!-- 背景装饰 -->
                <div class="absolute -right-6 -bottom-6 w-24 h-24 rounded-full opacity-10 blur-xl transition-all duration-500 bg-gradient-to-br" :class="stat.bgGradient"></div>
                
                <div class="flex justify-between items-start z-10">
                    <div class="w-10 h-10 rounded-xl bg-gradient-to-br flex items-center justify-center shadow-md shadow-stone-200" :class="[stat.bgGradient]">
                        <n-icon size="20" :class="stat.iconColor || 'text-white'"><component :is="stat.icon" /></n-icon>
                    </div>
                    <!-- 趋势 -->
                    <div class="flex items-center gap-1 px-2 py-1 rounded-lg bg-stone-50 border border-stone-100/50 text-[10px] font-bold" :class="stat.trendClass">
                        <n-icon v-if="stat.trendIcon"><component :is="stat.trendIcon" /></n-icon>
                        {{ stat.subtext }}
                    </div>
                </div>
                
                <div class="relative z-10 mt-2">
                    <p class="text-stone-400 text-[10px] font-bold uppercase tracking-widest mb-1">{{ stat.label }}</p>
                    <div class="text-2xl font-black tracking-tight text-stone-800 tabular-nums">
                        <span class="text-base font-bold text-stone-400 mr-0.5">{{ stat.prefix }}</span>{{ stat.value }}
                    </div>
                </div>
            </div>
        </n-grid-item>
    </n-grid>

    <!-- 底部：大屏幕行情监控 -->
    <div class="space-y-5">
        <div class="flex items-center justify-between px-1">
            <h3 class="text-xl font-black text-stone-800 flex items-center gap-3">
                <span class="w-1.5 h-5 bg-orange-500 rounded-full shadow-lg shadow-orange-500/30"></span>
                实时行情指挥板
            </h3>
            <n-button 
                secondary 
                round 
                type="warning" 
                size="small"
                @click="router.push('/market')"
                class="font-bold"
            >
                查看完整市场
                <template #icon><n-icon><arrow-forward-outline /></n-icon></template>
            </n-button>
        </div>
        <div class="card p-1 h-[550px] border-stone-200/50 shadow-sm bg-white/50">
            <div class="w-full h-full rounded-2xl overflow-hidden bg-stone-50/50">
               <MarketTicker />
            </div>
        </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { 
  NAvatar, NGrid, NGridItem, NIcon, NButton
} from 'naive-ui'
import { 
  TrendingUpOutline, 
  WalletOutline, 
  PodiumOutline,
  ArrowForwardOutline,
  CashOutline,
  BarChartOutline,
  AnalyticsOutline,
  PieChartOutline,
  InformationCircleOutline
} from '@vicons/ionicons5'
import request from '../api/request'
import MarketTicker from '../components/dashboard/MarketTicker.vue'

const router = useRouter()
const userStore = useUserStore()

const assets = ref({
  balance: 0,
  holdingValue: 0,
  totalAssets: 0,
  profit: 0,
  holdingCount: 0,
  usageRate: 0,
  profitRate: 0
})

const statItems = computed(() => [
    { 
        label: '可用现金额', 
        value: assets.value.balance.toFixed(2), 
        prefix: '¥', 
        icon: CashOutline, 
        subtext: `资金利用率 ${assets.value.usageRate}%`,
        trendClass: 'text-stone-400',
        bgGradient: 'from-blue-500 to-cyan-400', // 湛蓝
        iconColor: 'text-blue-50'
    },
    { 
        label: '当前持仓市值', 
        value: assets.value.holdingValue.toFixed(2), 
        prefix: '¥', 
        icon: AnalyticsOutline, 
        subtext: `持有 ${assets.value.holdingCount} 标的`,
        trendClass: 'text-stone-400',
        bgGradient: 'from-violet-500 to-purple-400', // 紫罗兰
        iconColor: 'text-violet-50'
    },
    { 
        label: '累计净盈亏', 
        value: Math.abs(assets.value.profit).toFixed(2), 
        prefix: assets.value.profit >= 0 ? '+¥' : '-¥', 
        icon: BarChartOutline, 
        colorClass: assets.value.profit >= 0 ? 'text-red-500' : 'text-green-500', 
        subtext: assets.value.profit >= 0 ? '超越 92% 用户' : '近期波动较大',
        trendIcon: assets.value.profit >= 0 ? TrendingUpOutline : null,
        trendClass: assets.value.profit >= 0 ? 'text-red-500' : 'text-green-500',
        bgGradient: assets.value.profit >= 0 ? 'from-rose-500 to-red-400' : 'from-emerald-500 to-green-400', // 红/绿
        iconColor: 'text-white'
    },
    { 
        label: '总投资收益率', 
        value: assets.value.profitRate + '%', 
        prefix: '', 
        icon: PieChartOutline, 
        subtext: '结算日期: 今日',
        trendClass: 'text-stone-400',
        bgGradient: 'from-amber-500 to-orange-400', // 琥珀金
        iconColor: 'text-amber-50'
    }
])

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const quickActions = [
  { name: '行情中心', path: '/market', icon: TrendingUpOutline, color: 'text-sky-500', bg: 'bg-sky-50', hover: 'group-hover:bg-sky-500 group-hover:text-white' },
  { name: '我的持仓', path: '/holding', icon: WalletOutline, color: 'text-violet-500', bg: 'bg-violet-50', hover: 'group-hover:bg-violet-500 group-hover:text-white' },
  { name: '收益榜单', path: '/rank', icon: PodiumOutline, color: 'text-amber-500', bg: 'bg-amber-50', hover: 'group-hover:bg-amber-500 group-hover:text-white' },
  { name: '交易记录', path: '/trade-record', icon: BarChartOutline, color: 'text-rose-500', bg: 'bg-rose-50', hover: 'group-hover:bg-rose-500 group-hover:text-white' },
]

const fetchAssets = async () => {
  try {
    // 并发请求
    // 获取持仓列表和最新用户信息(包含余额)
    // 注意：request.get('/holdings') 返回的是 Promise
    const [holdingsRes, userInfo] = await Promise.all([
      request.get('/holdings'),
      userStore.fetchUserInfo() // 这个 action 应该返回最新的 user info
    ])
    
    const list = holdingsRes.data || []
    let totalMarketValue = 0
    // 重新从 userStore 获取最新余额，因为 fetchUserInfo 会更新 store
    const balance = userStore.userInfo?.balance || 0
    let totalProfit = 0
    
    // 简单的资产计算逻辑
    list.forEach(item => {
        const qty = Number(item.quantity) || 0
        // 如果接口没返回 currentPrice，就用 avgCost 兜底下，避免显示 NaN
        const price = Number(item.currentPrice) || Number(item.avgCost) || 0
        const cost = Number(item.avgCost) || 0
        
        totalMarketValue += qty * price
        totalProfit += qty * (price - cost)
    })

    const totalAssets = balance + totalMarketValue
    // 假设初始本金 100,000 (作为一个基准)
    const initialCapital = 100000 
    
    assets.value = {
        balance: balance,
        holdingValue: totalMarketValue,
        totalAssets: totalAssets,
        profit: totalProfit, // 这里其实是持仓盈亏，不是账户总盈亏
        holdingCount: list.length,
        usageRate: totalAssets > 0 ? ((totalMarketValue / totalAssets) * 100).toFixed(0) : 0,
        profitRate: initialCapital > 0 ? (((totalAssets - initialCapital) / initialCapital) * 100).toFixed(2) : '0.00'
    }

  } catch (error) {
    console.error('获取资产信息失败:', error)
  }
}

onMounted(() => {
  fetchAssets()
  window.addEventListener('trade-success', fetchAssets)
})

import { onUnmounted } from 'vue'
onUnmounted(() => {
  window.removeEventListener('trade-success', fetchAssets)
})
</script>

<style scoped>
/* 全局页面淡入 */
.animate-fade-in {
    animation: fadeIn 1s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(15px); }
    to { opacity: 1; transform: translateY(0); }
}

/* 柔化背景按钮 */
:deep(.n-button--secondary) {
    background-color: rgba(245, 158, 11, 0.05);
    backdrop-filter: blur(4px);
}

:deep(.n-button--secondary:hover) {
    background-color: rgba(245, 158, 11, 0.15);
}
</style>
