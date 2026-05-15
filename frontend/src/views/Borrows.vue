<template>
  <div>
    <h2>借阅记录</h2>
    <div style="margin-bottom: 20px">
      <el-button type="warning" @click="triggerOverdue">
        <el-icon><Timer /></el-icon>
        模拟逾期处理
      </el-button>
      <el-button type="primary" @click="fetchBorrows" style="margin-left: 10px">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <span style="margin-left: 15px; color: #606266">
        点击"模拟逾期处理"可测试信用分扣减功能
      </span>
    </div>
    <el-alert
      title="操作说明"
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <p>1. 点击「还书」按钮可完成图书归还，系统会自动增加库存</p>
      <p>2. 若有用户在预约队列等待，还书后会自动通知第一位预约用户</p>
      <p>3. 逾期归还会扣减信用分：每天扣2分，最多扣20分</p>
      <p>4. 信用分低于60分会被禁止借阅</p>
    </el-alert>
    <el-table :data="borrowList" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userName" label="借阅人" width="120" />
      <el-table-column prop="bookTitle" label="图书名称" min-width="150" />
      <el-table-column prop="borrowTime" label="借阅时间" width="180" />
      <el-table-column prop="dueTime" label="应还时间" width="180" />
      <el-table-column prop="returnTime" label="归还时间" width="180">
        <template #default="scope">
          <span v-if="scope.row.returnTime">{{ scope.row.returnTime }}</span>
          <span v-else style="color: #909399">未归还</span>
        </template>
      </el-table-column>
      <el-table-column prop="renewTimes" label="续借次数" width="100" />
      <el-table-column label="逾期状态" width="200">
        <template #default="scope">
          <div v-if="scope.row.overdue">
            <el-tag type="danger">逾期{{ scope.row.overdueDays }}天</el-tag>
            <el-tag type="warning" size="small" style="margin-left: 5px">
              扣{{ Math.min(scope.row.overdueDays * 2, 20) }}分
            </el-tag>
          </div>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <template v-if="!scope.row.returnTime">
            <el-button size="small" type="success" @click="handleReturn(scope.row)">还书</el-button>
            <el-button size="small" type="warning" @click="handleRenew(scope.row)" :disabled="scope.row.overdue">续借</el-button>
          </template>
          <span v-else style="color: #909399">已完成</span>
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

const borrows = ref([])
const users = ref([])
const books = ref([])

const borrowList = computed(() => {
  return borrows.value.map(borrow => {
    const user = users.value.find(u => u.id === borrow.userId)
    const book = books.value.find(b => b.id === borrow.bookId)
    return {
      ...borrow,
      userName: user ? user.name : `用户${borrow.userId}`,
      bookTitle: book ? book.title : `图书${borrow.bookId}`
    }
  })
})

const fetchBorrows = async () => {
  try {
    const res = await api.get('/borrows')
    borrows.value = res.data.data
  } catch (error) {
    ElMessage.error('获取借阅记录失败')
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

const handleReturn = async (borrow) => {
  try {
    await ElMessageBox.confirm(
      `确认要归还《${borrowList.find(b => b.id === borrow.id).bookTitle}》吗？\n还书后将自动通知预约队列中的第一位用户`,
      '还书确认',
      {
        confirmButtonText: '确认还书',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    const res = await api.post(`/borrows/return/${borrow.id}`)
    if (res.data.code === 200) {
      ElMessage.success({
        message: '还书成功！系统已自动增加库存并检查预约队列',
        duration: 3000
      })
      
      await Promise.all([
        fetchBorrows(),
        fetchBooks(),
        fetchUsers()
      ])
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('还书失败')
    }
  }
}

const handleRenew = async (borrow) => {
  try {
    const res = await api.post(`/borrows/renew/${borrow.id}`)
    if (res.data.code === 200) {
      ElMessage.success('续借成功')
      fetchBorrows()
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (error) {
    ElMessage.error('续借失败')
  }
}

const triggerOverdue = async () => {
  try {
    await ElMessageBox.confirm(
      '确认要模拟逾期处理吗？这将把所有未还的借阅标记为逾期，并扣减相应用户的信用分。',
      '模拟逾期处理',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await api.post('/borrows/process-overdue')
    if (res.data.code === 200) {
      ElMessage.success('逾期处理完成！已扣减相应用户信用分')
      await Promise.all([
        fetchBorrows(),
        fetchUsers()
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
  fetchBorrows()
  fetchUsers()
  fetchBooks()
})
</script>

<style scoped>
h2 {
  color: #409eff;
}
</style>
