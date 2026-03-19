<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '@/utils/auth'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, Document, Check, OfficeBuilding, ShoppingCart, ShoppingBag, Position, Timer, User, Lock } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()
const userInfo = authStore.userInfo

// 计算当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 退出登录
const handleLogout = () => {
  authStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/login')
}
</script>

<template>
  <div class="homepage-container">
    <div class="header">
      <h1>监管端管理系统</h1>
      <div class="user-info">
        <span>欢迎，{{ userInfo?.account }}</span>
        <el-button type="primary" size="small" @click="handleLogout" style="margin-left: 10px;">退出登录</el-button>
      </div>
    </div>
    <div class="main-content">
      <div class="sidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          router
        >
          <el-menu-item index="/supervisor">
            <el-icon><HomeFilled /></el-icon>
            <span>工作台</span>
          </el-menu-item>
          <el-menu-item index="/supervisor/work-order">
            <el-icon><Document /></el-icon>
            <span>工单管理</span>
          </el-menu-item>
          <el-menu-item index="/supervisor/enterprise">
            <el-icon><OfficeBuilding /></el-icon>
            <span>企业管理</span>
          </el-menu-item>
          <el-sub-menu index="order-management">
            <template #title>
              <el-icon><Check /></el-icon>
              <span>订单管理</span>
            </template>
            <el-menu-item index="/supervisor/sales-order">
              <el-icon><ShoppingBag /></el-icon>
              <span>跟单端销售订单</span>
            </el-menu-item>
            <el-menu-item index="/supervisor/purchase-order">
              <el-icon><ShoppingCart /></el-icon>
              <span>采购端采购订单</span>
            </el-menu-item>
            <el-menu-item index="/supervisor/order-tracking">
              <el-icon><Position /></el-icon>
              <span>生产端订单跟踪</span>
            </el-menu-item>
            <el-menu-item index="/supervisor/operation-log">
              <el-icon><Timer /></el-icon>
              <span>操作日志</span>
            </el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="personal-management">
            <template #title>
              <el-icon><User /></el-icon>
              <span>个人管理</span>
            </template>
            <el-menu-item index="/supervisor/profile">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="/supervisor/password">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<style scoped>
.homepage-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #409EFF;
  color: white;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.header h1 {
  margin: 0;
  font-size: 24px;
}

.user-info {
  font-size: 16px;
  display: flex;
  align-items: center;
}

.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.sidebar {
  width: 200px;
  background-color: #ffffff;
  border-right: 1px solid #e4e7ed;
  height: 100%;
  overflow-y: auto;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

.dashboard {
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.dashboard h2 {
  margin-top: 0;
  color: #303133;
}

.dashboard p {
  color: #606266;
  line-height: 1.5;
}
</style>