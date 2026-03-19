<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '@/utils/auth'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, Document, SwitchButton, User, Lock } from '@element-plus/icons-vue'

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
      <h1>跟单端管理系统</h1>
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
          <el-menu-item index="/follow-up">
            <el-icon><HomeFilled /></el-icon>
            <span>工作台</span>
          </el-menu-item>
          <el-menu-item index="/follow-up/sales-order">
            <el-icon><Document /></el-icon>
            <span>销售订单管理</span>
          </el-menu-item>
          <el-menu-item index="/follow-up/style-stock">
            <el-icon><SwitchButton /></el-icon>
            <span>款式和库存管理</span>
          </el-menu-item>
          <el-menu-item index="/follow-up/customer">
            <el-icon><Document /></el-icon>
            <span>客户管理</span>
          </el-menu-item>
          <el-menu-item index="/follow-up/production-tracking">
            <el-icon><SwitchButton /></el-icon>
            <span>生产跟踪</span>
          </el-menu-item>
          <el-sub-menu index="personal-management">
            <template #title>
              <el-icon><User /></el-icon>
              <span>个人管理</span>
            </template>
            <el-menu-item index="/follow-up/profile">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="/follow-up/password">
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
  background-color: #909399;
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