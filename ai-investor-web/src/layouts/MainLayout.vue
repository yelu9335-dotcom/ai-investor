<template>
  <div class="min-h-screen bg-[#fdfbf7] text-[#292524] font-sans selection:bg-blue-100 selection:text-blue-900">
    <!-- 顶部导航栏 (固定) -->
    <header class="fixed top-0 left-0 right-0 h-16 bg-white/80 backdrop-blur-md border-b border-stone-200 z-50 flex items-center justify-between px-6 lg:px-8 shadow-sm">
      <!-- 左侧：Logo 和 导航 -->
      <div class="flex items-center gap-8">
        <!-- Logo -->
        <div class="flex items-center gap-3 cursor-pointer" @click="router.push('/')">
          <div class="w-8 h-8 rounded-lg bg-gradient-to-br from-amber-400 to-orange-500 flex items-center justify-center shadow-lg shadow-orange-500/20 text-white">
             <n-icon size="20" color="#fff">
               <stats-chart-icon />
             </n-icon>
          </div>
          <span class="text-lg font-bold text-stone-700 tracking-tight">智投平台</span>
        </div>

        <!-- 桌面端导航菜单 -->
        <nav class="hidden md:flex items-center gap-1">
          <router-link 
            v-for="item in menuOptions" 
            :key="item.key" 
            :to="{ name: item.key }"
            class="px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200 hover:bg-blue-50 text-stone-500 hover:text-blue-600"
            active-class="bg-blue-50 text-blue-600 font-bold"
          >
            <div class="flex items-center gap-2">
              <n-icon :component="item.icon" size="18" />
              <span>{{ item.label }}</span>
            </div>
          </router-link>
        </nav>
      </div>

      <!-- 右侧：搜索 + 通知 + 用户 -->
      <div class="flex items-center gap-4">
        <!-- 通知图标 -->
        <n-popover trigger="click" placement="bottom-end" :width="320">
          <template #trigger>
            <n-badge :value="unreadCount" :max="99" :show="unreadCount > 0">
              <n-button quaternary circle size="small" class="text-stone-500 hover:text-blue-500" title="消息通知">
                <template #icon><n-icon size="20"><notifications-outline /></n-icon></template>
              </n-button>
            </n-badge>
          </template>
          <div class="notification-panel">
            <!-- 
              知识点：Flex 布局的 justify-between
              左边显示标题，右边显示“全部已读”按钮。
            -->
            <div class="flex justify-between items-center mb-3">
              <span class="font-black text-stone-800 text-sm">最新通知</span>
              <n-button 
                secondary
                size="tiny" 
                type="primary" 
                @click="markAllRead" 
                class="px-2 rounded-md"
                :disabled="unreadCount === 0"
              >
                全部已读
              </n-button>
            </div>
            <div v-if="notifications.length === 0" class="text-center text-stone-400 py-6">暂无新通知</div>
            <div v-else class="space-y-1.5 max-h-80 overflow-y-auto pr-1 custom-scrollbar">
              <div 
                v-for="n in notifications.slice(0, 8)" 
                :key="n.id" 
                class="p-3 rounded-xl hover:bg-stone-50 transition-all cursor-pointer border border-transparent hover:border-stone-100 group relative flex flex-col"
                :class="{'bg-blue-50/50': !n.isRead}"
                @click="handleManualRead(n)"
              >
                <!-- 未读标记小条 -->
                <div v-if="!n.isRead" class="absolute left-0 top-3 bottom-3 w-1 bg-blue-500 rounded-r-full"></div>
                
                <div class="flex justify-between items-center mb-1">
                  <div class="flex items-center gap-2">
                    <span class="text-[10px] text-blue-600 font-bold uppercase tracking-wider">{{ getNotificationTypeLabel(n.type) }}</span>
                    <span class="text-[10px] text-stone-400 tabular-nums">{{ formatTime(n.createTime) }}</span>
                  </div>
                  
                  <!-- 
                    知识点：事件冒泡 (@click.stop)
                    这里加个已读的小按钮。用 .stop 是为了防止点击按钮时触发卡片的点击事件。
                  -->
                  <n-button 
                    v-if="!n.isRead"
                    circle
                    size="tiny"
                    quaternary
                    class="opacity-0 group-hover:opacity-100 transition-opacity text-blue-500 hover:bg-blue-100"
                    @click.stop="handleManualRead(n)"
                  >
                    <template #icon>
                      <n-icon><checkmark-outline /></n-icon>
                    </template>
                  </n-button>
                </div>
                
                <div class="text-xs text-stone-600 font-medium leading-relaxed pr-2" :class="{'text-stone-900 font-bold': !n.isRead}">
                  {{ n.content }}
                </div>
              </div>
            </div>
            <!-- 查看更多 -->
            <div class="mt-4 pt-3 border-t border-stone-100 flex justify-center">
              <n-button text size="small" @click="router.push('/notifications')" class="text-stone-400 hover:text-blue-500 font-bold">
                查看全部消息中心
              </n-button>
            </div>
          </div>
        </n-popover>

        <!-- 分割线 -->
        <div class="h-4 w-[1px] bg-stone-200"></div>

        <!-- 用户下拉 -->
        <n-dropdown :options="userOptions" @select="handleUserSelect">
          <div class="flex items-center gap-3 cursor-pointer hover:bg-stone-100 px-2 py-1.5 rounded-full transition-all">
            <n-avatar
              round
              size="medium"
              :src="userStore.userInfo?.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${userStore.userInfo?.username || 'default'}`"
              class="border border-stone-200 bg-white"
            />
            <div class="hidden md:flex flex-col items-start pr-1">
               <span class="text-sm font-bold text-stone-700 leading-none">{{ userStore.userInfo?.username }}</span>
            </div>
             <n-icon size="14" class="text-stone-400"><chevron-down-outline /></n-icon>
          </div>
        </n-dropdown>
      </div>
    </header>

    <!-- 内容区域 -->
    <main class="pt-20 px-4 lg:px-8 pb-10 max-w-6xl mx-auto min-h-screen">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

  </div>
