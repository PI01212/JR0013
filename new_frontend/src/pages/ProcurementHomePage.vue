<template>
  <div class="procurement-layout">
    <div class="procurement-sidebar">
      <h2>采购端管理</h2>
      <el-menu :default-active="activeMenu" class="procurement-menu" router>
        <el-menu-item index="/procurement">
          <el-icon><House /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/procurement/material-request">
          <el-icon><List /></el-icon>
          <span>订单原料需求管理</span>
        </el-menu-item>
        <el-menu-item index="/procurement/purchase-order">
          <el-icon><ShoppingCartFull /></el-icon>
          <span>采购订单管理</span>
        </el-menu-item>
        <el-menu-item index="/procurement/enterprise">
          <el-icon><OfficeBuilding /></el-icon>
          <span>企业管理</span>
        </el-menu-item>
        <el-sub-menu index="personal-management">
          <template #title>
            <el-icon><User /></el-icon>
            <span>个人管理</span>
          </template>
          <el-menu-item index="/procurement/profile">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
          </el-menu-item>
          <el-menu-item index="/procurement/password">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item @click="handleLogout" class="logout-menu-item">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </el-menu-item>
      </el-menu>
    </div>
    <div class="procurement-content">
      <h1>采购端管理系统</h1>
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { House, List, ShoppingCartFull, SwitchButton, OfficeBuilding, User, Lock } from '@element-plus/icons-vue'
import { useAuthStore } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const activeMenu = computed(() => route.path)

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清除登录状态
    authStore.logout()

    ElMessage.success('退出登录成功')

    // 跳转到登录页
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}
</script>

<style scoped>
.procurement-layout {
  display: flex;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.procurement-sidebar {
  width: 200px;
  background-color: #ffffff;
  border-right: 1px solid #e4e7ed;
  padding: 20px 0;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.procurement-sidebar h2 {
  text-align: center;
  color: #303133;
  margin-bottom: 30px;
  font-size: 18px;
}

.procurement-menu {
  border: none;
}

.procurement-menu .el-menu-item {
  height: 60px;
  line-height: 60px;
  font-size: 14px;
  margin: 0 10px;
  border-radius: 8px;
}

.procurement-menu .el-menu-item:hover {
  background-color: #f5f7fa;
}

.procurement-menu .el-menu-item.is-active {
  background-color: #4CAF50;
  color: white;
}

.procurement-menu .el-menu-item i {
  margin-right: 10px;
}

.logout-menu-item {
  margin-top: 20px;
}

.logout-menu-item:hover {
  background-color: #f56c6c !important;
  color: white !important;
}

.logout-menu-item.is-active {
  background-color: #f56c6c !important;
  color: white !important;
}

.procurement-content {
  flex: 1;
  padding: 30px;
}

.procurement-content h1 {
  color: #303133;
  margin-bottom: 30px;
  font-size: 24px;
}

.content-wrapper {
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  min-height: 600px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .procurement-layout {
    flex-direction: column;
  }
  
  .procurement-sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid #e4e7ed;
    padding: 10px 0;
  }
  
  .procurement-sidebar h2 {
    margin-bottom: 10px;
  }
  
  .procurement-menu {
    display: flex;
    overflow-x: auto;
  }
  
  .procurement-menu .el-menu-item {
    margin: 0 5px;
    min-width: 120px;
    justify-content: center;
  }
  
  .procurement-content {
    padding: 20px;
  }
  
  .content-wrapper {
    padding: 20px;
  }
}
</style>