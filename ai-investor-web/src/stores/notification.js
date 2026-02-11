import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '../api/request'

export const useNotificationStore = defineStore('notification', () => {
    const notifications = ref([])
    const unreadCount = ref(0) // 改为 ref 存储后端返回的真实总数
    const loading = ref(false)

    // 获取最新消息列表
    const fetchNotifications = async (type = null, page = 1, size = 10) => {
        loading.value = true
        try {
            const params = { page, size }
            if (type && type !== 'ALL' && type !== 'UNREAD') params.type = type

            const res = await request.get('/notify', { params })
            // 兼容 Page 对象结构
            notifications.value = res.data.records || res.data || []

            // 同时刷新未读计数
            await fetchUnreadCount()
        } catch (e) {
            console.error('Failed to fetch notifications:', e)
        } finally {
            loading.value = false
        }
    }

    // 获取真实未读总数
    const fetchUnreadCount = async () => {
        try {
            const res = await request.get('/notify/unread-count')
            unreadCount.value = res.data || 0
        } catch (e) {
            console.error('Failed to fetch unread count:', e)
        }
    }

    // 单条标记已读
    const markAsRead = async (id) => {
        try {
            await request.put(`/notify/${id}`)
            const index = notifications.value.findIndex(n => n.id === id)
            if (index !== -1) {
                if (!notifications.value[index].isRead) {
                    notifications.value[index].isRead = 1
                    unreadCount.value = Math.max(0, unreadCount.value - 1)
                }
            }
        } catch (e) {
            console.error('Failed to mark read:', e)
        }
    }

    // 全部标记已读
    const markAllRead = async () => {
        try {
            await request.put('/notify/read-all')
            notifications.value.forEach(n => n.isRead = 1)
            unreadCount.value = 0
        } catch (e) {
            console.error('Failed to mark all read:', e)
        }
    }

    return {
        notifications,
        unreadCount,
        loading,
        fetchNotifications,
        fetchUnreadCount,
        markAsRead,
        markAllRead
    }
})
