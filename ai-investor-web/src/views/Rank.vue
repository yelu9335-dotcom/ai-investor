<template>
  <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
    <!-- 股票涨幅榜 -->
    <div class="card bg-white overflow-hidden flex flex-col shadow-xl">
      <div class="px-6 py-4 border-b border-slate-100 bg-slate-50/50 flex items-center justify-between">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-lg bg-red-50 flex items-center justify-center">
            <n-icon size="20" class="text-up"><trending-up-outline /></n-icon>
          </div>
          <h3 class="text-base font-black text-slate-800 tracking-tight">热门涨幅榜</h3>
        </div>
        <span class="text-[10px] font-black text-slate-400 border border-slate-200 px-2 py-0.5 rounded uppercase tracking-widest">实时行情</span>
      </div>
      <div class="divide-y divide-stone-100">
        <div v-if="stocksLoading" class="px-4 py-12 text-center text-stone-400">
          <n-spin size="small" />
          <p class="mt-2 text-xs">加载行情中...</p>
        </div>
        <div v-else-if="topStocks.length === 0" class="px-4 py-12 text-center text-stone-400">暂无数据</div>
        <div 
          v-else
          v-for="(stock, index) in topStocks" 
          :key="stock.code"
          class="flex items-center px-4 py-3 hover:bg-stone-50/50 transition-all cursor-pointer group"
          :class="index < 3 ? 'bg-amber-50/20' : ''"
        >
          <div class="w-8 text-center flex justify-center">
            <n-icon v-if="index === 0" size="20" class="text-amber-500"><medal /></n-icon>
            <span 
              v-else
              class="inline-flex items-center justify-center w-6 h-6 rounded-full text-xs font-bold"
              :class="index < 3 ? 'bg-amber-100 text-amber-700' : 'bg-stone-100 text-stone-500'"
            >
              {{ index + 1 }}
            </span>
          </div>
          <div class="flex-1 ml-3">
            <p class="font-bold text-stone-800 group-hover:text-amber-600 transition-colors">{{ stock.name }}</p>
            <p class="text-[10px] text-stone-400 font-mono tracking-tighter">{{ stock.code }}</p>
          </div>
          <div class="text-right">
            <div 
              class="font-mono font-bold flex items-center justify-end gap-0.5 text-sm"
              :class="stock.changePercent >= 0 ? 'text-up' : 'text-down'"
            >
              {{ stock.changePercent >= 0 ? '+' : '' }}{{ stock.changePercent?.toFixed(2) }}%
            </div>
            <div class="text-[10px] text-slate-400 font-medium">昨收 ¥{{ stock.closePrice }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户收益榜 -->
    <div class="card bg-white overflow-hidden flex flex-col shadow-xl">
      <div class="px-6 py-4 border-b border-slate-100 bg-slate-50/50 flex items-center justify-between">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-lg bg-amber-50 flex items-center justify-center">
            <n-icon size="20" class="text-amber-500"><trophy-outline /></n-icon>
          </div>
          <h3 class="text-base font-black text-slate-800 tracking-tight">收益达人榜</h3>
        </div>
        <span class="text-[10px] font-black text-slate-400 border border-slate-200 px-2 py-0.5 rounded uppercase tracking-widest">表现最佳</span>
      </div>
      <div class="divide-y divide-stone-100">
        <div v-if="usersLoading" class="px-4 py-12 text-center text-stone-400">
          <n-spin size="small" />
          <p class="mt-2 text-xs">计算排名中...</p>
        </div>
        <div v-else-if="topUsers.length === 0" class="px-4 py-12 text-center text-stone-400">暂无数据</div>
        <div 
          v-else
          v-for="(user, index) in topUsers" 
          :key="user.id"
          class="flex items-center px-4 py-3 hover:bg-stone-50/50 transition-all cursor-pointer group"
          :class="{
            'bg-gradient-to-r from-amber-50/40 to-white': index === 0,
            'bg-gradient-to-r from-stone-50/40 to-white': index === 1,
            'bg-gradient-to-r from-orange-50/40 to-white': index === 2
          }"
        >
          <div class="w-8 text-center flex justify-center">
            <n-icon v-if="index === 0" size="20" class="text-amber-500"><medal /></n-icon>
            <span 
              v-else
              class="inline-flex items-center justify-center w-6 h-6 rounded-full text-xs font-bold"
              :class="index < 3 ? 'bg-amber-100 text-amber-700' : 'bg-stone-100 text-stone-500'"
            >
              {{ index + 1 }}
            </span>
          </div>
          <n-avatar
            round
            size="small"
            :src="user.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${user.username}`"
            class="ml-3 border-2 transition-transform group-hover:scale-110"
            :class="index < 3 ? 'border-amber-200' : 'border-stone-100'"
          />
          <div class="flex-1 ml-3">
            <p class="font-bold text-stone-800 group-hover:text-amber-600 transition-colors">{{ user.username }}</p>
            <div class="flex items-center gap-1">
               <span class="text-[10px] px-1 bg-stone-100 text-stone-400 rounded">Lv.{{ Math.floor(index / 3) + 1 }}</span>
               <span v-if="index < 3" class="text-[10px] px-1 bg-amber-100 text-amber-600 rounded">顶尖高手</span>
            </div>
          </div>
          <div class="text-right">
            <div 
              class="font-mono font-bold flex items-center justify-end gap-0.5 text-sm" 
              :class="Number(user.profitRate || 0) >= 0 ? 'text-up' : 'text-down'"
            >
              {{ Number(user.profitRate || 0) >= 0 ? '+' : '' }}{{ Number(user.profitRate || 0).toFixed(2) }}%
            </div>
            <p class="text-[10px] text-slate-400 font-medium">预估总资产 ¥{{ (100000 * (1 + Number(user.profitRate || 0)/100)).toLocaleString() }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { NCard, NIcon, NAvatar, NSpin } from 'naive-ui'
import { TrendingUpOutline, TrophyOutline, Medal, CaretUp, CaretDown } from '@vicons/ionicons5'
import request from '../api/request'

const topStocks = ref([])
const topUsers = ref([])
const stocksLoading = ref(false)
const usersLoading = ref(false)

const fetchStockRank = async () => {
  stocksLoading.value = true
  try {
    const res = await request.get('/rank/stock')
    topStocks.value = res.data || []
  } catch (error) {
    console.error('获取股票排行失败:', error)
  } finally {
    stocksLoading.value = false
  }
}

const fetchUserRank = async () => {
  usersLoading.value = true
  try {
    const res = await request.get('/rank/user')
    topUsers.value = res.data || []
  } catch (error) {
    console.error('获取用户排行失败:', error)
  } finally {
    usersLoading.value = false
  }
}

onMounted(() => {
  fetchStockRank()
  fetchUserRank()
})
</script>
