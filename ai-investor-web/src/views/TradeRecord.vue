<template>
  <div class="space-y-6 animate-fade-in py-2">
    <!-- 头部标题区 -->
    <div class="flex items-center justify-between">
        <div class="group">
            <h2 class="text-3xl font-extrabold text-slate-900 tracking-tight">交易流水</h2>
            <p class="text-slate-500 text-sm mt-1 flex items-center gap-2">
                <span class="w-2 h-2 rounded-full bg-blue-500 animate-pulse"></span>
                记录您的每一次投资决策与资金流动
            </p>
        </div>
        <div class="w-14 h-14 bg-white card flex items-center justify-center shadow-lg shadow-blue-500/5 rotate-3 hover:rotate-0 transition-transform duration-300">
            <n-icon size="28" class="text-slate-800"><receipt-outline /></n-icon>
        </div>
    </div>

    <!-- 表格容器 -->
    <div class="card bg-white overflow-hidden border-none shadow-xl shadow-slate-200/40">
      <n-data-table
        size="small"
        :columns="columns"
        :data="records"
        :loading="loading"
        :pagination="pagination"
        :bordered="false"
        class="premium-table"
      />
    </div>
    
    <!-- 底部暗示 -->
    <p class="text-center text-slate-400 text-[10px] uppercase tracking-[0.2em] mt-8 opacity-50">
        由 AI 智投神经网络引擎强力驱动 &copy; 2026
    </p>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, h } from 'vue'
import { NDataTable, NTag, NIcon } from 'naive-ui'
import { ReceiptOutline } from '@vicons/ionicons5'
import request from '../api/request'

const loading = ref(false)
const records = ref([])

const pagination = ref({
  pageSize: 10,
  prefix: (info) => h('span', { class: 'text-slate-400 text-xs' }, `共 ${info.itemCount} 条记录`)
})

const columns = [
  // ... (保持不变)
  { 
    title: '交易时间', 
    key: 'createTime',
    width: 180,
    render: (row) => {
        // 大学生水平的简单写法：直接把 T 换成空格，把后面多余的小数位（如果有的话）切掉
        const timeStr = row.createTime ? row.createTime.replace('T', ' ') : ''
        return h('span', { class: 'text-slate-400 text-[11px] tracking-tight' }, timeStr)
    }
  },
  { 
    title: '股票标的', 
    key: 'stockName',
    render: (row) => h('div', { class: 'flex flex-col py-1' }, [
        h('span', { class: 'font-bold text-slate-800 text-sm' }, row.stockName),
        h('span', { class: 'text-[10px] text-slate-400 tracking-wider' }, row.stockCode)
    ])
  },
  { 
    title: '方向', 
    key: 'type', 
    align: 'center',
    width: 80,
    render: (row) => {
      const isBuy = row.type === 'BUY'
      return h(NTag, {
        bordered: false,
        round: true,
        size: 'small',
        class: isBuy 
            ? 'bg-red-50 text-red-600 font-bold px-3' 
            : 'bg-green-50 text-green-600 font-bold px-3'
      }, { default: () => isBuy ? '买入' : '卖出' })
    }
  },
  { 
    title: '数量', 
    key: 'quantity', 
    align: 'right',
    width: 100,
    render: (row) => h('span', { class: 'font-semibold text-slate-700 tabular-nums' }, row.quantity)
  },
  { 
    title: '成交均价', 
    key: 'price', 
    align: 'right',
    width: 120,
    render: (row) => h('span', { class: 'text-slate-500 tabular-nums' }, `¥${row.price?.toFixed(2)}`)
  },
  { 
    title: '成交总额', 
    key: 'amount', 
    align: 'right',
    width: 140,
    render: (row) => h('span', { class: 'font-bold text-slate-900 bg-slate-50 px-2 py-1 rounded tabular-nums' }, `¥${row.amount?.toFixed(2)}`)
  }
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/traderecords', {
        params: {
            page: 1,
            size: 100
        }
    })
    // 关键点：MyBatis Plus 的分页对象，数据在 records 字段
    if (res.data && res.data.records) {
        records.value = res.data.records
        pagination.value.itemCount = res.data.total || 0
    } else {
        records.value = []
    }
  } catch (error) {
    console.error('获取交易记录失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
  window.addEventListener('trade-success', fetchData)
})

onUnmounted(() => {
  window.removeEventListener('trade-success', fetchData)
})
</script>

<style scoped>
/* 深度选择器覆盖 Naive UI 原生样式 */
.premium-table :deep(.n-data-table-thead) {
    background-color: #f8fafc; /* Slate-50 */
}

.premium-table :deep(.n-data-table-th) {
    background-color: transparent !important;
    font-size: 11px;
    text-transform: uppercase;
    letter-spacing: 0.1em;
    color: #64748b; /* Slate-500 */
    padding: 12px 16px;
    border-bottom: 2px solid #e2e8f0 !important; /* Slate-200 */
    font-weight: 700;
}

.premium-table :deep(.n-data-table-td) {
    padding: 10px 16px;
    border-bottom: 1px solid #e2e8f0;
    transition: all 0.2s;
    color: #334155; /* Slate-700 */
}

.premium-table :deep(.n-data-table-tr:hover .n-data-table-td) {
    background-color: #f1f5f9; /* Slate-100 */
}

/* 分页器样式调整 */
.premium-table :deep(.n-pagination-item--active) {
    border-color: #f59e0b !important;
    color: #f59e0b !important;
}

/* 渐入动画 */
.animate-fade-in {
    animation: fadeIn 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeIn {
    from { opacity: 0; transform: translateY(15px); }
    to { opacity: 1; transform: translateY(0); }
}
</style>
