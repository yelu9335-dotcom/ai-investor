<template>
  <n-config-provider :theme-overrides="themeOverrides">
    <n-message-provider>
      <n-dialog-provider>
        <n-notification-provider>
          <Notification />
          <div class="app-container">
            <router-view />
          </div>
          <!-- AI 悬浮窗: 加上 key，保证用户切换时组件彻底销毁重建，防止数据串台 -->
          <AiFab :key="userStore.userInfo?.id || 'guest'" />
        </n-notification-provider>
      </n-dialog-provider>
    </n-message-provider>
  </n-config-provider>
</template>

<script setup>
import { onMounted } from 'vue'
import { NConfigProvider, NMessageProvider, NDialogProvider, NNotificationProvider } from 'naive-ui'
import Notification from './components/common/Notification.vue'
import AiFab from './components/AiFab.vue'
import { useWebSocketStore } from './stores/websocket'
import { useUserStore } from './stores/user'
import { useNotificationStore } from './stores/notification'

const wsStore = useWebSocketStore()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

onMounted(() => {
  // 应用启动时自动连接 WebSocket
  wsStore.connect()
  // 挂载 notificationStore 到 window，让 useWebSocket 可以访问
  window.$notificationStore = notificationStore
})

/**
 * @type import('naive-ui').GlobalThemeOverrides
 */
const themeOverrides = {
  common: {
    primaryColor: '#f59e0b', // Amber-500
    primaryColorHover: '#fbbf24', // Amber-400
    primaryColorPressed: '#d97706', // Amber-600
    primaryColorSuppl: '#f59e0b',
    borderRadius: '8px', // 更标准的圆角 (Standard/Professional)
    // 统一使用包含中文的系统字体栈
    fontFamily: '"Inter", "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif',
    
    // 现代冷色调/中性色模式 (Modern/Neutral)
    bodyColor: '#f8fafc', // Slate-50
    baseColor: '#f8fafc',
    cardColor: '#ffffff',
    modalColor: '#ffffff',
    popoverColor: '#ffffff',
    textColorBase: '#0f172a', // Slate-900
    textColor1: '#0f172a',
    textColor2: '#334155', // Slate-700
    textColor3: '#64748b', // Slate-500
  },
  Layout: {
    siderColor: '#f8fafc',
    headerColor: 'rgba(255, 255, 255, 0.9)', // Frosted glass effect
    footerColor: '#f8fafc'
  },
  Menu: {
    itemColorActive: '#fff7ed',
    itemTextColorActive: '#d97706',
    itemIconColorActive: '#d97706',
    itemTextColorHover: '#d97706',
    itemIconColorHover: '#d97706'
  },
  Input: {
    color: '#ffffff',
    colorFocus: '#ffffff',
    border: '1px solid #cbd5e1', // Slate-300
    borderFocus: '1px solid #f59e0b',
    textColor: '#0f172a',
    placeholderColor: '#94a3b8'
  },
  Card: {
    borderRadius: '12px',
    borderColor: '#e2e8f0', // Slate-200
    boxShadow: '0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px -1px rgba(0, 0, 0, 0.1)' // Standard shadow
  },
  DataTable: {
    thColor: '#f1f5f9', // Slate-100
    thTextColor: '#475569', // Slate-600
    thFontWeight: '600',
    tdColor: '#ffffff',
    tdTextColor: '#334155',
    borderColor: '#e2e8f0', // Slate-200
    tdColorHover: '#f8fafc',
    borderRadius: '8px'
  }
}
</script>

<style>
/* 全局基础样式补丁 (暖色调) */
#app {
  min-height: 100vh;
  background-color: transparent;
  color: #0f172a;
}
</style>
