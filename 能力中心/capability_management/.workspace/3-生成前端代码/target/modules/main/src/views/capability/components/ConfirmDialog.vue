
<template>
  <el-dialog
    v-model="visible"
    :show-close="false"
    :close-on-click-modal="false"
    width="560px"
    class="confirm-dialog"
  >
    <template #header>
      <div class="confirm-header">
        <div class="confirm-icon" :class="iconClass">
          <span v-if="type === 'danger'">!</span>
          <el-icon v-else-if="type === 'warning'" :size="32" color="#409eff"><Bell /></el-icon>
          <span v-else>!</span>
        </div>
        <span class="confirm-title">{{ title }}</span>
        <button class="close-btn" @click="handleCancel">×</button>
      </div>
    </template>
    <div class="confirm-content">{{ content }}</div>
    <template #footer>
      <div class="confirm-footer">
        <el-button v-if="showCancel" text @click="handleCancel">{{ cancelText }}</el-button>
        <el-button v-if="showExtra" type="primary" @click="handleExtra">{{ extraText }}</el-button>
        <el-button type="primary" @click="handleConfirm">{{ confirmText }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Bell } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '' },
  content: { type: String, default: '' },
  type: { type: String, default: 'warning' }, // 'danger' | 'warning'
  cancelText: { type: String, default: '取消' },
  confirmText: { type: String, default: '确定' },
  showCancel: { type: Boolean, default: true },
  showExtra: { type: Boolean, default: false },
  extraText: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'confirm', 'cancel', 'extra'])

const visible = ref(props.modelValue)

watch(() => props.modelValue, val => { visible.value = val })
watch(visible, val => { emit('update:modelValue', val) })

const iconClass = computed(() => props.type === 'danger' ? 'icon-danger' : 'icon-warning')

function handleCancel() {
  visible.value = false
  emit('cancel')
}
function handleConfirm() {
  visible.value = false
  emit('confirm')
}
function handleExtra() {
  visible.value = false
  emit('extra')
}
</script>

<script>
import { computed } from 'vue'
</script>

<style scoped>
.confirm-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0 0 0;
}
.confirm-icon {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: bold;
  color: #fff;
  flex-shrink: 0;
}
.icon-danger {
  background: #f56c6c;
}
.icon-warning {
  background: transparent;
  color: #409eff;
  font-size: 28px;
}
.confirm-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  flex: 1;
}
.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  color: #909399;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}
.close-btn:hover { color: #606266; }
.confirm-content {
  font-size: 16px;
  color: #909399;
  line-height: 1.6;
  padding: 8px 0;
}
.confirm-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0;
}
</style>

<style>
.confirm-dialog .el-dialog__header {
  padding: 20px 24px 0 24px !important;
}
.confirm-dialog .el-dialog__body {
  padding: 12px 24px !important;
}
.confirm-dialog .el-dialog__footer {
  padding: 0 24px 20px 24px !important;
}
</style>
