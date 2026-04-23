
<template>
  <el-drawer
    v-model="visible"
    direction="rtl"
    size="50%"
    :show-close="false"
    class="version-detail-drawer"
  >
    <template #header>
      <div class="drawer-header">
        <span class="drawer-title">详情</span>
        <button class="drawer-close" @click="visible = false">×</button>
      </div>
    </template>
    <div v-if="loading" class="drawer-loading">
      <el-skeleton :rows="10" animated />
    </div>
    <div v-else-if="detail" class="drawer-body">
      <!-- 版本号 -->
      <div class="detail-item">
        <label class="detail-label">
          {{ $t('version.form.versionNo') }}
          <el-tooltip :content="$t('version.form.versionNoTip')" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <el-input :value="detail.version_no" disabled style="max-width: 200px;" />
      </div>
      <!-- 版本别名 -->
      <div class="detail-item">
        <label class="detail-label">{{ $t('version.form.versionAlias') }}</label>
        <el-input :value="detail.version_alias" disabled style="max-width: 400px;" />
      </div>
      <!-- 镜像地址 -->
      <div class="detail-item" v-if="detail.model_config_type === 0">
        <label class="detail-label">{{ $t('version.form.imageAddress') }}</label>
        <el-input type="textarea" :value="detail.docker_image" disabled :rows="3" style="max-width: 500px;" />
      </div>
      <!-- 模型选择 -->
      <div class="detail-item" v-if="detail.model_config_type === 1">
        <label class="detail-label">{{ $t('version.form.modelSelect') }}</label>
        <el-input :value="detail.model_name" disabled style="max-width: 400px;" />
      </div>
      <!-- 版本内容 -->
      <div class="detail-item">
        <label class="detail-label">版本内容</label>
        <el-input type="textarea" :value="detail.version_content || ''" disabled :rows="6" />
      </div>
      <!-- 参数设置 -->
      <div class="detail-item" v-if="detail.model_config_type === 0">
        <label class="detail-label">{{ $t('version.form.runParams') }}</label>
        <div class="param-section">
          <!-- 标签映射 -->
          <div class="label-mapping">
            <el-radio-group :model-value="detail.label_mapping_type" disabled>
              <el-radio :label="0">{{ $t('version.form.noMapping') }}</el-radio>
              <el-radio :label="1">
                {{ $t('version.form.modelLabel') }}
                <el-tooltip :content="$t('version.form.modelLabelTip')" placement="top">
                  <span class="help-icon">?</span>
                </el-tooltip>
              </el-radio>
              <el-radio :label="2">
                {{ $t('version.form.prompt') }}
                <el-tooltip :content="$t('version.form.promptTip')" placement="top">
                  <span class="help-icon">?</span>
                </el-tooltip>
              </el-radio>
            </el-radio-group>
          </div>
          <!-- 运行参数表格 -->
          <div v-if="detail.params && detail.params.length > 0" class="param-table-wrap">
            <table class="param-table">
              <thead>
                <tr>
                  <th>{{ $t('version.form.paramOrder') }}</th>
                  <th>{{ $t('version.form.paramZhName') }}</th>
                  <th>{{ $t('version.form.paramEnName') }}</th>
                  <th>{{ $t('version.form.paramHelpTip') }}</th>
                  <th>{{ $t('version.form.paramRequired') }}</th>
                  <th>{{ $t('version.form.paramType') }}</th>
                  <th>{{ $t('version.form.paramDataType') }}</th>
                </tr>
              </thead>
              <tbody>
                <template v-for="(param, idx) in detail.params" :key="param.id">
                  <tr>
                    <td>{{ idx + 1 }}</td>
                    <td><el-input :value="param.zh_name" disabled size="small" /></td>
                    <td><el-input :value="param.en_name" disabled size="small" /></td>
                    <td><el-input :value="param.help_tip" disabled size="small" /></td>
                    <td>
                      <el-checkbox :model-value="param.is_required === 1" disabled>必填</el-checkbox>
                    </td>
                    <td>
                      <el-select :model-value="param.param_type" disabled size="small" style="width: 80px;">
                        <el-option :label="$t('version.form.paramTypeRadio')" :value="0" />
                        <el-option :label="$t('version.form.paramTypeCheckbox')" :value="1" />
                        <el-option :label="$t('version.form.paramTypeInput')" :value="2" />
                      </el-select>
                    </td>
                    <td>
                      <el-select :model-value="param.data_type" disabled size="small" style="width: 80px;">
                        <el-option :label="$t('version.form.dataTypeNumber')" :value="0" />
                        <el-option :label="$t('version.form.dataTypeDate')" :value="1" />
                        <el-option :label="$t('version.form.dataTypeString')" :value="2" />
                      </el-select>
                    </td>
                  </tr>
                  <!-- 子项 -->
                  <tr v-for="(val, vi) in param.values" :key="val.id || vi" class="sub-row">
                    <td class="sub-idx">{{ idx + 1 }}_{{ vi + 1 }}</td>
                    <td colspan="6">
                      <div class="sub-val-row">
                        <el-input :value="val.option_value" disabled size="small" style="width: 120px;" placeholder="选项值" />
                        <el-checkbox :model-value="val.is_default === 1" disabled>默认项</el-checkbox>
                      </div>
                    </td>
                  </tr>
                </template>
              </tbody>
            </table>
          </div>
        </div>
      </div>
      <!-- 是否需要GPU -->
      <div class="detail-item" v-if="detail.model_config_type === 0">
        <label class="detail-label">{{ $t('version.form.needGpu') }}</label>
        <el-radio-group :model-value="detail.need_gpu" disabled>
          <el-radio :label="1">{{ $t('version.form.needGpuYes') }}</el-radio>
          <el-radio :label="0">{{ $t('version.form.needGpuNo') }}</el-radio>
        </el-radio-group>
      </div>
      <!-- 资源要求 -->
      <div class="detail-item" v-if="detail.model_config_type === 0">
        <label class="detail-label">
          {{ $t('version.form.resourceRequirement') }}
          <el-tooltip :content="$t('version.form.resourceTip')" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </label>
        <div class="resource-row">
          <span>{{ $t('version.form.cpuCores') }}</span>
          <el-input :value="detail.cpu_cores" disabled style="width: 80px;" />
          <span>{{ $t('version.form.cpuUnit') }}</span>
          <template v-if="detail.need_gpu === 1">
            <span>{{ $t('version.form.gpuMemory') }}</span>
            <el-input :value="detail.gpu_memory" disabled style="width: 80px;" />
            <span>{{ $t('version.form.gpuUnit') }}</span>
          </template>
          <span>{{ $t('version.form.ramMemory') }}</span>
          <el-input :value="detail.ram_memory" disabled style="width: 80px;" />
          <span>{{ $t('version.form.ramUnit') }}</span>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup>
