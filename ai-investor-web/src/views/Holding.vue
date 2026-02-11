<template>
  <div class="space-y-4">
    <!-- 资产数据 -->
    <n-grid x-gap="20" y-gap="20" cols="1 s:3" responsive="screen">
      <n-grid-item>
        <div class="card p-6 overflow-hidden relative group">
          <div class="absolute right-0 top-0 w-24 h-24 bg-blue-500/10 rounded-bl-full transition-transform group-hover:scale-110"></div>
          <n-statistic label="账户余额">
            <template #prefix>¥</template>
            <span class="text-3xl font-black font-mono text-stone-900 tracking-tight">{{ (summary.balance || 0).toLocaleString() }}</span>
          </n-statistic>
        </div>
      </n-grid-item>
      <n-grid-item>
        <div class="card p-6 overflow-hidden relative group">
          <div class="absolute right-0 top-0 w-24 h-24 bg-purple-500/10 rounded-bl-full transition-transform group-hover:scale-110"></div>
          <n-statistic label="持仓市值">
            <template #prefix>¥</template>
            <span class="text-3xl font-black font-mono text-stone-900 tracking-tight">{{ (summary.totalMarketValue || 0).toLocaleString() }}</span>
          </n-statistic>
        </div>
      </n-grid-item>
      <n-grid-item>
        <div class="card p-6 overflow-hidden relative group">
          <div class="absolute right-0 top-0 w-24 h-24 rounded-bl-full transition-transform group-hover:scale-110" :class="summary.totalProfit >= 0 ? 'bg-red-500/10' : 'bg-green-500/10'"></div>
          <n-statistic label="总盈亏">
              <span class="text-3xl font-black font-mono tracking-tight" :class="summary.totalProfit >= 0 ? 'text-red-500' : 'text-green-500'">
                {{ summary.totalProfit >= 0 ? '+' : '' }}{{ (summary.totalProfit || 0).toFixed(2) }}
              </span>
          </n-statistic>
        </div>
      </n-grid-item>
    </n-grid>

    <!-- 持仓表格 -->
    <n-card :bordered="false" class="card overflow-hidden" content-style="padding: 0;">
      <n-data-table
        size="small"
        :columns="columns"
        :data="holdings"
        :loading="loading"
        :bordered="false"
        class="premium-table"
      />
    </n-card>

    <!-- 交易弹窗 -->
    <n-modal
      v-model:show="showTradeModal"
      preset="card"
      :title="selectedStock ? `交易 ${selectedStock.name}` : '股票交易'"
      class="w-[450px] shadow-2xl card border-none"
    >
      <div class="flex flex-col gap-4">
        <!-- 自定义 Tab 切换 -->
        <div class="bg-stone-100/80 p-1.5 rounded-xl flex text-center mb-2">
            <button 
                v-for="tab in tabs" 
                :key="tab.value"
                @click="activeTab = tab.value"
                class="flex-1 py-2.5 rounded-lg text-sm font-black tracking-wide transition-all duration-300 transform"
                :class="activeTab === tab.value 
                    ? (tab.value === 'buy' ? 'bg-white text-red-500 shadow-md scale-100' : 'bg-white text-green-500 shadow-md scale-100')
                    : 'text-stone-400 hover:text-stone-600 hover:bg-stone-200/50 scale-95'"
            >
                {{ tab.label }}
            </button>
        </div>

        <!-- 买入 -->
        <div v-if="activeTab === 'buy'" class="animate-fade-in">
          <TradeForm type="buy" :stock="selectedStock" @success="handleTradeSuccess" />
        </div>

        <!-- 卖出 -->
        <div v-if="activeTab === 'sell'" class="animate-fade-in">
          <TradeForm type="sell" :stock="selectedStock" @success="handleTradeSuccess" />
        </div>
      </div>
    </n-modal>

    <!-- 调试信息：当前登录 ID -->
    <p class="text-[10px] text-stone-300 text-right opacity-30 mt-4 font-mono">
        当前用户 ID: {{ userStore.userInfo?.id }} | v2.2
    </p>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, h } from 'vue'
import { NCard, NGrid, NGridItem, NStatistic, NDataTable, NButton, NTag, NModal } from 'naive-ui'
import TradeForm from '../components/trade/TradeForm.vue'
import request from '../api/request'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const holdings = ref([])
const summary = ref({ balance: 0, totalMarketValue: 0, totalProfit: 0 })
const showTradeModal = ref(false)
const selectedStock = ref(null)
const activeTab = ref('buy')

const tabs = [
    { label: '买入', value: 'buy' },
    { label: '卖出', value: 'sell' }
]

const columns = [
  { title: '股票名称', key: 'stockName', width: 120, render: (row) => h('span', { class: 'font-bold text-stone-800' }, row.stockName) },
  { title: '代码', key: 'stockCode', width: 80, render: (row) => h('span', { class: 'font-mono text-stone-400 text-xs' }, row.stockCode) },
  { title: '持仓数量', key: 'quantity', align: 'right', width: 100, render: (row) => h('span', { class: 'font-mono font-bold' }, row.quantity) },
  { title: '成本价', key: 'avgCost', align: 'right', width: 110, render: (row) => h('span', { class: 'font-mono text-stone-500' }, `¥${row.avgCost?.toFixed(2)}`) },
  { title: '最新价', key: 'currentPrice', align: 'right', width: 110, render: (row) => h('span', { class: 'font-mono text-stone-500' }, `¥${row.currentPrice?.toFixed(2)}`) },
  { 
    title: '账户盈亏', 
    key: 'profit', 
    align: 'right',
    width: 140,
    render: (row) => {
      const isPositive = (row.profit || 0) >= 0
      return h(NTag, {
        bordered: false,
        size: 'small',
        round: true,
        class: [isPositive ? 'bg-up' : 'bg-down', 'font-black px-3']
      }, { default: () => (isPositive ? '+' : '') + row.profit?.toFixed(2) })
    }
  },
  {
    title: '操作',
    key: 'actions',
    align: 'center',
    width: 100,
    render: (row) => {
      return h(NButton, {
        size: 'small',
        type: 'primary',
        secondary: true,
        round: true,
        onClick: () => openTradeModal(row)
      }, { default: () => '交易' })
    }
  }
]

const fetchData = async () => {
  loading.value = true
  try {
    const [holdingsRes] = await Promise.all([
      request.get('/holdings'),
      userStore.fetchUserInfo()
    ])
    
    const list = holdingsRes.data || []
    holdings.value = list
    
    let totalMarketValue = 0
    let totalProfit = 0
    
    list.forEach(item => {
      totalMarketValue += (item.quantity || 0) * (item.currentPrice || 0)
      totalProfit += (item.quantity || 0) * ((item.currentPrice || 0) - (item.avgCost || 0))
    })

    summary.value = {
      balance: userStore.userInfo?.balance || 0,
      totalMarketValue,
      totalProfit
    }
  } catch (error) {
    console.error('获取持仓数据失败:', error)
  } finally {
    loading.value = false
  }
}

const openTradeModal = (item) => {
  selectedStock.value = {
    code: item.stockCode,
    name: item.stockName,
    currentPrice: item.currentPrice
  }
  showTradeModal.value = true
}

const handleTradeSuccess = () => {
  showTradeModal.value = false
  fetchData()
}

onMounted(() => {
  fetchData()
  window.addEventListener('trade-success', fetchData)
})

onUnmounted(() => {
  window.removeEventListener('trade-success', fetchData)
})
</script>


