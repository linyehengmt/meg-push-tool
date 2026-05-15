<template>
  <el-row :gutter="16">
    <el-col :span="12" v-for="col in collectors" :key="col.name" style="margin-bottom:16px">
      <CollectorCard
        :collector="col"
        @toggle="$emit('toggle', col)"
        @trigger="$emit('trigger', col)"
        @edit-cron="$emit('edit-cron', col)"
      />
    </el-col>
  </el-row>
</template>

<script setup>
import CollectorCard from './CollectorCard.vue'
defineProps({ collectors: Array })
defineEmits(['toggle', 'trigger', 'edit-cron'])
</script>
