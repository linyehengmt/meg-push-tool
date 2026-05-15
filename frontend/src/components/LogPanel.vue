<template>
  <el-card shadow="never" v-if="logs.length > 0">
    <template #header><span style="font-weight:600">推送日志</span></template>
    <el-table :data="logs" size="small" stripe max-height="300">
      <el-table-column prop="time" label="时间" width="120" />
      <el-table-column prop="platform" label="平台" width="100" />
      <el-table-column prop="type" label="类型" width="80">
        <template #default="{ row }">
          <el-tag size="small" :type="row.type === 'auto' ? 'info' : 'warning'">
            {{ row.type === 'auto' ? '自动' : '手动' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag size="small" :type="row.status === 'success' ? 'success' : 'danger'">
            {{ row.status === 'success' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
defineProps({ logs: Array })
</script>
