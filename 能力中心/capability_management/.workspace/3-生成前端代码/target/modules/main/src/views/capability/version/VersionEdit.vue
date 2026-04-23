
<template>
  <div class="page-container">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <span class="breadcrumb-link" @click="router.push({ name: 'CapabilityManage' })">{{ $t('route.capabilityManage') }}</span>
      <span class="breadcrumb-sep">/</span>
      <span class="breadcrumb-link" @click="router.push({ name: 'CapabilityVersionList', query: { capabilityId } })">{{ $t('route.capabilityVersionList') }}</span>
      <span class="breadcrumb-sep">/</span>
      <span class="breadcrumb-current">{{ $t('route.capabilityVersionEdit') }}</span>
    </div>

    <h1 class="page-title">{{ $t('route.capabilityVersionEdit') }}</h1>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      class="version-form"
      v-loading="loading"
    >
      <!-- 版本号 -->
      <el-form-item>
        <template #label>
          <span>{{ $t('version.form.versionNo') }}</span>
          <el-tooltip :content="$t('version.form.versionNoTip')" placement="top">
            <span class="help-icon">?</span>
          </el-tooltip>
        </template>
        <el-input :value="form.version_no" disabled style="width: 160px;" />
      </el-form-item>

      <!-- 版本别名 -->
      <el-form-item :label="$t('version.form.versionAlias')" prop="version_alias" required>
        <el-input
          v-model="form.version_alias"
          :placeholder="$t('version.form.versionAliasPlaceholder')"
          maxlength="50"
          show-word-limit
          style="max-width: 400px;"
        />
      </el-form-item>

      <!-- 模型配置地址类型 -->
      <el-form-item :label="$t('version.form.modelConfigType')">
        <el-radio-group v-model="form.model_config_type" @change="onModelConfigTypeChange">
          <el-radio :label="0">{{ $t('version.form.imageAddress') }}</el-radio>
          <el-radio :label="1">{{ $t('version.form.modelSelect') }}</el-radio>
        </el-radio-group>
      </el-form-item>

      <!-- 镜像地址 -->
      <div v-if="form.model_config_type === 0" class="config-box">
        <el-form-item :label="$t('version.form.imageAddress')" prop="docker_image" required>
          <el-input
            v-model="form.docker_image"
            type="textarea"
            :rows="3"
            :placeholder="$t('version.form.imageAddressPlaceholder')"
            style="max-width: 500px;"
          />
        </el-form-item>
      </div>

      <!-- 模型选择 -->
      <div v-if="form.model_config_type === 1" class="config-box">
        <el-form-item :label="$t('version.form.modelSelect')" prop="model_id" required>
          <el-select v-model="form.model_id" style="max-width: 400px; width: 100%;">
            <el-option
              v-for="m in modelList"
              :key="m.id"
              :label="m.model_name"
              :value="m.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('version.form.prompt')">
          <el-input
            v-model="form.prompt"
            type="textarea"
            :rows="4"
            style="max-width: 500px;"
          />
        </el-form-item>
      </div>

      <!-- 参数设置（镜像地址模式） -->
      <template v-if="form.model_config_type === 0">
        <el-form-item>
          <template #label><span>参数设置</span></template>
          <div class="param-settings-wrap">
            <div class="label-mapping-row">
              <el-radio-group v-model="form.label_mapping_type">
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
            <div class="run-params-section">
              <div class="run-params-label">
                {{ $t('version.form.runParams') }}
                <el-tooltip :content="$t('version.form.runParamsTip')" placement="top">
                  <span class="help-icon">?</span>
                </el-tooltip>
              </div>
              <div class="param-table-container">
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
                      <th>{{ $t('version.form.paramAction') }}</th>
                    </tr>
                  </thead>
                  <tbody>
                    <template v-for="(param, idx) in form.params" :key="param._id">
                      <tr>
                        <td>
                          <span class="order-cell">
                            <span
                              v-if="param.children && param.children.length > 0"
                              class="toggle-icon"
                              @click="param._expanded = !param._expanded"
                            >{{ param._expanded ? '∨' : '›' }}</span>
                            {{ idx + 1 }}
                          </span>
                        </td>
                        <td><el-input v-model="param.zh_name" size="small" /></td>
                        <td><el-input v-model="param.en_name" size="small" /></td>
                        <td><el-input v-model="param.help_tip" size="small" /></td>
                        <td>
                          <el-checkbox v-model="param.is_required">{{ $t('version.form.paramRequired') }}</el-checkbox>
                        </td>
                        <td>
                          <el-select v-model="param.param_type" size="small" style="width: 90px;">
                            <el-option :label="$t('version.form.paramTypeRadio')" :value="0" />
                            <el-option :label="$t('version.form.paramTypeCheckbox')" :value="1" />
                            <el-option :label="$t('version.form.paramTypeInput')" :value="2" />
                          </el-select>
                        </td>
                        <td>
                          <el-select v-model="param.data_type" size="small" style="width: 80px;">
                            <el-option :label="$t('version.form.dataTypeNumber')" :value="0" />
                            <el-option :label="$t('version.form.dataTypeDate')" :value="1" />
                            <el-option :label="$t('version.form.dataTypeString')" :value="2" />
                          </el-select>
                        </td>
                        <td>
                          <div class="param-actions">
                            <el-button link type="primary" size="small" @click="addSubParam(param)">{{ $t('version.form.addSubParam') }}</el-button>
                            <el-button link type="primary" size="small" @click="removeParam(idx)">{{ $t('version.form.deleteParam') }}</el-button>
                          </div>
                        </td>
                      </tr>
                      <template v-if="param._expanded !== false">
                        <tr
                          v-for="(child, ci) in param.children"
                          :key="child._id"
                          class="sub-param-row"
                        >
                          <td class="sub-idx">{{ idx + 1 }}_{{ ci + 1 }}</td>
                          <template v-if="[0, 1].includes(param.param_type)">
                            <td colspan="2">
                              <div class="sub-val-row">
                                <el-input v-model="child.option_value" size="small" style="width: 120px;" placeholder="选项值" />
                                <el-checkbox v-model="child.is_default">默认项</el-checkbox>
                              </div>
                            </td>
                            <td colspan="4"></td>
                          </template>
                          <template v-else>
                            <td colspan="6"><span class="text-gray">输入类型无需配置子项</span></td>
                          </template>
                          <td>
                            <el-button link type="primary" size="small" @click="removeSubParam(param, ci)">{{ $t('version.form.deleteParam') }}</el-button>
                          </td>
                        </tr>
                      </template>
                    </template>
                  </tbody>
                </table>
                <div class="add-param-btn-wrap">
                  <el-button class="add-param-btn" @click="addParam">{{ $t('version.form.addParam') }}</el-button>
                </div>
              </div>
            </div>
          </div>
        </el-form-item>

        <!-- 是否需要GPU -->
        <el-form-item :label="$t('version.form.needGpu')">
          <el-radio-group v-model="form.need_gpu">
            <el-radio :label="1">
              {{ $t('version.form.needGpuYes') }}
              <el-tooltip :content="$t('version.form.needGpuYesTip')" placement="top">
                <span class="help-icon">?</span>
              </el-tooltip>
            </el-radio>
            <el-radio :label="0">
              {{ $t('version.form.needGpuNo') }}
              <el-tooltip :content="$t('version.form.needGpuNoTip')" placement="top">
                <span class="help-icon">?</span>
              </el-tooltip>
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 资源要求 -->
        <el-form-item>
          <template #label>
            <span>{{ $t('version.form.resourceRequirement') }}</span>
            <el-tooltip :content="$t('version.form.resourceTip')" placement="top">
              <span class="help-icon">?</span>
            </el-tooltip>
          </template>
          <div class="resource-row">
            <span>{{ $t('version.form.cpuCores') }}</span>
            <el-input-number v-model="form.cpu_cores" :min="1" :step="1" :precision="0" style="width: 100px;" />
            <span>{{ $t('version.form.cpuUnit') }}</span>
            <template v-if="form.need_gpu === 1">
              <span>{{ $t('version.form.gpuMemory') }}</span>
              <el-input-number v-model="form.gpu_memory" :min="0" :step="0.1" :precision="1" style="width: 100px;" />
              <span>{{ $t('version.form.gpuUnit') }}</span>
            </template>
            <span>{{ $t('version.form.ramMemory') }}</span>
            <el-input-number v-model="form.ram_memory" :min="0" :step="0.1" :precision="1" style="width: 100px;" />
            <span>{{ $t('version.form.ramUnit') }}</span>
          </div>
        </el-form-item>
      </template>

      <!-- 底部按钮 -->
      <el-form-item>
        <div class="form-actions">
          <el-button type="primary" @click="handleSave">{{ $t('version.form.saveBtn') }}</el-button>
          <el-button @click="handleReset">{{ $t('version.form.resetBtn') }}</el-button>
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { getVersionDetail, updateVersion, getModelList } from '../../../api/capability.js'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const versionId = route.query.id
const capabilityId = ref('')
const formRef = ref(null)
const modelList = ref([])
const loading = ref(false)
let paramIdCounter = 0
let originalData = null

