<template>
  <div class="purchase-order">
    <h1>采购订单管理</h1>
    <p>这是采购订单管理页面</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const message = ref('采购订单管理')

onMounted(() => {
  console.log('采购订单管理页面已加载')
})
</script>

<style scoped>
.purchase-order {
  padding: 20px;
}
</style>