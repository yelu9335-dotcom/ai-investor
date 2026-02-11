<template>
  <div class="space-y-6 pt-4">
    <!-- 顶部核心数据卡片 -->
    <div class="grid grid-cols-2 gap-4 p-4 rounded-2xl bg-stone-50 border border-stone-100 shadow-inner">
      <div class="flex flex-col">
        <span class="text-[10px] font-bold text-stone-400 uppercase tracking-widest mb-1">当前行情</span>
        <span class="font-mono text-xl font-black text-stone-800">¥{{ stock?.currentPrice?.toFixed(2) }}</span>
      </div>
      <div class="flex flex-col text-right">
        <span class="text-[10px] font-bold text-stone-400 uppercase tracking-widest mb-1">
          {{ type === 'buy' ? '账户余额' : '可卖份额' }}
        </span>
        <span class="font-mono text-xl font-black" :class="type === 'buy' ? 'text-amber-600' : 'text-blue-600'">
          {{ type === 'buy' ? `¥${availableBalance.toLocaleString()}` : `${availableQuantity} 股` }}
        </span>
      </div>
    </div>

    <n-form ref="formRef" :model="model" :rules="rules" size="large">
      <n-form-item label="交易数量 (股)" path="quantity">
        <div class="w-full space-y-3">
          <n-input-number 
            v-model:value="model.quantity" 
            :min="100" 
            :step="100" 
            class="w-full text-lg"
            placeholder="最小单笔 100 股起"
          />
          <!-- 快捷比例按钮 -->
          <div class="grid grid-cols-4 gap-2 text-[10px] font-bold">
            <button 
              v-for="p in [0.25, 0.5, 0.75, 1]" 
              :key="p"
              @click.prevent="setQuickQuantity(p)"
              class="py-1.5 rounded-lg border border-stone-200 text-stone-500 hover:bg-stone-100 hover:border-stone-300 transition-all active:scale-95"
            >
              {{ p === 1 ? '全仓' : `${p * 100}%` }}
            </button>
          </div>
        </div>
      </n-form-item>
      
      <!-- 预估合计区 -->
      <div class="p-5 rounded-2xl border-2 border-dashed border-stone-100 bg-white flex flex-col items-center justify-center space-y-1">
        <span class="text-[10px] font-bold text-stone-400 uppercase tracking-widest">预估合计金额</span>
        <span class="font-mono text-3xl font-black text-stone-900 drop-shadow-sm">¥{{ estimatedAmount }}</span>
        <span class="text-[10px] text-stone-400">含交易规费与印花税预估</span>
      </div>

      <div class="pt-2">
        <n-button 
          :type="type === 'buy' ? 'primary' : 'error'" 
          block 
          size="large"
          class="h-14 rounded-2xl font-black text-lg shadow-lg hover:translate-y-[-2px] transition-all"
          :loading="loading"
          @click="handleSubmit"
        >
          {{ type === 'buy' ? '立即买入' : '立即卖出' }}
        </n-button>
      </div>
    </n-form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { NForm, NFormItem, NInputNumber, NButton, useMessage } from 'naive-ui'
import { useUserStore } from '../../stores/user'
import { useNotificationStore } from '../../stores/notification'
import request from '../../api/request'

const props = defineProps({
  type: {
    type: String,
    required: true, // 'buy' or 'sell'
  },
  stock: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['success'])

const message = useMessage()
const userStore = useUserStore()
const notificationStore = useNotificationStore()
const formRef = ref(null)
const loading = ref(false)
const availableQuantity = ref(0) // 可卖的份额
const model = ref({
  quantity: 100
})

const rules = {
  quantity: { required: true, message: '请输入数量', type: 'number', trigger: 'blur' }
}

// 知识点：根据买卖类型计算最大可用余额/份额
const availableBalance = computed(() => userStore.userInfo?.balance || 0)

// 知识点：快捷设置交易数量逻辑
const setQuickQuantity = (percent) => {
  if (props.type === 'buy') {
    // 买入：根据余额 / 股价 计算最大股数，然后取整百
    const maxQty = Math.floor(availableBalance.value / props.stock.currentPrice / 100) * 100
    model.value.quantity = Math.max(100, Math.floor(maxQty * percent / 100) * 100)
  } else {
    // 卖出：根据持有股数计算
    model.value.quantity = Math.max(100, Math.floor(availableQuantity.value * percent / 100) * 100)
  }
}

const estimatedAmount = computed(() => {
  const total = (props.stock?.currentPrice * model.value.quantity) || 0
  return total.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })
})

// 初始化获取可用份额 (如果是卖出)
onMounted(async () => {
  if (props.type === 'sell') {
    try {
      const res = await request.get('/holdings')
      const target = res.data.find(h => h.code === props.stock.code)
      availableQuantity.value = target ? target.quantity : 0
    } catch (e) {}
  }
})

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
  } catch (e) {
    return
  }

  loading.value = true
  try {
    const url = props.type === 'buy' ? '/trades/buy' : '/trades/sell'
    await request.post(url, {
      code: props.stock.code,
      quantity: model.value.quantity
    })
    message.success('交易成功')
    emit('success')
    // 延迟刷新通知列表，等待 RabbitMQ 消费完成
    setTimeout(() => {
      notificationStore.fetchNotifications()
    }, 500)
  } catch (error) {
    message.error(error.message || '交易失败')
  } finally {
    loading.value = false
  }
}
</script>