const form = reactive({
  version_no: '',
  version_alias: '',
  model_config_type: 0,
  docker_image: '',
  model_id: '',
  prompt: '',
  label_mapping_type: 0,
  need_gpu: 0,
  cpu_cores: 4,
  gpu_memory: null,
  ram_memory: 8,
  params: []
})

const rules = {
  version_alias: [
    { required: true, message: '请输入版本别名', trigger: 'blur' },
    { max: 50, message: '最多50个字符', trigger: 'blur' }
  ],
  docker_image: [{ required: true, message: '请输入镜像地址', trigger: 'blur' }],
  model_id: [{ required: true, message: '请选择模型', trigger: 'change' }]
}

onMounted(async () => {
  await loadModelList()
  await loadDetail()
})

async function loadModelList() {
  try {
    const res = await getModelList()
    if (res && res.code === 200) modelList.value = res.data || []
  } catch (e) {}
}

async function loadDetail() {
  if (!versionId) return
  loading.value = true
  try {
    const res = await getVersionDetail(versionId)
    if (res && res.code === 200) {
      const d = res.data
      form.version_no = d.version_no || ''
      form.version_alias = d.version_alias || ''
      form.model_config_type = d.model_config_type ?? 0
      form.docker_image = d.docker_image || ''
      form.model_id = d.model_id || ''
      form.label_mapping_type = d.label_mapping_type ?? 0
      form.need_gpu = d.need_gpu ?? 0
      form.cpu_cores = d.cpu_cores ?? 4
      form.gpu_memory = d.gpu_memory ?? null
      form.ram_memory = d.ram_memory ?? 8
      form.params = (d.params || []).map(p => ({
        _id: ++paramIdCounter,
        _expanded: true,
        id: p.id,
        param_order: p.param_order,
        zh_name: p.zh_name,
        en_name: p.en_name,
        help_tip: p.help_tip || '',
        is_required: p.is_required === 1,
        param_type: p.param_type,
        data_type: p.data_type,
        children: (p.values || []).map(v => ({
          _id: ++paramIdCounter,
          id: v.id,
          option_value: v.option_value,
          option_display: v.option_display,
          is_default: v.is_default === 1,
          value_order: v.value_order
        }))
      }))
      originalData = JSON.parse(JSON.stringify(form))
    }
  } finally {
    loading.value = false
  }
}

