<template>
  <div>
    <h2>通知中心</h2>
    <div style="margin-bottom: 20px">
      <el-button type="primary" @click="fetchNotifications">
        <el-icon><Refresh /></el-icon>
        刷新通知
      </el-button>
      <span style="margin-left: 15px; color: #606266">
        共 {{ notifications.length }} 条通知
      </span>
    </div>
    <el-card>
      <div v-if="notifications.length === 0" style="text-align: center; padding: 40px; color: #909399">
        <el-icon size="48" style="margin-bottom: 15px"><Bell /></el-icon>
        <p>暂无通知</p>
        <p>当有图书归还、预约通知、预约过期时会在这里显示</p>
      </div>
      <div v-else style="max-height: 500px; overflow-y: auto">
        <div 
          v-for="(notification, index) in [...notifications].reverse()" 
          :key="index" 
          class="notification-item"
        >
          <el-icon class="notification-icon" :style="{ color: getNotificationColor(notification) }">
            <Bell />
          </el-icon>
          <span>{{ notification }}</span>
          <el-tag :type="getNotificationType(notification)" size="small" style="margin-left: auto">
            {{ getNotificationTag(notification) }}
          </el-tag>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell, Refresh } from '@element-plus/icons-vue'
import api from '../api'

const notifications = ref([])

const fetchNotifications = async () => {
  try {
    const res = await api.get('/reservations/notifications')
    notifications.value = res.data.data
    ElMessage.success('通知已刷新')
  } catch (error) {
    ElMessage.error('获取通知失败')
  }
}

const getNotificationType = (notification) => {
  if (notification.includes('已可借阅')) return 'primary'
  if (notification.includes('已过期')) return 'danger'
  if (notification.includes('已完成')) return 'success'
  return 'info'
}

const getNotificationTag = (notification) => {
  if (notification.includes('已可借阅')) return '预约通知'
  if (notification.includes('已过期')) return '过期顺延'
  if (notification.includes('已完成')) return '取书完成'
  return '系统通知'
}

const getNotificationColor = (notification) => {
  if (notification.includes('已可借阅')) return '#409eff'
  if (notification.includes('已过期')) return '#f56c6c'
  if (notification.includes('已完成')) return '#67c23a'
  return '#909399'
}

onMounted(() => {
  fetchNotifications()
})
</script>

<style scoped>
h2 {
  color: #409eff;
}
.notification-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(to right, #f9f9f9, #fff);
  margin-bottom: 10px;
  border-radius: 4px;
}
.notification-item:last-child {
  margin-bottom: 0;
}
.notification-icon {
  margin-right: 15px;
  font-size: 20px;
}
</style>
