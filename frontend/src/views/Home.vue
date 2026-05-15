<template>
  <div>
    <h2>欢迎使用图书借阅排队系统</h2>
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>用户等级说明</span>
          </div>
          <div v-for="level in userLevels" :key="level.name" style="margin-bottom: 10px">
            <strong>{{ level.name }}:</strong> 最多借阅{{ level.maxBorrowCount }}本，最长借阅{{ level.maxBorrowDays }}天
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>图书类型说明</span>
          </div>
          <div v-for="type in bookTypes" :key="type.name" style="margin-bottom: 10px">
            <strong>{{ type.name }}:</strong> 最多续借{{ type.maxRenewTimes }}次
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div slot="header" class="card-header">
            <span>信用分说明</span>
          </div>
          <div style="margin-bottom: 10px">
            <strong>初始分:</strong> 100分
          </div>
          <div style="margin-bottom: 10px">
            <strong>逾期扣罚:</strong> 每天扣2分，最多扣20分
          </div>
          <div style="margin-bottom: 10px">
            <strong>信用恢复:</strong> 每天恢复1分
          </div>
          <div style="margin-bottom: 10px">
            <strong>借阅限制:</strong> 信用分低于60分禁止借阅
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
const userLevels = [
  { name: '普通用户', maxBorrowCount: 3, maxBorrowDays: 30 },
  { name: '银卡用户', maxBorrowCount: 5, maxBorrowDays: 45 },
  { name: '金卡用户', maxBorrowCount: 10, maxBorrowDays: 60 }
]

const bookTypes = [
  { name: '普通图书', maxRenewTimes: 2 },
  { name: '热门图书', maxRenewTimes: 0 }
]
</script>

<style scoped>
.card-header {
  font-weight: bold;
  font-size: 16px;
}
h2 {
  color: #409eff;
}
</style>