function onModelConfigTypeChange() {
  form.docker_image = ''
  form.model_id = ''
  form.prompt = ''
}

function addParam() {
  form.params.push({
    _id: ++paramIdCounter,
    _expanded: true,
    id: null,
    param_order: form.params.length + 1,
    zh_name: '',
    en_name: '',
    help_tip: '',
    is_required: true,
    param_type: 2,
    data_type: 2,
    children: []
  })
}

function removeParam(idx) {
  form.params.splice(idx, 1)
}

function addSubParam(param) {
  if (param.param_type === 2) {
    ElMessage.info('输入类型无需新增子项')
    return
  }
  if (!param.children) param.children = []
  param.children.push({
    _id: ++paramIdCounter,
    id: null,
    option_value: '',
    option_display: '',
    is_default: false,
    value_order: param.children.length + 1
  })
  param._expanded = true
}

function removeSubParam(param, ci) {
  param.children.splice(ci, 1)
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    const params = form.params.map((p, idx) => ({
      id: p.id || null,
      param_order: idx + 1,
      zh_name: p.zh_name,
      en_name: p.en_name,
      help_tip: p.help_tip,
      is_required: p.is_required ? 1 : 0,
      param_type: p.param_type,
      data_type: p.data_type,
      values: (p.children || []).map((c, ci) => ({
        id: c.id || null,
        parent_value_id: null,
        option_value: c.option_value,
        option_display: c.option_display || c.option_value,
        is_default: c.is_default ? 1 : 0,
        value_order: ci + 1
      }))
    }))
    const payload = {
      id: versionId,
      version_alias: form.version_alias,
      model_config_type: form.model_config_type,
      docker_image: form.model_config_type === 0 ? form.docker_image : null,
      model_id: form.model_config_type === 1 ? form.model_id : null,
      label_mapping_type: form.label_mapping_type,
      need_gpu: form.need_gpu,
      cpu_cores: form.model_config_type === 0 ? form.cpu_cores : null,
      gpu_memory: (form.model_config_type === 0 && form.need_gpu === 1) ? form.gpu_memory : null,
      ram_memory: form.model_config_type === 0 ? form.ram_memory : null,
      params
    }
    const res = await updateVersion(payload)
    if (res && res.code === 200) {
      ElMessage.success('保存成功')
      router.push({ name: 'CapabilityVersionList', query: { capabilityId: capabilityId.value } })
    }
  } catch (e) {}
}

