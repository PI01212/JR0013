<template>
  <div class="workbench-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>跟单端工作台</span>
        </div>
      </template>
    </el-card>

    <div class="dashboard">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>工作概览</span>
          </div>
        </template>
        <div class="info-content">
          <p>欢迎来到跟单端管理系统，您可以通过左侧导航栏访问销售订单管理功能。</p>
          <p>在这里，您可以：</p>
          <ul>
            <li>创建新的销售订单</li>
            <li>管理现有订单状态</li>
            <li>查看订单详情</li>
            <li>处理订单变更</li>
          </ul>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
</script>

<style scoped>
.workbench-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dashboard {
  margin-top: 20px;
}

.info-card {
  margin-bottom: 20px;
}

.info-content {
  padding: 20px 0;
}

.info-content p {
  margin: 10px 0;
  line-height: 1.5;
}

.info-content ul {
  margin: 10px 0;
  padding-left: 20px;
}

.info-content li {
  margin: 5px 0;
}
</style>