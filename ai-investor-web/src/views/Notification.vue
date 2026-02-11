<template>
  <div class="space-y-6 animate-fade-in py-4">
    <!-- 页面标题 -->
    <div class="flex items-center justify-between mb-2">
      <h2 class="text-2xl font-black text-slate-900 flex items-center gap-3">
        <div class="p-2 rounded-xl bg-amber-100 text-amber-600 shadow-sm">
          <n-icon size="24"><notifications-outline /></n-icon>
        </div>
        消息中心
      </h2>
      <n-button 
        secondary 
        type="primary" 
        round
        @click="markAllRead"
        :disabled="unreadCount === 0"
      >
        全部标记为已读
      </n-button>
    </div>

    <!-- 过滤器 -->
    <div class="flex gap-2 mb-6">
      <n-button 
        v-for="tab in tabs" 
        :key="tab.value"
        :secondary="activeTab !== tab.value"
        :type="activeTab === tab.value ? 'primary' : 'default'"
        round
        size="small"
        @click="activeTab = tab.value"
      >
        {{ tab.label }}
      </n-button>
    </div>

    <!-- 列表区域 -->
    <div v-if="loading" class="flex justify-center p-20">
      <n-spin size="large" />
    </div>

    <div v-else-if="filteredNotifications.length === 0" class="premium-card p-20 flex flex-col items-center justify-center text-slate-400">
      <n-icon size="64" class="opacity-20 mb-4"><mail-open-outline /></n-icon>
      <p class="text-lg font-medium">暂时没有相关消息</p>
    </div>

    <div v-else class="grid grid-cols-1 gap-4">
      <div 
        v-for="item in filteredNotifications" 
        :key="item.id"
        class="premium-card p-5 group relative cursor-pointer"
        :class="{'border-l-4 border-l-amber-500': !item.isRead}"
        @click="handleRead(item)"
      >
        <div class="flex gap-4 items-start">
          <div 
            class="w-12 h-12 rounded-2xl flex items-center justify-center shadow-sm"
            :class="typeStyles[(item.type || '').toUpperCase()]?.bg || 'bg-slate-100 text-slate-500'"
          >
            <n-icon size="20">
              <component :is="typeStyles[(item.type || '').toUpperCase()]?.icon || NotificationsOutline" />
            </n-icon>
          </div>

          <div class="flex-1">
            <div class="flex justify-between items-start mb-1">
              <h3 class="font-bold text-slate-800" :class="{'text-slate-900': !item.isRead}">
                {{ item.title || '系统通知' }}
              </h3>
              <span class="text-xs text-slate-400 tabular-nums">
                {{ formatTime(item.createTime) }}
              </span>
            </div>
            <p class="text-sm text-slate-500 leading-relaxed max-w-2xl">
              {{ item.content }}
            </p>
          </div>
          <div v-if="!item.isRead" class="w-2 h-2 rounded-full bg-amber-500 mt-2"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { 
  NotificationsOutline, 
  TrendingUpOutline, 
  SettingsOutline, 
  ShieldCheckmarkOutline,
  MailOpenOutline
} from '@vicons/ionicons5'
import { NIcon, NButton, NSpin, useMessage } from 'naive-ui'
import { useNotificationStore } from '../stores/notification'
import dayjs from 'dayjs'

const message = useMessage()
const notificationStore = useNotificationStore()

const loading = computed(() => notificationStore.loading)
const notifications = computed(() => notificationStore.notifications)
const unreadCount = computed(() => notificationStore.unreadCount)
const activeTab = ref('ALL')

const tabs = [
  { label: '全部消息', value: 'ALL' },
  { label: '未读', value: 'UNREAD' },
  { label: '交易', value: 'TRADE' },
  { label: '系统', value: 'SYSTEM' }
]

const typeStyles = {
  TRADE: { icon: TrendingUpOutline, bg: 'bg-emerald-50 text-emerald-600' },
  SYSTEM: { icon: SettingsOutline, bg: 'bg-blue-50 text-blue-600' },
  SECURITY: { icon: ShieldCheckmarkOutline, bg: 'bg-amber-50 text-amber-600' }
}

const filteredNotifications = computed(() => {
  let list = [...notifications.value]
  if (activeTab.value === 'UNREAD') {
    list = list.filter(n => !n.isRead)
  } else if (activeTab.value !== 'ALL') {
    list = list.filter(n => n.type === activeTab.value)
  }
  return list.sort((a, b) => dayjs(b.createTime).valueOf() - dayjs(a.createTime).valueOf())
})

const handleRead = (item) => {
  if (item.isRead) return
  notificationStore.markAsRead(item.id)
}

const markAllRead = async () => {
  if (unreadCount.value === 0) return
  try {
    await notificationStore.markAllRead()
    message.success('已全部标记为已读')
  } catch (e) {
    message.error('处理失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const d = dayjs(time)
  const now = dayjs()
  if (d.isSame(now, 'day')) return d.format('HH:mm')
  if (d.isSame(now, 'year')) return d.format('MM-DD HH:mm')
  return d.format('YYYY-MM-DD HH:mm')
}

// 监听标签切换，触发重新加载
watch(activeTab, (newTab) => {
  // 注意：'UNREAD' 逻辑在前端处理，'ALL' 不传 type，其他传具体类型
  notificationStore.fetchNotifications(newTab)
})

onMounted(() => {
  notificationStore.fetchNotifications(activeTab.value)
})
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
.premium-card { background: white; border-radius: 1.25rem; border: 1px solid #f1f5f9; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.02), 0 2px 4px -1px rgba(0, 0, 0, 0.01); transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.premium-card:hover { transform: translateY(-2px); box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.03); border-color: #e2e8f0; }
</style>
