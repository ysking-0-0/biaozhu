
<template>
  <div class="page-container">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <span class="breadcrumb-link" @click="router.push({ name: 'CapabilityManage' })">{{ $t('route.capabilityManage') }}</span>
      <span class="breadcrumb-sep">/</span>
      <span class="breadcrumb-current">{{ $t('route.capabilityEdit') }}</span>
    </div>

    <h1 class="page-title">{{ $t('route.capabilityEdit') }}</h1>

    <div class="form-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="capability-form"
        v-loading="loading"
      >
        <!-- 能力名称 -->
        <el-form-item :label="$t('capability.form.name')" prop="capability_name" required>
          <el-input
            v-model="form.capability_name"
            :placeholder="$t('capability.form.namePlaceholder')"
            maxlength="50"
            show-word-limit
            style="max-width: 400px;"
          />
        </el-form-item>

        <!-- 输入数据集类型 -->
        <el-form-item prop="input_dataset_type" required>
          <template #label>
            <span>{{ $t('capability.form.inputDatasetType') }}</span>
            <el-tooltip :content="$t('capability.form.inputDatasetTypeTip')" placement="top">
              <span class="help-icon">?</span>
            </el-tooltip>
          </template>
          <el-select
            v-model="form.input_dataset_type"
            :placeholder="$t('capability.form.selectPlaceholder')"
            style="max-width: 400px; width: 100%;"
          >
            <el-option
              v-for="item in fileTypeList"
              :key="item.id"
              :label="item.type_desc"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 输出数据集类型 -->
        <el-form-item prop="output_dataset_type" required>
          <template #label>
            <span>{{ $t('capability.form.outputDatasetType') }}</span>
            <el-tooltip :content="$t('capability.form.outputDatasetTypeTip')" placement="top">
              <span class="help-icon">?</span>
            </el-tooltip>
          </template>
          <el-select
            v-model="form.output_dataset_type"
            :placeholder="$t('capability.form.selectPlaceholder')"
            style="max-width: 400px; width: 100%;"
          >
            <el-option
              v-for="item in fileTypeList"
              :key="item.id"
              :label="item.type_desc"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 模板类型 -->
        <el-form-item>
          <template #label>
            <span>{{ $t('capability.form.templateType') }}</span>
            <el-tooltip :content="$t('capability.form.templateTypeTip')" placement="top">
              <span class="help-icon">?</span>
            </el-tooltip>
          </template>
          <el-select
            v-model="form.template_type"
            :placeholder="$t('capability.form.none')"
            style="max-width: 400px; width: 100%;"
            clearable
          >
            <el-option :label="$t('capability.form.none')" value="" />
            <el-option
              v-for="item in toolList"
              :key="item.id"
              :label="item.template_type_desc"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <!-- 标签 -->
        <el-form-item>
          <template #label>
            <span>{{ $t('capability.form.tag') }}</span>
            <el-tooltip :content="$t('capability.form.tagTip')" placement="top">
              <span class="help-icon">?</span>
            </el-tooltip>
          </template>
          <div class="tag-input-area">
            <el-tag
              v-for="(tag, idx) in form.tag_names"
              :key="idx"
              closable
              @close="removeTag(idx)"
              class="form-tag"
            >{{ tag }}</el-tag>
            <div v-if="showTagInput" class="tag-input-wrap">
              <el-input
                ref="tagInputRef"
                v-model="tagInputVal"
                size="small"
                style="width: 120px;"
                @keyup.enter="confirmTag"
                @blur="confirmTag"
              />
            </div>
            <el-button v-else size="small" @click="openTagInput">{{ $t('capability.form.addTag') }}</el-button>
          </div>
        </el-form-item>

        <!-- 简述 -->
        <el-form-item :label="$t('capability.form.description')">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            :placeholder="$t('capability.form.descriptionPlaceholder')"
            maxlength="500"
            show-word-limit
            style="max-width: 500px;"
          />
        </el-form-item>

        <!-- 按钮 -->
        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" @click="handleSave">{{ $t('capability.form.saveBtn') }}</el-button>
            <el-button link type="primary" @click="handleReset">{{ $t('capability.form.resetBtn') }}</el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  getCapabilityDetail,
  updateCapability,
  getFileTypeList,
  getToolList
} from '../../api/capability.js'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const formRef = ref(null)
const tagInputRef = ref(null)
const showTagInput = ref(false)
const tagInputVal = ref('')
const fileTypeList = ref([])
const toolList = ref([])
const loading = ref(false)
const capabilityId = route.query.id

const form = reactive({
  capability_name: '',
  input_dataset_type: '',
  output_dataset_type: '',
  template_type: '',
  description: '',
  tag_names: []
})

let originalData = null

const rules = {
  capability_name: [
    { required: true, message: '请输入能力名称', trigger: 'blur' },
    { max: 50, message: '最多50个字符', trigger: 'blur' }
  ],
  input_dataset_type: [
    { required: true, message: '请选择输入数据集类型', trigger: 'change' }
  ],
  output_dataset_type: [
    { required: true, message: '请选择输出数据集类型', trigger: 'change' }
  ]
}

onMounted(async () => {
  await loadOptions()
  await loadDetail()
})

async function loadOptions() {
  try {
    const [ftRes, tlRes] = await Promise.all([getFileTypeList(), getToolList()])
    if (ftRes && ftRes.code === 200) fileTypeList.value = ftRes.data || []
    if (tlRes && tlRes.code === 200) toolList.value = tlRes.data || []
  } catch (e) {}
}

async function loadDetail() {
  if (!capabilityId) return
  loading.value = true
  try {
    const res = await getCapabilityDetail(capabilityId)
    if (res && res.code === 200) {
      const d = res.data
      form.capability_name = d.capability_name || ''
      form.input_dataset_type = d.input_dataset_type_id || ''
      form.output_dataset_type = d.output_dataset_type_id || ''
      form.template_type = d.template_type_id || ''
      form.description = d.description || ''
      form.tag_names = d.tag_names ? [...d.tag_names] : []
      originalData = { ...form, tag_names: [...form.tag_names] }
    }
  } finally {
    loading.value = false
  }
}

function openTagInput() {
  showTagInput.value = true
  nextTick(() => tagInputRef.value?.focus())
}

function confirmTag() {
  const val = tagInputVal.value.trim()
  if (val && !form.tag_names.includes(val)) {
    form.tag_names.push(val)
  }
  tagInputVal.value = ''
  showTagInput.value = false
}

function removeTag(idx) {
  form.tag_names.splice(idx, 1)
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    const res = await updateCapability({
      id: capabilityId,
      capability_name: form.capability_name,
      input_dataset_type: form.input_dataset_type,
      output_dataset_type: form.output_dataset_type,
      template_type: form.template_type || null,
      description: form.description,
      tag_names: form.tag_names
    })
    if (res && res.code === 200) {
      ElMessage.success('保存成功')
      router.push({ name: 'CapabilityManage' })
    }
  } catch (e) {}
}

function handleReset() {
  if (originalData) {
    form.capability_name = originalData.capability_name
    form.input_dataset_type = originalData.input_dataset_type
    form.output_dataset_type = originalData.output_dataset_type
    form.template_type = originalData.template_type
    form.description = originalData.description
    form.tag_names = [...originalData.tag_names]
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
.capability-form {
  max-width: 600px;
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
.tag-input-area {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
}
.form-tag {
  background: #ecf5ff;
  color: #409eff;
  border-color: #b3d8ff;
}
.tag-input-wrap {
  display: inline-flex;
}
.form-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
