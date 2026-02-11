<template>
  <div 
    class="stock-card" 
    :class="{ 'is-up': changeRate >= 0, 'is-down': changeRate < 0 }"
    @click="$emit('click')"
  >
    <div class="stock-header">
      <span class="stock-name">{{ stock.name }}</span>
      <span class="stock-code">{{ stock.code }}</span>
    </div>
    
    <div class="stock-price">
      ¥{{ currentPrice }}
    </div>
    
    <div class="stock-change">
      <span class="change-rate">{{ changeRate >= 0 ? '+' : '' }}{{ changeRate }}%</span>
      <span class="arrow">{{ changeRate >= 0 ? '↑' : '↓' }}</span>
    </div>
    
    <div class="stock-details" v-if="showDetails">
      <div class="detail-item">
        <span class="label">开盘</span>
        <span>{{ stock.openPrice }}</span>
      </div>
      <div class="detail-item">
        <span class="label">最高</span>
        <span class="high">{{ stock.highPrice }}</span>
      </div>
      <div class="detail-item">
        <span class="label">最低</span>
        <span class="low">{{ stock.lowPrice }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  stock: {
    type: Object,
    required: true
  },
  showDetails: {
    type: Boolean,
    default: true
  }
})

defineEmits(['click'])

const currentPrice = computed(() => {
  return Number(props.stock.currentPrice || 0).toFixed(2)
})

const changeRate = computed(() => {
  const open = props.stock.openPrice || props.stock.currentPrice
  const current = props.stock.currentPrice
  if (!open || open === 0) return 0
  return (((current - open) / open) * 100).toFixed(2)
})
</script>

<style scoped>
.stock-card {
  background: rgba(30, 30, 60, 0.6);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stock-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.3);
}

.stock-card.is-up {
  border-left: 3px solid #22c55e;
}

.stock-card.is-down {
  border-left: 3px solid #ef4444;
}

.stock-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.stock-name {
  color: white;
  font-size: 16px;
  font-weight: 600;
}

.stock-code {
  color: #a1a1aa;
  font-size: 12px;
}

.stock-price {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.is-up .stock-price,
.is-up .stock-change { color: #22c55e; }

.is-down .stock-price,
.is-down .stock-change { color: #ef4444; }

.stock-change {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 16px;
}

.stock-details {
  display: flex;
  justify-content: space-between;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.detail-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.detail-item .label {
  color: #a1a1aa;
  font-size: 12px;
  margin-bottom: 4px;
}

.detail-item span:not(.label) {
  color: white;
  font-size: 14px;
}

.detail-item .high { color: #22c55e; }
.detail-item .low { color: #ef4444; }
</style>
