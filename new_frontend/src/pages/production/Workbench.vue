<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
const userInfo = authStore.userInfo

// 模拟数据 - 实际应从API获取
const stats = ref({
  totalOrders: 15,
  pendingOrders: 5,
  inProgressOrders: 8,
  completedOrders: 2
})

onMounted(() => {
  // 这里可以添加获取统计数据的API调用
  console.log('生产端工作台加载完成')
})
</script>

<template>
  <div class="dashboard">
    <h2>生产端工作台</h2>
    <div class="stats-container">
      <div class="stat-card">
        <h3>总生产订单</h3>
        <p class="stat-value">{{ stats.totalOrders }}</p>
      </div>
      <div class="stat-card">
        <h3>待处理订单</h3>
        <p class="stat-value">{{ stats.pendingOrders }}</p>
      </div>
      <div class="stat-card">
        <h3>生产中订单</h3>
        <p class="stat-value">{{ stats.inProgressOrders }}</p>
      </div>
      <div class="stat-card">
        <h3>已完成订单</h3>
        <p class="stat-value">{{ stats.completedOrders }}</p>
      </div>
    </div>
    <div class="recent-orders">
      <h3>近期生产订单</h3>
      <p>点击左侧导航栏的"订单生产跟踪"查看详细订单信息</p>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.dashboard h2 {
  margin-top: 0;
  color: #303133;
  margin-bottom: 30px;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  border: 1px solid #e4e7ed;
}

.stat-card h3 {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 16px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #67C23A;
  margin: 0;
}

.recent-orders {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.recent-orders h3 {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 16px;
}

.recent-orders p {
  color: #909399;
  margin: 0;
}
</style>