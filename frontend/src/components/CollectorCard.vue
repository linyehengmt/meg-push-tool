<template>
  <el-card shadow="hover" :class="{ disabled: !collector.enabled }">
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span style="font-weight:600;font-size:15px">{{ displayLabel }}</span>
        <el-switch
          :model-value="collector.enabled"
          @change="$emit('toggle')"
          size="small"
        />
      </div>
    </template>

    <div class="info-row">
      <span class="label">Cron:</span>
      <el-tag size="small" type="info">{{ collector.cron }}</el-tag>
      <el-button size="small" text type="primary" @click="$emit('edit-cron')">编辑</el-button>
    </div>

    <div class="info-row">
      <span class="label">条数:</span>
      <span>{{ collector.limit }}</span>
    </div>

    <div class="info-row">
      <span class="label">上次推送:</span>
      <span v-if="collector.lastPushTime">
        {{ collector.lastPushTime }}
        <el-tag :type="collector.lastPushStatus === 'success' ? 'success' : 'danger'" size="small">
          {{ collector.lastPushStatus === 'success' ? '成功' : '失败' }}
        </el-tag>
      </span>
      <span v-else style="color:#999">—</span>
    </div>

    <el-button type="primary" size="small" @click="$emit('trigger')" style="margin-top:8px;width:100%">
      <el-icon><VideoPlay /></el-icon> 立即推送
    </el-button>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { VideoPlay } from '@element-plus/icons-vue'

const props = defineProps({ collector: Object })
defineEmits(['toggle', 'trigger', 'edit-cron'])

const labels = {
  zhihu: '知乎热榜',
  weibo: '微博热搜',
  hackernews: 'Hacker News',
  twitter: 'Twitter 趋势'
}

const displayLabel = computed(() => labels[props.collector.name] || props.collector.name)
</script>

<style scoped>
.disabled { opacity: 0.6; }
.info-row { margin-bottom: 6px; font-size: 13px; }
.label { color: #999; margin-right: 8px; display: inline-block; width: 60px; }
</style>