</template>

<script setup>
import { computed, h, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useNotificationStore } from '../stores/notification'
import { 
  LogOutOutline, 
  PersonOutline, 
  HomeOutline, 
  StatsChart as StatsChartIcon, 
  WalletOutline, 
  TimeOutline, 
  TrophyOutline,
  ChevronDownOutline,
  NotificationsOutline,
  SettingsOutline,
  CheckmarkOutline
} from '@vicons/ionicons5'
import { NIcon, NDropdown, NAvatar, NButton, NBadge, NPopover } from 'naive-ui'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

// 菜单配置
const menuOptions = computed(() => {
  const items = [
    { label: '概览', key: 'Home', icon: HomeOutline },
    { label: '行情', key: 'Market', icon: StatsChartIcon },
    { label: '持仓', key: 'Holding', icon: WalletOutline },
    { label: '交易', key: 'TradeRecord', icon: TimeOutline },
    { label: '排行', key: 'Rank', icon: TrophyOutline }
  ]
  if (userStore.userInfo?.role?.toUpperCase() === 'ADMIN') {
    items.push({ label: '管理', key: 'Admin', icon: SettingsOutline })
  }
  return items
})

const userOptions = computed(() => {
  const options = [{
    label: '个人中心',
    key: 'profile',
    icon: () => h(NIcon, null, { default: () => h(PersonOutline) })
  }]
  if (userStore.userInfo?.role?.toUpperCase() === 'ADMIN') {
    options.push({
      label: '管理后台',
      key: 'admin',
      icon: () => h(NIcon, null, { default: () => h(SettingsOutline) })
    })
  }
  options.push({
    label: '退出登录',
    key: 'logout',
    icon: () => h(NIcon, null, { default: () => h(LogOutOutline) })
  })
  return options
})

const handleUserSelect = (key) => {
  if (key === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (key === 'profile') {
    router.push('/profile')
  } else if (key === 'admin') {
    router.push('/admin')
  }
}

// 通知逻辑对接
const notifications = computed(() => notificationStore.notifications)
const unreadCount = computed(() => notificationStore.unreadCount)
const fetchNotifications = () => notificationStore.fetchNotifications()
const handleManualRead = (n) => notificationStore.markAsRead(n.id)
const markAllRead = () => notificationStore.markAllRead()

const getNotificationTypeLabel = (type) => {
  const map = {
    SYSTEM: '系统通知',
    TRADE: '交易提醒',
    SECURITY: '安全通知'
  }
  return map[type] || '通知'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

onMounted(async () => {
  await userStore.fetchUserInfo()
  fetchNotifications()
})
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
