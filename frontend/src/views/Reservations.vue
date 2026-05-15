<template>
  <div>
    <h2>预约队列</h2>
    <div style="margin-bottom: 20px">
      <el-button type="warning" @click="triggerExpire">
        <el-icon><Timer /></el-icon>
        模拟预约过期
      </el-button>
      <el-button type="primary" @click="fetchReservations" style="margin-left: 10px">
        <el-icon><Refresh /></el-icon>
        刷新列表
      </el-button>
      <span style="margin-left: 15px; color: #606266">
        点击"模拟预约过期"可测试预约超时自动顺延功能
      </span>
    </div>
    <el-alert
      title="预约说明"
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <p>1. 当图书库存不足时，用户可以加入预约队列</p>
      <p>2. 有图书归还时，系统会自动通知队列中的第一位用户</p>
      <p>3. 被通知的用户需在2天内完成借阅，否则预约失效并顺延给下一位</p>
      <p>4. 预约状态：等待中 → 已通知待取书 → 已完成/已过期</p>
    </el-alert>
    <el-table :data="reservationList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userName" label="预约用户" width="120" />
      <el-table-column prop="bookTitle" label="预约图书" min-width="150" />
      <el-table-column prop="queuePosition" label="队列位置" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'NOTIFIED'" type="primary">待取书</el-tag>
          <el-tag v-else-if="scope.row.status === 'WAITING'" type="warning">第{{ scope.row.queuePosition }}位</el-tag>
          <el-tag v-else-if="scope.row.status === 'COMPLETED'" type="success">已完成</el-tag>
          <el-tag v-else-if="scope.row.status === 'EXPIRED'" type="danger">已过期</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusName(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reserveTime" label="预约时间" width="180" />
      <el-table-column prop="notifyTime" label="通知时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.notifyTime">{{ scope.row.notifyTime }}</span>
          <span v-else style="color: #909399">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="expireTime" label="过期时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.expireTime">{{ scope.row.expireTime }}</span>
          <span v-else style="color: #909399">-</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Timer } from '@element-plus/icons-vue'
import api from '../api'

const reservations = ref([])
const users = ref([])
const books = ref([])

const reservationList = computed(() => {
  return reservations.value.map(res => {
    const user = users.value.find(u => u.id === res.userId)
    const book = books.value.find(b => b.id === res.bookId)
    return {
      ...res,
      userName: user ? user.name : `用户${res.userId}`,
      bookTitle: book ? book.title : `图书${res.bookId}`
    }
  })
})

const fetchReservations = async () => {
  try {
    const res = await api.get('/reservations')
    reservations.value = res.data.data
  } catch (error) {
    ElMessage.error('获取预约队列失败')
  }
}

const fetchUsers = async () => {
  try {
    const res = await api.get('/users')
    users.value = res.data.data
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  }
}

const fetchBooks = async () => {
  try {
    const res = await api.get('/books')
    books.value = res.data.data
  } catch (error) {
    ElMessage.error('获取图书列表失败')
  }
}

const getStatusName = (status) => {
  const map = {
    'WAITING': '等待中',
    'NOTIFIED': '已通知待取书',
    'COMPLETED': '已完成',
    'EXPIRED': '已过期',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'WAITING': 'warning',
    'NOTIFIED': 'primary',
    'COMPLETED': 'success',
    'EXPIRED': 'danger',
    'CANCELLED': 'info'
  }
  return map[status] || 'info'
}

const triggerExpire = async () => {
  try {
    await ElMessageBox.confirm(
      '确认要模拟预约过期吗？这将把所有"已通知待取书"状态的预约标记为过期，并顺延给下一位用户。',
      '模拟预约过期',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await api.post('/reservations/process-expired')
    if (res.data.code === 200) {
      ElMessage.success('预约过期处理完成！已自动顺延给下一位用户')
      await Promise.all([
        fetchReservations(),
        fetchBooks()
      ])
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('处理失败')
    }
  }
}

onMounted(() => {
  fetchReservations()
  fetchUsers()
  fetchBooks()
})
</script>

<style scoped>
h2 {
  color: #409eff;
}
</style>
