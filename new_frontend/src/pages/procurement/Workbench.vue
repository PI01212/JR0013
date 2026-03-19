<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
const userInfo = authStore.userInfo

// 模拟数据 - 实际应从API获取
const stats = ref({
  totalRequests: 20,
  pendingRequests: 8,
  matchedRequests: 10,
  arrivedRequests: 2
})

onMounted(() => {
  // 这里可以添加获取统计数据的API调用
  console.log('采购端工作台加载完成')
})
</script>

<template>
  <div class="dashboard">
    <h2>采购端工作台</h2>
    <div class="stats-container">
      <div class="stat-card">
        <h3>总需求单</h3>
        <p class="stat-value">{{ stats.totalRequests }}</p>
      </div>
      <div class="stat-card">
        <h3>待匹配需求</h3>
        <p class="stat-value">{{ stats.pendingRequests }}</p>
      </div>
      <div class="stat-card">
        <h3>已匹配需求</h3>
        <p class="stat-value">{{ stats.matchedRequests }}</p>
      </div>
      <div class="stat-card">
        <h3>已到货需求</h3>
        <p class="stat-value">{{ stats.arrivedRequests }}</p>
      </div>
    </div>
    <div class="recent-orders">
      <h3>近期需求单</h3>
      <p>点击左侧导航栏的"需求单匹配"查看详细需求信息</p>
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
  color: #E6A23C;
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