import { ref, watch } from 'vue'
import { getVersionDetail } from '../../../../api/capability.js'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  versionId: { type: [String, Number], default: null }
})
const emit = defineEmits(['update:modelValue'])

const visible = ref(props.modelValue)
const loading = ref(false)
const detail = ref(null)

watch(() => props.modelValue, val => { visible.value = val })
watch(visible, val => { emit('update:modelValue', val) })

watch(visible, async (val) => {
  if (val && props.versionId) {
    await loadDetail(props.versionId)
  }
})

watch(() => props.versionId, async (id) => {
  if (id && visible.value) {
    await loadDetail(id)
  }
})

async function loadDetail(id) {
  loading.value = true
  detail.value = null
  try {
    const res = await getVersionDetail(id)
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
.drawer-loading { padding: 16px; }
.detail-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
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
  margin-left: 2px;
}
.param-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.label-mapping {
  background: #f9fafb;
  padding: 12px;
  border-radius: 4px;
}
.param-table-wrap {
  overflow-x: auto;
}
.param-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}
.param-table th {
  background: #f3f4f6;
  padding: 8px 10px;
  text-align: left;
  font-weight: 500;
  color: #606266;
  border-bottom: 1px solid #e4e7ed;
}
.param-table td {
  padding: 8px 10px;
  border-bottom: 1px solid #f0f0f0;
  vertical-align: middle;
}
.sub-row td {
  background: #fafafa;
}
.sub-idx {
  padding-left: 20px;
  color: #909399;
}
.sub-val-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.resource-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  font-size: 13px;
}
</style>

<style>
.version-detail-drawer .el-drawer__header {
  padding: 16px 20px !important;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 0 !important;
}
.version-detail-drawer .el-drawer__body {
  padding: 20px !important;
  overflow-y: auto;
}
</style>
