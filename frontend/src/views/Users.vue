<template>
  <div>
    <h2>用户管理</h2>
    <div style="margin-bottom: 20px">
      <el-button type="danger" @click="triggerOverdue">
        <el-icon><Warning /></el-icon>
        模拟逾期处理
      </el-button>
      <el-button type="success" @click="recoverCredit" style="margin-left: 10px">
        <el-icon><CircleCheck /></el-icon>
        恢复信用分
      </el-button>
      <el-button type="primary" @click="fetchUsers" style="margin-left: 10px">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <span style="margin-left: 15px; color: #606266">
        点击按钮可测试信用分扣减和恢复功能
      </span>
    </div>
    <el-alert
      title="信用分说明"
      type="info"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <p>1. 初始信用分：100分</p>
      <p>2. 逾期扣罚：每天扣2分，最多扣20分</p>
      <p>3. 信用分低于60分：禁止借阅</p>
      <p>4. 信用恢复：每天自动恢复1分（60分以上）</p>
    </el-alert>
    <el-table :data="users" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="level" label="等级" width="120">
        <template #default="scope">
          <el-tag :type="getLevelTagType(scope.row.level)">
            {{ getLevelName(scope.row.level) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="借阅限制" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.borrowRestricted" type="danger">禁止借阅</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="creditScore" label="信用分" width="150">
        <template #default="scope">
          <el-progress 
            :percentage="scope.row.creditScore" 
            :color="getCreditColor(scope.row.creditScore)"
            :stroke-width="15"
          />
          <span :style="{ marginLeft: '10px', fontWeight: 'bold', color: getCreditColor(scope.row.creditScore) }">
            {{ scope.row.creditScore }}分
          </span>
        </template>
      </el-table-column>
      <el-table-column label="借阅统计" width="200">
        <template #default="scope">
          <div>当前借阅: {{ getCurrentBorrowCount(scope.row.id) }}/{{ getMaxBorrowCount(scope.row.level) }}本</div>
          <div style="color: #f56c6c" v-if="hasOverdueBooks(scope.row.id)">
            ⚠️ 有逾期未还
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Warning, CircleCheck } from '@element-plus/icons-vue'
import api from '../api'

const users = ref([])
const borrows = ref([])

const fetchUsers = async () => {
  try {
    const res = await api.get('/users')
    users.value = res.data.data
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

const getLevelName = (level) => {
  const map = { 'NORMAL': '普通用户', 'SILVER': '银卡用户', 'GOLD': '金卡用户' }
  return map[level] || level
}

const getLevelTagType = (level) => {
  const map = { 'NORMAL': 'info', 'SILVER': 'warning', 'GOLD': 'success' }
  return map[level] || 'info'
}

const getMaxBorrowCount = (level) => {
  const map = { 'NORMAL': 3, 'SILVER': 5, 'GOLD': 10 }
  return map[level] || 3
}

const getCreditColor = (score) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const getCurrentBorrowCount = (userId) => {
  return borrows.value.filter(b => b.userId === userId && !b.returnTime).length
}

const hasOverdueBooks = (userId) => {
  return borrows.value.some(b => b.userId === userId && !b.returnTime && b.overdue)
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
        fetchUsers(),
        fetchBorrows()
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

const recoverCredit = async () => {
  try {
    await ElMessageBox.confirm(
      '确认要恢复信用分吗？这将为所有60分以上的用户增加1分信用分。',
      '信用分恢复',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    const res = await api.post('/borrows/recover-credit')
    if (res.data.code === 200) {
      ElMessage.success('信用分恢复完成！')
      fetchUsers()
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
  fetchUsers()
  fetchBorrows()
})
</script>

<style scoped>
h2 {
  color: #409eff;
}
</style>
