<template>
  <div class="space-y-4">
    <!-- 顶部工具栏 -->
    <n-card :bordered="false" class="mb-4">
      <div class="flex flex-col sm:flex-row gap-4 justify-between items-center">
        <div class="w-full sm:w-96">
          <n-input round v-model:value="searchKeyword" placeholder="搜索股票代码或名称..." clearable size="large" class="!bg-stone-50/50 hover:!bg-white focus:!bg-white transition-colors">
            <template #prefix>
              <n-icon class="text-amber-500 font-bold"><search-outline /></n-icon>
            </template>
          </n-input>
        </div>
        <div class="flex gap-3">
          <n-button round type="primary" @click="fetchStocks" :loading="loading" class="px-6 font-bold shadow-amber-200 shadow-lg">
            <template #icon>
              <n-icon><refresh-outline /></n-icon>
            </template>
            刷新行情
          </n-button>
        </div>
      </div>
    </n-card>

    <!-- 股票数据表格 -->
    <n-card :bordered="false" content-style="padding: 0;" class="overflow-hidden">
      <!-- 
        知识点：数据表格组件
        remote: 这个属性告诉表格数据是远程获取的（分页等逻辑）
        single-line=false: 允许内容换行
      -->
      <n-data-table
        remote
        size="small"
        :columns="columns"
        :data="filteredStocks"
        :loading="loading"
        :pagination="pagination"
        :bordered="false"
        class="market-table"
        :row-class-name="() => 'market-row'"
      />
    </n-card>

    <!-- 交易弹窗 -->
    <n-modal
      v-model:show="showTradeModal"
      preset="card"
      :title="selectedStock ? `交易 ${selectedStock.name}` : '股票交易'"
      class="w-[450px] shadow-lg"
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, h, watch } from 'vue'
import { 
  NCard, NInput, NButton, NIcon, NDataTable, NTag, NModal
} from 'naive-ui'
import { SearchOutline, RefreshOutline } from '@vicons/ionicons5'
import TradeForm from '../components/trade/TradeForm.vue'
import request from '../api/request'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const loading = ref(false)
const stocks = ref([])
const searchKeyword = ref('')
const showTradeModal = ref(false)
const selectedStock = ref(null)
const activeTab = ref('buy')

const tabs = [
    { label: '买入', value: 'buy' },
    { label: '卖出', value: 'sell' }
]

// 🔍 核心修复：定义表格展示的数据源
const filteredStocks = computed(() => {
  if (!searchKeyword.value) return stocks.value
  const keyword = searchKeyword.value.toLowerCase()
  return stocks.value.filter(s => 
    s.name.toLowerCase().includes(keyword) || 
    s.code.toLowerCase().includes(keyword)
  )
})

const pagination = ref({
  page: 1,
  pageSize: 10,
  itemCount: 0,
  onChange: (page) => {
    pagination.value.page = page
    fetchStocks()
  },
  onUpdatePageSize: (pageSize) => {
    pagination.value.pageSize = pageSize
    pagination.value.page = 1
    fetchStocks()
  }
})

const industries = ['科技', '医疗', '金融', '消费', '能源', '制造', '地产']

