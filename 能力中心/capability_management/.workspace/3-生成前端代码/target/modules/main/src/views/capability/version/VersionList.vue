
<template>
  <div class="page-container">
    <!-- 面包屑 -->
    <div class="breadcrumb">
      <span class="breadcrumb-link" @click="router.push({ name: 'CapabilityManage' })">{{ $t('route.capabilityManage') }}</span>
      <span class="breadcrumb-sep">/</span>
      <span class="breadcrumb-current">{{ $t('route.capabilityVersionList') }}</span>
    </div>

    <h1 class="page-title">{{ capabilityName }}</h1>
    <p class="page-subtitle">{{ capabilityDesc }}</p>

    <!-- 搜索 + 新建 -->
    <div class="toolbar">
      <el-input
        v-model="searchAlias"
        :placeholder="$t('version.list.searchPlaceholder')"
        clearable
        style="width: 180px;"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #prefix>
          <img src="@backend_layout/assets/search-icon.png" style="width:14px;height:14px;" alt="search" />
        </template>
      </el-input>
      <el-button type="primary" @click="goCreate">+ {{ $t('version.list.createBtn') }}</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" style="width: 100%;">
        <el-table-column :label="$t('version.list.colVersionNo')" prop="version_no" min-width="100" />
        <el-table-column :label="$t('version.list.colVersionAlias')" prop="version_alias" min-width="120" />
        <el-table-column :label="$t('version.list.colIsDefault')" min-width="100">
          <template #default="{ row }">
            <span v-if="row.is_default === 1" class="default-yes">
              <span class="status-dot dot-green"></span>
              {{ $t('version.isDefault.yes') }}
            </span>
            <span v-else class="default-no">{{ $t('version.isDefault.no') }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('version.list.colCreator')" prop="creator_name" min-width="100" />
        <el-table-column :label="$t('version.list.colCreatedTime')" min-width="160">
          <template #default="{ row }">{{ formatDateTime(row.created_time) }}</template>
        </el-table-column>
        <el-table-column :label="$t('version.list.colStatus')" min-width="100">
          <template #default="{ row }">
            <span :class="['status-badge', row.version_status === 0 ? 'status-enabled' : 'status-disabled']">
              <span class="status-dot"></span>
              {{ row.version_status_desc }}
            </span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('version.list.colAction')" min-width="160" align="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button link type="primary" @click="goEdit(row)">{{ $t('version.list.actionEdit') }}</el-button>
              <el-button link type="primary" @click="openDetail(row)">{{ $t('version.list.actionDetail') }}</el-button>
              <el-dropdown trigger="click" @command="cmd => handleCommand(cmd, row)">
                <span class="more-btn">···</span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="setDefault">{{ $t('version.list.actionSetDefault') }}</el-dropdown-item>
                    <el-dropdown-item v-if="row.version_status === 0" command="disable">{{ $t('version.list.actionDisable') }}</el-dropdown-item>
                    <el-dropdown-item v-if="row.version_status === 1" command="enable">{{ $t('version.list.actionEnable') }}</el-dropdown-item>
                    <el-dropdown-item command="delete">{{ $t('version.list.actionDelete') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="pagination-area">
      <Pagination
        :total="total"
        :page-num="pageNum"
        :page-size="pageSize"
        @change="handlePageChange"
      />
    </div>

    <!-- 版本详情抽屉 -->
    <VersionDetailDrawer
      v-model="detailDrawerVisible"
      :version-id="currentVersionId"
    />

    <!-- 设为默认版本确认弹窗 -->
    <el-dialog v-model="setDefaultDialogVisible" :show-close="false" width="560px" class="confirm-dialog">
      <template #header>
        <div class="confirm-header">
          <el-icon :size="36" color="#409eff" class="confirm-icon-bell"><Bell /></el-icon>
          <span class="confirm-title">{{ $t('version.setDefault.title') }}</span>
          <button class="close-btn" @click="setDefaultDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('version.setDefault.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="setDefaultDialogVisible = false">{{ $t('version.setDefault.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmSetDefault">{{ $t('version.setDefault.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 禁用版本确认弹窗 -->
    <el-dialog v-model="disableDialogVisible" :show-close="false" width="560px" class="confirm-dialog">
      <template #header>
        <div class="confirm-header">
          <el-icon :size="36" color="#409eff" class="confirm-icon-bell"><Bell /></el-icon>
          <span class="confirm-title">{{ $t('version.disable.title', { alias: currentRow?.version_alias }) }}</span>
          <button class="close-btn" @click="disableDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('version.disable.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="disableDialogVisible = false">{{ $t('version.disable.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmDisable">{{ $t('version.disable.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 启用版本确认弹窗 -->
    <el-dialog v-model="enableDialogVisible" :show-close="false" width="560px" class="confirm-dialog">
      <template #header>
        <div class="confirm-header">
          <el-icon :size="36" color="#409eff" class="confirm-icon-bell"><Bell /></el-icon>
          <span class="confirm-title">{{ $t('version.enable.title', { alias: currentRow?.version_alias }) }}</span>
          <button class="close-btn" @click="enableDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('version.enable.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="enableDialogVisible = false">{{ $t('version.enable.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmEnable">{{ $t('version.enable.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 删除版本确认弹窗 -->
    <el-dialog v-model="deleteDialogVisible" :show-close="false" width="560px" class="confirm-dialog">
      <template #header>
        <div class="confirm-header">
          <div class="confirm-icon icon-danger">!</div>
          <span class="confirm-title">{{ $t('version.delete.title', { alias: currentRow?.version_alias }) }}</span>
          <button class="close-btn" @click="deleteDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('version.delete.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="deleteDialogVisible = false">{{ $t('version.delete.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmDelete">{{ $t('version.delete.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import {
  getCapabilityDetail,
  getVersionPage,
  disableVersion,
  enableVersion,
  deleteVersion,
  setDefaultVersion
} from '../../../api/capability.js'
import VersionDetailDrawer from './components/VersionDetailDrawer.vue'
import Pagination from '../components/Pagination.vue'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const capabilityId = route.query.capabilityId
const capabilityName = ref('')
const capabilityDesc = ref('')
const searchAlias = ref('')
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailDrawerVisible = ref(false)
const currentVersionId = ref(null)
const setDefaultDialogVisible = ref(false)
const disableDialogVisible = ref(false)
const enableDialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const currentRow = ref(null)

onMounted(async () => {
  await loadCapabilityInfo()
  await loadData()
})

async function loadCapabilityInfo() {
  if (!capabilityId) return
  try {
    const res = await getCapabilityDetail(capabilityId)
    if (res && res.code === 200) {
      capabilityName.value = res.data.capability_name || ''
      capabilityDesc.value = res.data.description || ''
    }
  } catch (e) {}
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      page_num: pageNum.value,
      page_size: pageSize.value,
      capability_id: capabilityId
    }
    if (searchAlias.value) params.version_alias = searchAlias.value
    const res = await getVersionPage(params)
    if (res && res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function handlePageChange({ pageNum: p, pageSize: s }) {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

function formatDateTime(ts) {
  if (!ts) return '--'
  const d = new Date(ts)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

function goCreate() {
  router.push({ name: 'CapabilityVersionCreate', query: { capabilityId } })
}

function goEdit(row) {
  router.push({ name: 'CapabilityVersionEdit', query: { id: row.id } })
}

function openDetail(row) {
  currentVersionId.value = row.id
  detailDrawerVisible.value = true
}

function handleCommand(cmd, row) {
  currentRow.value = row
  if (cmd === 'setDefault') {
    if (row.version_status === 1) {
      ElMessage.warning(t('version.setDefault.disabledTip'))
      return
    }
    setDefaultDialogVisible.value = true
  } else if (cmd === 'disable') {
    disableDialogVisible.value = true
  } else if (cmd === 'enable') {
    enableDialogVisible.value = true
  } else if (cmd === 'delete') {
    deleteDialogVisible.value = true
  }
}

async function confirmSetDefault() {
  setDefaultDialogVisible.value = false
  try {
    const res = await setDefaultVersion(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('设置成功')
      loadData()
    }
  } catch (e) {}
}

async function confirmDisable() {
  disableDialogVisible.value = false
  try {
    const res = await disableVersion(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('禁用成功')
      loadData()
    }
  } catch (e) {}
}

async function confirmEnable() {
  enableDialogVisible.value = false
  try {
    const res = await enableVersion(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('启用成功')
      loadData()
    }
  } catch (e) {}
}

async function confirmDelete() {
  deleteDialogVisible.value = false
  try {
    const res = await deleteVersion(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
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
  margin: 0 0 4px 0;
}
.page-subtitle {
  font-size: 13px;
  color: #909399;
  margin: 0 0 20px 0;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.table-wrap {
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  margin-bottom: 16px;
}
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
}
.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}
.dot-green { background: #67c23a; }
.status-enabled .status-dot { background: #67c23a; }
.status-enabled { color: #67c23a; }
.status-disabled .status-dot { background: #909399; }
.status-disabled { color: #909399; }
.default-yes {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #67c23a;
  font-size: 13px;
}
.default-no {
  color: #909399;
  font-size: 13px;
}
.action-btns {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
}
.more-btn {
  color: #909399;
  cursor: pointer;
  font-size: 16px;
  padding: 0 4px;
  user-select: none;
}
.more-btn:hover { color: #409eff; }
.pagination-area {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
  margin-bottom: 32px;
}
.confirm-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 0 0 0;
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
.icon-danger { background: #f56c6c; }
.confirm-icon-bell { flex-shrink: 0; }
.confirm-title {
  font-size: 18px;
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
  font-size: 15px;
  color: #909399;
  line-height: 1.6;
  padding: 8px 0;
}
.confirm-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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
