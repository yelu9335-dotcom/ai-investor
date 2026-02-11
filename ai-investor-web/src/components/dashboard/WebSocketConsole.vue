<template>
  <n-card :bordered="false" class="console-card h-full">
    <!-- 头部 -->
    <template #header>
      <div class="flex items-center gap-2">
        <span class="status-dot" :class="isConnected ? 'online' : 'offline'"></span>
        <span class="font-bold text-white/90">WebSocket 实时监控</span>
      </div>
    </template>
    <template #header-extra>
      <div class="flex gap-2">
        <n-button size="tiny" secondary :type="isConnected ? 'error' : 'success'" @click="toggleConnection">
          {{ isConnected ? '断开' : '连接' }}
        </n-button>
        <n-button size="tiny" secondary @click="clearLogs">清屏</n-button>
      </div>
    </template>

    <!-- 日志输出区 -->
    <div ref="logContainer" class="log-container">
      <div v-if="logs.length === 0" class="empty-log">
        <span class="text-white/30 text-sm">等待连接...</span>
      </div>
      <div v-for="(log, i) in logs" :key="i" class="log-line">
        <span class="log-time">[{{ log.timestamp }}]</span>
        <span class="log-type" :class="'type-' + log.type">[{{ getLogTypeLabel(log.type) }}]</span>
        <span class="log-content">{{ log.content }}</span>
      </div>
    </div>
  </n-card>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted } from 'vue'
import { NCard, NButton } from 'naive-ui'
import { useWebSocketStore } from '../../stores/websocket'

const wsStore = useWebSocketStore()

const isConnected = computed(() => wsStore.isConnected)
const logs = computed(() => wsStore.logs)

const logContainer = ref(null)
const getLogTypeLabel = (type) => {
  const map = {
    info: '信息',
    success: '成功',
    warn: '警告',
    error: '错误',
    trade: '交易',
    notify: '通知',
    data: '数据'
  }
  return map[type] || type.toUpperCase()
}

// 切换连接状态
const toggleConnection = () => {
  if (isConnected.value) {
    wsStore.disconnect()
  } else {
    wsStore.connect()
  }
}

const clearLogs = () => {
  wsStore.clearLogs()
}

// 日志更新时自动滚动到底部
watch(logs, () => {
  nextTick(() => {
    if (logContainer.value) {
      logContainer.value.scrollTop = logContainer.value.scrollHeight
    }
  })
}, { deep: true })

// 组件挂载时自动连接
onMounted(() => {
  if (!isConnected.value) {
    wsStore.connect()
  }
})
</script>

<style scoped>
.console-card {
  background: #0d0d0d !important;
  border: 1px solid rgba(249, 115, 22, 0.2) !important;
  border-radius: 16px !important;
  display: flex;
  flex-direction: column;
}

.console-card :deep(.n-card-header) {
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255,255,255,0.05);
}

.console-card :deep(.n-card__content) {
  padding: 0 !important;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.online {
  background: #22c55e;
  box-shadow: 0 0 8px #22c55e;
}

.status-dot.offline {
  background: #ef4444;
}

.log-container {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  font-family: 'JetBrains Mono', 'Fira Code', 'Consolas', monospace;
  font-size: 12px;
  line-height: 1.6;
  background: #0a0a0a;
  border-radius: 0 0 16px 16px;
  max-height: 280px;
  min-height: 200px;
}

.empty-log {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.log-line {
  display: flex;
  gap: 8px;
  color: #a8a29e;
}

.log-time {
  color: #78716c;
  flex-shrink: 0;
}

.log-type {
  flex-shrink: 0;
  font-weight: bold;
}

.type-info { color: #38bdf8; }
.type-success { color: #4ade80; }
.type-warn { color: #fbbf24; }
.type-error { color: #f87171; }
.type-trade { color: #c084fc; }
.type-notify { color: #2dd4bf; }
.type-data { color: #94a3b8; }

.log-content {
  color: #e7e5e4;
  word-break: break-all;
}
</style>
