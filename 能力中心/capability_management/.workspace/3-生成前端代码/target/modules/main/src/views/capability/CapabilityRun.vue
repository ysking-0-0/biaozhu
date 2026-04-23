
<template>
  <div class="page-container">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <span class="breadcrumb-link" @click="router.push({ name: 'CapabilityManage' })">{{ $t('route.capabilityManage') }}</span>
      <span class="breadcrumb-sep">/</span>
      <span class="breadcrumb-current">{{ $t('run.title') }}</span>
    </div>

    <h1 class="page-title">{{ $t('run.title') }}</h1>

    <div class="form-card" v-loading="loading">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="run-form"
      >
        <!-- 名称 -->
        <el-form-item :label="$t('run.capabilityName')">
          <el-input
            :value="capabilityName"
            disabled
            style="width: 320px;"
          />
        </el-form-item>

        <!-- 选择版本 -->
        <el-form-item :label="$t('run.selectVersion')" prop="version_id" required>
          <el-select
            v-model="form.version_id"
            style="width: 320px;"
            @change="onVersionChange"
          >
            <el-option
              v-for="v in versionList"
              :key="v.id"
              :label="`${v.version_no}(${v.version_alias})`"
              :value="v.id"
            />
          </el-select>
        </el-form-item>

        <!-- 输入数据集 -->
        <el-form-item :label="$t('run.inputDataset')" prop="input_dataset_id" required>
          <div class="input-with-btn">
            <el-input
              v-model="inputDatasetName"
              :placeholder="$t('run.inputDatasetPlaceholder')"
              readonly
              style="width: 320px;"
            />
            <el-button type="primary" link @click="datasetDialogVisible = true">{{ $t('run.selectDataset') }}</el-button>
          </div>
        </el-form-item>

        <!-- 输出数据集 -->
        <el-form-item :label="$t('run.outputDataset')" prop="output_dataset_name" required>
          <el-input
            v-model="form.output_dataset_name"
            :placeholder="$t('run.outputDatasetPlaceholder')"
            style="width: 320px;"
          />
        </el-form-item>

        <!-- 参数设置 -->
        <el-form-item v-if="currentVersionParams.length > 0" :label="$t('run.paramSettings')">
          <div class="param-settings-box">
            <div
              v-for="param in currentVersionParams"
              :key="param.id || param.param_order"
              class="param-item"
            >
              <!-- 单选 -->
              <template v-if="param.param_type === 0">
                <div class="param-label">
                  <span v-if="param.is_required" class="required-star">*</span>
                  {{ param.zh_name }}
                  <el-tooltip v-if="param.help_tip" :content="param.help_tip" placement="top">
                    <span class="help-icon">?</span>
                  </el-tooltip>
                </div>
                <el-radio-group v-model="paramValues[param.en_name]">
                  <el-radio
                    v-for="opt in param.values"
                    :key="opt.id || opt.option_value"
                    :label="opt.option_value"
                  >{{ opt.option_display || opt.option_value }}</el-radio>
                </el-radio-group>
              </template>
              <!-- 多选 -->
              <template v-else-if="param.param_type === 1">
                <div class="param-label">
                  <span v-if="param.is_required" class="required-star">*</span>
                  {{ param.zh_name }}
                  <el-tooltip v-if="param.help_tip" :content="param.help_tip" placement="top">
                    <span class="help-icon">?</span>
                  </el-tooltip>
                </div>
                <el-checkbox-group v-model="paramValues[param.en_name]">
                  <el-checkbox
                    v-for="opt in param.values"
                    :key="opt.id || opt.option_value"
                    :label="opt.option_value"
                  >{{ opt.option_display || opt.option_value }}</el-checkbox>
                </el-checkbox-group>
              </template>
              <!-- 输入 - 数字 -->
              <template v-else-if="param.param_type === 2 && param.data_type === 0">
                <div class="param-label">
                  <span v-if="param.is_required" class="required-star">*</span>
                  {{ param.zh_name }}
                  <el-tooltip v-if="param.help_tip" :content="param.help_tip" placement="top">
                    <span class="help-icon">?</span>
                  </el-tooltip>
                </div>
                <el-input-number v-model="paramValues[param.en_name]" style="width: 200px;" />
              </template>
              <!-- 输入 - 日期 -->
              <template v-else-if="param.param_type === 2 && param.data_type === 1">
                <div class="param-label">
                  <span v-if="param.is_required" class="required-star">*</span>
                  {{ param.zh_name }}
                  <el-tooltip v-if="param.help_tip" :content="param.help_tip" placement="top">
                    <span class="help-icon">?</span>
                  </el-tooltip>
                </div>
                <el-date-picker v-model="paramValues[param.en_name]" type="date" style="width: 200px;" />
              </template>
              <!-- 输入 - 字符 -->
              <template v-else-if="param.param_type === 2">
                <div class="param-label">
                  <span v-if="param.is_required" class="required-star">*</span>
                  {{ param.zh_name }}
                  <el-tooltip v-if="param.help_tip" :content="param.help_tip" placement="top">
                    <span class="help-icon">?</span>
                  </el-tooltip>
                </div>
                <el-input v-model="paramValues[param.en_name]" style="width: 320px;" />
              </template>
            </div>
          </div>
        </el-form-item>

        <!-- 运行按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleRun">{{ $t('run.runBtn') }}</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 选择数据集弹窗 -->
    <DatasetSelectDialog
      v-model="datasetDialogVisible"
      @confirm="onDatasetSelected"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  getCapabilityDetail,
  getVersionPage,
  getVersionDetail,
  runCapability
} from '../../api/capability.js'
import DatasetSelectDialog from './components/DatasetSelectDialog.vue'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const capabilityId = route.query.capabilityId
const capabilityName = ref('')
const loading = ref(false)
const versionList = ref([])
const currentVersionParams = ref([])
const paramValues = reactive({})
const inputDatasetName = ref('')
const datasetDialogVisible = ref(false)
const formRef = ref(null)

