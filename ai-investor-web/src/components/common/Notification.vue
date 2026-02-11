<template>
  <div></div>
</template>

<script setup>
import { useMessage, useNotification } from 'naive-ui'

// 挂载到 window 对象，方便在非组件环境（如 WebSocket Hook）中调用
const message = useMessage()
const notification = useNotification()

window.$message = message
window.$notification = notification
</script>
