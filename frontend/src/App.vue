<template>
  <el-container>
    <el-header>
      <AppHeader @refresh="loadCollectors" @open-token="tokenDialogRef?.open()" />
    </el-header>
    <el-main>
      <div style="max-width:900px;margin:0 auto">
        <CollectorList
          :collectors="collectors"
          @toggle="handleToggle"
          @trigger="handleTrigger"
          @edit-cron="handleEditCron"
        />
        <div style="text-align:center;margin:20px 0">
          <el-button type="primary" size="large" @click="handleTriggerAll" :loading="triggerAllLoading">
            <el-icon><Promotion /></el-icon> 推送全部
          </el-button>
        </div>
        <LogPanel :logs="logs" />
      </div>
    </el-main>
    <TokenDialog ref="tokenDialogRef" @saved="loadCollectors" />
  </el-container>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Promotion } from '@element-plus/icons-vue'
import AppHeader from './components/AppHeader.vue'
import CollectorList from './components/CollectorList.vue'
import TokenDialog from './components/TokenDialog.vue'
import LogPanel from './components/LogPanel.vue'
import {
  getCollectors, updateCollector, triggerCollector,
  triggerAll, getLogs
} from './api/index.js'

const collectors = ref([])
const logs = ref([])
const triggerAllLoading = ref(false)
const tokenDialogRef = ref(null)

onMounted(() => { loadCollectors(); loadLogs() })

async function loadCollectors() {
  try {
    const { data } = await getCollectors()
    collectors.value = data
  } catch { ElMessage.error('加载配置失败') }
}

async function loadLogs() {
  try {
    const { data } = await getLogs()
    logs.value = data
  } catch {}
}

async function handleToggle(col) {
  try {
    await updateCollector(col.name, { enabled: !col.enabled })
    col.enabled = !col.enabled
    ElMessage.success(`${col.name} ${col.enabled ? '已开启' : '已关闭'}`)
    loadCollectors()
  } catch { ElMessage.error('操作失败') }
}

async function handleTrigger(col) {
  try {
    const { data } = await triggerCollector(col.name)
    ElMessage[data.success ? 'success' : 'error'](data.message || '完成')
    loadCollectors()
    loadLogs()
  } catch { ElMessage.error('触发失败') }
}

async function handleTriggerAll() {
  triggerAllLoading.value = true
  try {
    const { data } = await triggerAll()
    const ok = data.filter(d => d.success).length
    ElMessage.success(`全部推送完成: ${ok}/${data.length} 成功`)
    loadCollectors()
    loadLogs()
  } catch { ElMessage.error('推送失败') }
  finally { triggerAllLoading.value = false }
}

function handleEditCron(col) {
  ElMessageBox.prompt('请输入新的 cron 表达式', '编辑定时', {
    confirmButtonText: '保存',
    inputValue: col.cron,
    inputPattern: /^(\S+\s+){4,5}\S+$/,
    inputErrorMessage: 'cron 格式不正确（5 或 6 段）'
  }).then(async ({ value }) => {
    await updateCollector(col.name, { cron: value, enabled: col.enabled })
    col.cron = value
    ElMessage.success('已更新')
    loadCollectors()
  }).catch(() => {})
}
</script>