const form = reactive({
  version_id: '',
  input_dataset_id: '',
  output_dataset_name: ''
})

const rules = {
  version_id: [{ required: true, message: '请选择版本', trigger: 'change' }],
  input_dataset_id: [{ required: true, message: '请选择输入数据集', trigger: 'change' }],
  output_dataset_name: [{ required: true, message: '请填写输出数据集名称', trigger: 'blur' }]
}

onMounted(async () => {
  await loadCapabilityInfo()
})

async function loadCapabilityInfo() {
  if (!capabilityId) return
  loading.value = true
  try {
    const res = await getCapabilityDetail(capabilityId)
    if (res && res.code === 200) {
      capabilityName.value = res.data.capability_name || ''
      const defaultVersionId = res.data.default_version_id
      // 加载启用版本列表
      const vRes = await getVersionPage({
        page_num: 1,
        page_size: 100,
        capability_id: capabilityId
      })
      if (vRes && vRes.code === 200) {
        versionList.value = (vRes.data.records || []).filter(v => v.version_status === 0)
        if (defaultVersionId) {
          const def = versionList.value.find(v => v.id === defaultVersionId)
          if (def) {
            form.version_id = def.id
            await onVersionChange(def.id)
          } else if (versionList.value.length > 0) {
            form.version_id = versionList.value[0].id
            await onVersionChange(versionList.value[0].id)
          }
        }
      }
    }
  } finally {
    loading.value = false
  }
}

async function onVersionChange(versionId) {
  currentVersionParams.value = []
  Object.keys(paramValues).forEach(k => delete paramValues[k])
  if (!versionId) return
  try {
    const res = await getVersionDetail(versionId)
    if (res && res.code === 200) {
      const params = res.data.params || []
      currentVersionParams.value = params
      params.forEach(p => {
        if (p.param_type === 1) {
          paramValues[p.en_name] = []
        } else {
          const def = p.values?.find(v => v.is_default === 1)
          paramValues[p.en_name] = def ? def.option_value : (p.param_type === 0 ? '' : undefined)
        }
      })
    }
  } catch (e) {}
}

function onDatasetSelected({ id, dataset_name }) {
  form.input_dataset_id = id
  inputDatasetName.value = dataset_name
  if (!form.output_dataset_name) {
    form.output_dataset_name = `${dataset_name}_预处理`
  }
}

async function handleRun() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    const res = await runCapability({
      capability_id: capabilityId,
      version_id: form.version_id,
      input_dataset_id: form.input_dataset_id,
      output_dataset_name: form.output_dataset_name
    })
    if (res && res.code === 200) {
      ElMessage.success(t('run.successMsg'))
      router.push({ name: 'CapabilityManage' })
    }
  } catch (e) {}
}
</script>

<style scoped>
.page-container {
  background: #f3f4f6;
  min-height: 100vh;
  padding: 24px;
  box-sizing: border-box;
}
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 20px;
}
.breadcrumb-link {
  cursor: pointer;
  color: #909399;
}
.breadcrumb-link:hover { color: #409eff; }
.breadcrumb-sep { color: #c0c4cc; }
.breadcrumb-current { color: #303133; font-weight: 500; }
.page-title {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 24px 0;
}
.form-card {
  background: #fff;
  border-radius: 6px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  max-width: 720px;
}
.run-form {
  max-width: 600px;
}
.input-with-btn {
  display: flex;
  align-items: center;
  gap: 8px;
}
.param-settings-box {
  background: #f9fafb;
  border-radius: 4px;
  padding: 16px;
  width: 100%;
  max-width: 560px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.param-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.param-label {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 4px;
}
.required-star {
  color: #f56c6c;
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
</style>
