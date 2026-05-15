<template>
  <div>
    <h2>图书列表</h2>
    <div style="margin-bottom: 20px">
      <span style="margin-right: 10px">选择借阅用户：</span>
      <el-select v-model="selectedUserId" placeholder="请选择用户" style="width: 200px" @change="onUserChange">
        <el-option
          v-for="user in users"
          :key="user.id"
          :label="`${user.name} (${levelDescriptionMap[user.level]})`"
          :value="user.id"
        />
      </el-select>
      <span v-if="selectedUser" style="margin-left: 20px; color: #606266">
        当前借阅: {{ currentBorrowCount }}/{{ selectedUser.maxBorrowCount }} | 
        信用分: <span :style="{ color: selectedUser.creditScore >= 60 ? '#67c23a' : '#f56c6c' }">{{ selectedUser.creditScore }}</span>
        <el-tag v-if="hasPendingReservation" type="primary" size="small" style="margin-left: 10px">
          有待取书预约
        </el-tag>
      </span>
    </div>
    <el-alert
      v-if="hasPendingReservation"
      title="您有预约图书待领取！"
      type="success"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <p>您已成功预约到图书，请尽快完成借阅！</p>
    </el-alert>
    <el-table :data="books" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="isbn" label="ISBN" width="150" />
      <el-table-column prop="title" label="书名" />
      <el-table-column prop="author" label="作者" width="120" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.type === 'HOT' ? 'danger' : 'success'">
            {{ scope.row.type === 'HOT' ? '热门' : '普通' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="totalStock" label="总库存" width="100" />
      <el-table-column prop="availableStock" label="可借数量" width="100">
        <template #default="scope">
          <span :style="{ color: scope.row.availableStock > 0 ? '#67c23a' : '#f56c6c' }">
            {{ scope.row.availableStock }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="预约人数" width="100">
        <template #default="scope">
          {{ getReservationCount(scope.row.id) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <template v-if="canBorrow(scope.row)">
            <el-button 
              size="small" 
              type="primary" 
              @click="handleBorrow(scope.row)"
            >
              {{ canCompleteReservation(scope.row) ? '取书' : '借阅' }}
            </el-button>
          </template>
          <template v-else-if="scope.row.availableStock <= 0 && selectedUserId">
            <el-button 
              size="small" 
              type="warning" 
              @click="handleReserve(scope.row)"
              :disabled="hasReserved(scope.row.id)"
            >
              {{ hasReserved(scope.row.id) ? '已预约' : '预约' }}
            </el-button>
          </template>
          <template v-else>
            <span style="color: #909399">不可借阅</span>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const books = ref([])
const users = ref([])
const borrows = ref([])
const reservations = ref([])
const selectedUserId = ref(null)

const levelDescriptionMap = {
  'NORMAL': '普通用户',
  'SILVER': '银卡用户',
  'GOLD': '金卡用户'
}

const maxBorrowCountMap = {
  'NORMAL': 3,
  'SILVER': 5,
  'GOLD': 10
}

const selectedUser = computed(() => {
  if (!selectedUserId.value) return null
  const user = users.value.find(u => u.id === selectedUserId.value)
  if (user) {
    return {
      ...user,
      levelDescription: levelDescriptionMap[user.level],
      maxBorrowCount: maxBorrowCountMap[user.level]
    }
  }
  return null
})

const currentBorrowCount = computed(() => {
  if (!selectedUserId.value) return 0
  return borrows.value.filter(b => b.userId === selectedUserId.value && !b.returnTime).length
})

const hasPendingReservation = computed(() => {
  if (!selectedUserId.value) return false
  return reservations.value.some(r => 
    r.userId === selectedUserId.value && 
    r.status === 'NOTIFIED'
  )
})

const canBorrow = (book) => {
  if (!selectedUserId.value) return false
  if (book.availableStock > 0) return true
  return canCompleteReservation(book)
}

const canCompleteReservation = (book) => {
  if (!selectedUserId.value) return false
  return reservations.value.some(r => 
    r.userId === selectedUserId.value && 
    r.bookId === book.id && 
    r.status === 'NOTIFIED'
  )
}

const hasReserved = (bookId) => {
  if (!selectedUserId.value) return false
  return reservations.value.some(r => 
    r.userId === selectedUserId.value && 
    r.bookId === bookId && 
    (r.status === 'WAITING' || r.status === 'NOTIFIED')
  )
}

const getReservationCount = (bookId) => {
  return reservations.value.filter(r => 
    r.bookId === bookId && 
    (r.status === 'WAITING' || r.status === 'NOTIFIED')
  ).length
}

const fetchBooks = async () => {
  try {
    const res = await api.get('/books')
    books.value = res.data.data
  } catch (error) {
    ElMessage.error('获取图书列表失败')
  }
}

const fetchUsers = async () => {
  try {
    const res = await api.get('/users')
    users.value = res.data.data
    if (res.data.data.length > 0 && !selectedUserId.value) {
      selectedUserId.value = res.data.data[0].id
    }
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  }
}

const fetchBorrows = async () => {
  try {
    const res = await api.get('/borrows')
    borrows.value = res.data.data
  } catch (error) {
    ElMessage.error('获取借阅记录失败')
  }
}

const fetchReservations = async () => {
  try {
    const res = await api.get('/reservations')
    reservations.value = res.data.data
  } catch (error) {
    ElMessage.error('获取预约队列失败')
  }
}

const refreshAll = async () => {
  await Promise.all([
    fetchBooks(),
    fetchBorrows(),
    fetchReservations()
  ])
}

const onUserChange = () => {
  fetchBorrows()
  fetchReservations()
}

const handleBorrow = async (book) => {
  if (!selectedUserId.value) {
    ElMessage.warning('请先选择借阅用户')
    return
  }
  
  const user = users.value.find(u => u.id === selectedUserId.value)
  
  if (user.creditScore < 60) {
    ElMessage.warning('用户信用分低于60分，禁止借阅')
    return
  }
  
  if (user.borrowRestricted) {
    ElMessage.warning('用户当前处于借阅限制状态')
    return
  }

  const actionText = canCompleteReservation(book) ? '完成预约取书' : '借阅'
  
  try {
    await ElMessageBox.confirm(
      `确认要${actionText}《${book.title}》吗？`,
      `${actionText}确认`,
      {
        confirmButtonText: `确认${actionText}`,
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    const res = await api.post(`/borrows/borrow?userId=${selectedUserId.value}&bookId=${book.id}`)
    if (res.data.code === 200) {
      ElMessage.success({
        message: canCompleteReservation(book) ? '取书成功！预约已完成' : '借阅成功',
        duration: 3000
      })
      refreshAll()
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReserve = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确认要预约《${book.title}》吗？\n图书归还后将按预约顺序通知您`,
      '预约确认',
      {
        confirmButtonText: '确认预约',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    const res = await api.post(`/reservations?userId=${selectedUserId.value}&bookId=${book.id}`)
    if (res.data.code === 200) {
      ElMessage.success('预约成功！请耐心等待通知')
      fetchReservations()
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('预约失败')
    }
  }
}

onMounted(() => {
  fetchBooks()
  fetchUsers()
  fetchBorrows()
  fetchReservations()
})
</script>

<style scoped>
h2 {
  color: #409eff;
}
</style>
