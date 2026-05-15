<template>
  <div style="display:flex;justify-content:space-between;align-items:center;padding:12px 0">
    <h2 style="margin:0">热榜推送管理</h2>
    <div style="display:flex;gap:8px">
      <el-button text @click="$emit('open-token')">PushPlus Token</el-button>
      <el-button @click="$emit('refresh')" :icon="RefreshRight" circle />
    </div>
  </div>
</template>

<script setup>
import { RefreshRight } from '@element-plus/icons-vue'
defineEmits(['refresh', 'open-token'])
</script>
