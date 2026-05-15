<template>
  <el-dialog v-model="visible" title="PushPlus Token 配置" width="450px">
    <el-input v-model="token" placeholder="请输入 PushPlus Token" show-password />
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="save" :loading="saving">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken, updateToken } from '../api/index.js'

const visible = ref(false)
const token = ref('')
const saving = ref(false)

async function load() {
  try {
    const { data } = await getToken()
    token.value = ''
  } catch {}
}

function open() {
  load()
  visible.value = true
}

async function save() {
  if (!token.value.trim()) {
    ElMessage.warning('Token 不能为空')
    return
  }
  saving.value = true
  try {
    await updateToken(token.value.trim())
    ElMessage.success('Token 已更新')
    visible.value = false
  } catch { ElMessage.error('保存失败') }
  finally { saving.value = false }
}

defineExpose({ open })
</script>