function handleReset() {
  if (originalData) {
    Object.keys(originalData).forEach(k => {
      if (k === 'params') {
        form.params = JSON.parse(JSON.stringify(originalData.params))
      } else {
        form[k] = originalData[k]
      }
    })
  }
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
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 20px 0;
}
.version-form {
  max-width: 900px;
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
  margin-left: 4px;
  vertical-align: middle;
}
.config-box {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 16px;
  max-width: 600px;
  margin-bottom: 16px;
}
.param-settings-wrap {
  background: #f9fafb;
  border-radius: 4px;
  padding: 16px;
  width: 100%;
  max-width: 860px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.label-mapping-row {
  display: flex;
  align-items: center;
  gap: 24px;
}
.run-params-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.run-params-label {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 4px;
}
.param-table-container {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
}
.param-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  background: #fff;
}
.param-table th {
  background: #f3f4f6;
  padding: 8px 8px;
  text-align: left;
  font-weight: 500;
  color: #606266;
  border-bottom: 1px solid #e4e7ed;
  white-space: nowrap;
}
.param-table td {
  padding: 6px 8px;
  border-bottom: 1px solid #f0f0f0;
  vertical-align: middle;
}
.sub-param-row td { background: #fafafa; }
.sub-idx { padding-left: 20px; color: #909399; font-size: 12px; }
.sub-val-row { display: flex; align-items: center; gap: 12px; }
.order-cell { display: flex; align-items: center; gap: 4px; }
.toggle-icon { cursor: pointer; color: #409eff; font-size: 12px; user-select: none; }
.param-actions { display: flex; gap: 4px; }
.add-param-btn-wrap { padding: 8px; border-top: 1px solid #e4e7ed; }
.add-param-btn {
  width: 100%;
  border: 1px dashed #dcdfe6;
  color: #909399;
  background: #fff;
  font-size: 13px;
}
.add-param-btn:hover { color: #409eff; border-color: #409eff; }
.resource-row { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; font-size: 13px; }
.form-actions { display: flex; align-items: center; gap: 12px; }
.text-gray { color: #909399; font-size: 12px; }
</style>
