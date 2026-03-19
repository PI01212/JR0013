<script setup>
import { ref } from 'vue'

const message = ref('测试页面')
</script>

<template>
  <div>
    <h1>{{ message }}</h1>
    <p>这是一个测试页面</p>
  </div>
</template>

<style scoped>
</style>