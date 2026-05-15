<template>
  <el-container style="height: 100vh">
    <el-header style="background: #409eff; color: white; font-size: 24px; font-weight: bold; line-height: 60px; padding: 0 20px">
      图书借阅排队系统
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f5f5f5">
        <el-menu
          :default-active="activeMenu"
          router
          mode="vertical"
        >
          <el-menu-item index="/">
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/books">
            <span>图书列表</span>
          </el-menu-item>
          <el-menu-item index="/users">
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/borrows">
            <span>借阅记录</span>
          </el-menu-item>
          <el-menu-item index="/reservations">
            <span>预约队列</span>
          </el-menu-item>
          <el-menu-item index="/notifications">
            <span>通知中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="padding: 20px; background: #fff">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.el-header {
  display: flex;
  align-items: center;
}
</style>