const columns = [
  { 
    title: '代码', 
    key: 'code', 
    width: 90,
    render: (row) => h('span', { class: 'font-mono text-stone-500 bg-stone-100 px-2 py-0.5 rounded text-[11px] border border-stone-200' }, row.code)
  },
  { 
    title: '名称', 
    key: 'name',
    width: 140,
    render: (row) => h('div', { class: 'flex flex-col' }, [
      h('span', { class: 'font-bold text-stone-800 tracking-tight text-sm' }, row.name),
      h('div', { class: 'flex items-center gap-1.5 mt-0.5' }, [
        h('span', { class: 'text-[10px] text-stone-400 font-mono' }, row.code),
        h('span', { class: 'w-1 h-1 rounded-full bg-stone-200' }),
        h('span', { class: 'text-[10px] text-stone-400' }, row.industry || '综合')
      ])
    ])
  },
  { 
    title: '行业',
    key: 'industry',
    width: 80,
    render: (row) => h(NTag, { size: 'small', bordered: false, class: 'bg-stone-50 text-stone-500 text-[10px]' }, { default: () => row.industry || '未分类' })
  },
  { 
    title: '现价', 
    key: 'currentPrice',
    align: 'right',
    width: 110,
    render: (row) => {
      return h('span', { 
        class: [
          'font-mono font-bold text-base transition-colors duration-500',
          row.flashStatus === 'up' ? 'text-red-500 font-black' : 
          row.flashStatus === 'down' ? 'text-green-500 font-black' : 
          'text-stone-800'
        ] 
      }, `¥${row.currentPrice?.toFixed(2)}`)
    }
  },
  { 
    title: '开盘价', 
    key: 'openPrice',
    align: 'right',
    width: 100,
    render: (row) => h('span', { class: 'font-mono text-stone-400 text-xs' }, row.openPrice?.toFixed(2) || '--')
  },
  { 
    title: '最高', 
    key: 'highPrice',
    align: 'right',
    width: 100,
    render: (row) => h('span', { class: 'font-mono text-up text-xs font-bold' }, row.highPrice?.toFixed(2) || '--')
  },
  { 
    title: '最低', 
    key: 'lowPrice',
    align: 'right',
    width: 100,
    render: (row) => h('span', { class: 'font-mono text-down text-xs font-bold' }, row.lowPrice?.toFixed(2) || '--')
  },
  { 
    title: '涨跌幅', 
    key: 'changePercent',
    align: 'right',
    width: 120,
    render: (row) => {
      const percent = row.changePercent || 0
      const isUp = percent >= 0
      return h(
        NTag,
        { 
          type: isUp ? 'error' : 'success', // 红涨绿跌
          bordered: false, 
          round: true,
          class: 'font-mono font-bold'
        },
        { default: () => `${isUp ? '+' : ''}${percent.toFixed(2)}%` }
      )
    }
  },
  {
    title: '操作',
    key: 'actions',
    align: 'center',
    width: 100,
    render: (row) => {
      return h(
        NButton,
        {
          size: 'small',
          type: 'primary',
          secondary: true,
          round: true,
          onClick: () => openTradeModal(row),
          class: 'hover:shadow-md transition-shadow'
        },
        { default: () => '交易' }
      )
    }
  }
]

const fetchStocks = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      size: pagination.value.pageSize,
      keyword: searchKeyword.value
    }
    const res = await request.get('/stocks', { params })
    
    // 处理分页数据
    // 兼容后端可能返回 Page 对象或 List
    let list = []
    if (res.data && Array.isArray(res.data.records)) {
      list = res.data.records
      pagination.value.itemCount = Number(res.data.total)
    } else if (Array.isArray(res.data)) {
      list = res.data
      pagination.value.itemCount = list.length
    }
    
    stocks.value = list.map(s => {
      // 涨跌幅计算兜底
      let cp = s.changePercent
      if (cp === undefined || cp === null) {
        if (s.closePrice && s.closePrice > 0 && s.currentPrice) {
          cp = ((s.currentPrice - s.closePrice) / s.closePrice) * 100
        } else {
          cp = 0
        }
      }
      return {
        ...s,
        industry: industries[Math.floor(Math.random() * industries.length)],
        changePercent: cp
      }
    })
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const openTradeModal = (stock) => {
  selectedStock.value = stock
  showTradeModal.value = true
}

const handleTradeSuccess = () => {
  showTradeModal.value = false
  fetchStocks()
  // 交易成功后刷新用户余额
  userStore.fetchUserInfo()
}

import { useWebSocketStore } from '../stores/websocket'

const wsStore = useWebSocketStore()

// ... (other refs)

// 监听 Store 中的实时行情，更新当前列表数据
watch(() => wsStore.marketData, (newMap) => {
    // 仅更新当前页面展示的股票
    stocks.value = stocks.value.map(stock => {
        const update = newMap.get(stock.code)
        if (update) {
            // 计算闪烁效果
            let flash = stock.flashStatus
            if (update.currentPrice > stock.currentPrice) flash = 'up'
            else if (update.currentPrice < stock.currentPrice) flash = 'down'

            // 如果有闪烁，设置定时器清除
            if (flash) {
                setTimeout(() => {
                    const s = stocks.value.find(x => x.code === stock.code)
                    if (s) s.flashStatus = null
                }, 500)
            }

            return {
                ...stock,
                ...update, // 合并实时数据
                flashStatus: flash // 保持或更新闪烁状态
            }
        }
        return stock
    })
}, { deep: true }) // 深度监听 Map 变化

// 移除原有的 connectWebSocket 及相关函数

onMounted(() => {
  fetchStocks()
  // wsStore 已经在 App.vue 中连接，此处无需再次连接
})
</script>
