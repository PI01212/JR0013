<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
const userInfo = authStore.userInfo
</script>

<template>
  <div class="dashboard">
    <h2>监管端工作台</h2>
    <p>这里是监管端的主要功能区域，您可以查看和管理所有企业的订单和生产情况。</p>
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
}

.dashboard p {
  color: #606266;
  line-height: 1.5;
}
</style>