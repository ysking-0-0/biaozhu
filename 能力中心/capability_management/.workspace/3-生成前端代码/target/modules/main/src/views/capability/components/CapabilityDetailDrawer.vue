
<template>
  <el-drawer
    v-model="visible"
    direction="rtl"
    size="25%"
    :show-close="false"
    :close-on-click-modal="true"
    class="capability-detail-drawer"
  >
    <template #header>
      <div class="drawer-header">
        <span class="drawer-title">详情</span>
        <button class="drawer-close" @click="visible = false">×</button>
      </div>
    </template>
    <div v-if="loading" class="drawer-loading">
      <el-skeleton :rows="8" animated />
    </div>
    <div v-else-if="detail" class="drawer-body">
      <div class="detail-item">
        <label class="detail-label">能力名称</label>
        <el-input :value="detail.capability_name" disabled />
      </div>
      <div class="detail-item">
        <label class="detail-label">
          输入数据集类型
          <el-tooltip content="能力运行时，需要给能力输入一个数据集，在该处需要定义能力支持的数据集类型。" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <el-input :value="detail.input_dataset_type_name" disabled />
      </div>
      <div class="detail-item">
        <label class="detail-label">
          输出数据集类型
          <el-tooltip content="能力运行后，会输出一个新的数据集，在该处需要定义能力支持的输出数据集类型。" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <el-input :value="detail.output_dataset_type_name" disabled />
      </div>
      <div class="detail-item">
        <label class="detail-label">
          模板类型
          <el-tooltip content="如果需要在标注页面回显处理后的预识别结果，请选择模板进行关联；如果不需要，请选择无。" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <el-input :value="detail.template_type_name || '无'" disabled />
      </div>
      <div class="detail-item">
        <label class="detail-label">
          标签
          <el-tooltip content="通过添加标签，可以对能力进行简单分类，在能力列表支持按照分类查询。" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <div v-if="detail.tag_names && detail.tag_names.length > 0" class="tag-list">
          <el-tag v-for="tag in detail.tag_names" :key="tag" size="small" class="tag-item">{{ tag }}</el-tag>
        </div>
        <span v-else class="detail-empty">--</span>
      </div>
      <div class="detail-item">
        <label class="detail-label">简述</label>
        <el-input
          type="textarea"
          :value="detail.description"
          :rows="6"
          disabled
        />
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, watch } from 'vue'
import { getCapabilityDetail } from '../../../api/capability.js'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  capabilityId: { type: [String, Number], default: null }
})
const emit = defineEmits(['update:modelValue'])

const visible = ref(props.modelValue)
const loading = ref(false)
const detail = ref(null)

watch(() => props.modelValue, val => { visible.value = val })
watch(visible, val => { emit('update:modelValue', val) })

watch(() => props.capabilityId, async (id) => {
  if (id && visible.value) {
    await loadDetail(id)
  }
})

watch(visible, async (val) => {
  if (val && props.capabilityId) {
    await loadDetail(props.capabilityId)
  }
})

async function loadDetail(id) {
  loading.value = true
  try {
    const res = await getCapabilityDetail(id)
    if (res && res.code === 200) {
      detail.value = res.data
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.drawer-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.drawer-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}
.drawer-close {
  background: none;
  border: none;
  font-size: 20px;
  color: #909399;
  cursor: pointer;
}
.drawer-close:hover { color: #606266; }
.drawer-body {
  padding: 8px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.drawer-loading {
  padding: 16px;
}
.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.detail-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 4px;
}
.help-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid #9ca3af;
  color: #9ca3af;
  font-size: 11px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.tag-item {
  background: #ecf5ff;
  color: #409eff;
  border-color: #b3d8ff;
}
.detail-empty {
  color: #909399;
  font-size: 14px;
}
</style>

<style>
.capability-detail-drawer .el-drawer__header {
  padding: 16px 20px !important;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 0 !important;
}
.capability-detail-drawer .el-drawer__body {
  padding: 20px !important;
  overflow-y: auto;
}
</style>
