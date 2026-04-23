
<template>
  <div class="page-container">
    <div class="page-main">
      <h1 class="page-title">{{ $t('capability.list.title') }}</h1>
      <p class="page-subtitle">{{ $t('capability.list.subtitle') }}</p>

      <!-- Tab + 搜索 + 新建 -->
      <div class="toolbar">
        <div class="toolbar-left">
          <!-- 搜索框 -->
          <el-input
            v-model="searchName"
            :placeholder="$t('capability.list.searchPlaceholder')"
            clearable
            style="width: 180px;"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <img src="@backend_layout/assets/search-icon.png" style="width:14px;height:14px;" alt="search" />
            </template>
          </el-input>
          <!-- 标签筛选 -->
          <div class="tag-filter">
            <el-tag
              v-for="tag in tagList"
              :key="tag.id"
              :class="['filter-tag', { active: selectedTags.includes(tag.tag_name) }]"
              @click="toggleTag(tag.tag_name)"
              size="small"
            >{{ tag.tag_name }}</el-tag>
          </div>
        </div>
        <el-button type="primary" @click="goCreate">
          + {{ $t('capability.list.createBtn') }}
        </el-button>
      </div>

      <!-- Tab 状态筛选 -->
      <div class="status-tabs">
        <span
          v-for="tab in tabs"
          :key="tab.value"
          :class="['status-tab', { active: activeTab === tab.value }]"
          @click="switchTab(tab.value)"
        >{{ tab.label }}</span>
      </div>

      <!-- 表格 -->
      <div class="table-wrap">
        <el-table
          :data="tableData"
          v-loading="loading"
          style="width: 100%;"
          row-class-name="table-row"
        >
          <el-table-column :label="$t('capability.list.colName')" min-width="180">
            <template #default="{ row }">
              <div class="col-name">{{ row.capability_name }}</div>
              <div class="col-tags">
                <template v-if="row.tag_names && row.tag_names.length > 0">
                  <el-tag
                    v-for="(tag, idx) in row.tag_names.slice(0, 2)"
                    :key="idx"
                    size="small"
                    class="row-tag"
                  >{{ tag }}</el-tag>
                  <span v-if="row.tag_names.length > 2" class="more-tags">···</span>
                </template>
                <span v-else class="col-empty">--</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colCreator')" min-width="130">
            <template #default="{ row }">
              <div>{{ row.creator_name }}</div>
              <div class="col-sub">创建时间:{{ formatDate(row.created_time) }}</div>
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colTemplateType')" min-width="120">
            <template #default="{ row }">
              {{ row.template_type_name || '--' }}
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colDefaultVersion')" min-width="130">
            <template #default="{ row }">
              <div>{{ $t('capability.list.defaultVersion', { alias: row.default_version_alias || '--' }) }}</div>
              <div class="col-sub">{{ $t('capability.list.versionCount', { count: row.version_count || 0 }) }}</div>
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colStatus')" min-width="100">
            <template #default="{ row }">
              <span :class="['status-badge', getStatusClass(row.status)]">
                <span class="status-dot"></span>
                {{ row.status_desc }}
              </span>
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colTaskCount')" min-width="110">
            <template #default="{ row }">
              <div>{{ $t('capability.list.runningCount', { count: row.running_count || 0 }) }}</div>
              <div>{{ $t('capability.list.queueCount', { count: row.queue_count || 0 }) }}</div>
            </template>
          </el-table-column>

          <el-table-column :label="$t('capability.list.colAction')" min-width="180" align="right">
            <template #default="{ row }">
              <div class="action-btns">
                <!-- 启用中显示运行 -->
                <el-button
                  v-if="row.status === 1"
                  v-permission="['capabilityRun']"
                  link
                  type="primary"
                  @click="goRun(row)"
                >{{ $t('capability.list.actionRun') }}</el-button>
                <!-- 待发布显示发布 -->
                <el-button
                  v-if="row.status === 0"
                  v-permission="['capabilityPublish']"
                  link
                  type="primary"
                  @click="handlePublish(row)"
                >{{ $t('capability.list.actionPublish') }}</el-button>
                <!-- 查看版本 -->
                <el-button
                  v-permission="['capabilityVersion']"
                  link
                  type="primary"
                  @click="goVersionList(row)"
                >{{ $t('capability.list.actionViewVersion') }}</el-button>
                <!-- 更多操作 -->
                <el-dropdown trigger="click" @command="cmd => handleCommand(cmd, row)">
                  <span class="more-btn">···</span>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="detail">{{ $t('capability.list.actionDetail') }}</el-dropdown-item>
                      <el-dropdown-item v-permission="['capabilityUpdate']" command="edit">{{ $t('capability.list.actionEdit') }}</el-dropdown-item>
                      <el-dropdown-item v-if="row.status === 1" v-permission="['capabilityUpdate']" command="disable">{{ $t('capability.list.actionDisable') }}</el-dropdown-item>
                      <el-dropdown-item v-if="row.status === 2" command="enable">{{ $t('capability.list.actionEnable') }}</el-dropdown-item>
                      <el-dropdown-item v-if="row.status === 0 || row.status === 2" v-permission="['capabilityDelete']" command="delete">{{ $t('capability.list.actionDelete') }}</el-dropdown-item>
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
    </div>

    <!-- 能力详情抽屉 -->
    <CapabilityDetailDrawer
      v-model="detailDrawerVisible"
      :capability-id="currentCapabilityId"
    />

    <!-- 发布提示弹窗（无启用版本） -->
    <el-dialog
      v-model="publishNoVersionVisible"
      :show-close="false"
      width="560px"
      class="confirm-dialog"
    >
      <template #header>
        <div class="confirm-header">
          <div class="confirm-icon icon-warning-blue">!</div>
          <span class="confirm-title">{{ $t('capability.publish.noVersionTitle') }}</span>
          <button class="close-btn" @click="publishNoVersionVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('capability.publish.noVersionContent') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="publishNoVersionVisible = false">{{ $t('capability.publish.confirmBtn') }}</el-button>
          <el-button type="primary" @click="goCreateVersionFromPublish">{{ $t('capability.publish.createVersionBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 禁用确认弹窗 -->
    <el-dialog
      v-model="disableDialogVisible"
      :show-close="false"
      width="560px"
      class="confirm-dialog"
    >
      <template #header>
        <div class="confirm-header">
          <el-icon :size="36" color="#409eff" class="confirm-icon-bell"><Bell /></el-icon>
          <span class="confirm-title">{{ $t('capability.disable.title') }}</span>
          <button class="close-btn" @click="disableDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('capability.disable.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="disableDialogVisible = false">{{ $t('capability.disable.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmDisable">{{ $t('capability.disable.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 启用确认弹窗 -->
    <el-dialog
      v-model="enableDialogVisible"
      :show-close="false"
      width="560px"
      class="confirm-dialog"
    >
      <template #header>
        <div class="confirm-header">
          <el-icon :size="36" color="#409eff" class="confirm-icon-bell"><Bell /></el-icon>
          <span class="confirm-title">{{ $t('capability.enable.title') }}</span>
          <button class="close-btn" @click="enableDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('capability.enable.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="enableDialogVisible = false">{{ $t('capability.enable.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmEnable">{{ $t('capability.enable.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 删除确认弹窗 -->
    <el-dialog
      v-model="deleteDialogVisible"
      :show-close="false"
      width="560px"
      class="confirm-dialog"
    >
      <template #header>
        <div class="confirm-header">
          <div class="confirm-icon icon-danger">!</div>
          <span class="confirm-title">{{ $t('capability.delete.title', { name: currentRow?.capability_name }) }}</span>
          <button class="close-btn" @click="deleteDialogVisible = false">×</button>
        </div>
      </template>
      <div class="confirm-content">{{ $t('capability.delete.content') }}</div>
      <template #footer>
        <div class="confirm-footer">
          <el-button text @click="deleteDialogVisible = false">{{ $t('capability.delete.cancelBtn') }}</el-button>
          <el-button type="primary" @click="confirmDelete">{{ $t('capability.delete.confirmBtn') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import {
  getCapabilityPage,
  publishCapability,
  disableCapability,
  enableCapability,
  deleteCapability,
  getTagList
} from '../../api/capability.js'
import CapabilityDetailDrawer from './components/CapabilityDetailDrawer.vue'
import Pagination from './components/Pagination.vue'

const router = useRouter()
const { t } = useI18n()

const tabs = computed(() => [
  { label: t('capability.list.tabAll'), value: '' },
  { label: t('capability.list.tabPending'), value: '0' },
  { label: t('capability.list.tabEnabled'), value: '1' },
  { label: t('capability.list.tabDisabled'), value: '2' }
])

const activeTab = ref('')
const searchName = ref('')
const selectedTags = ref([])
const tagList = ref([])
const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const detailDrawerVisible = ref(false)
const currentCapabilityId = ref(null)
const publishNoVersionVisible = ref(false)
const disableDialogVisible = ref(false)
const enableDialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const currentRow = ref(null)
const publishRow = ref(null)

onMounted(() => {
  loadTagList()
  loadData()
})

async function loadTagList() {
  try {
    const res = await getTagList()
    if (res && res.code === 200) {
      tagList.value = res.data || []
    }
  } catch (e) {}
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      page_num: pageNum.value,
      page_size: pageSize.value
    }
    if (searchName.value) params.capability_name = searchName.value
    if (activeTab.value !== '') params.status = Number(activeTab.value)
    const res = await getCapabilityPage(params)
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

function switchTab(val) {
  activeTab.value = val
  pageNum.value = 1
  loadData()
}

function toggleTag(tagName) {
  const idx = selectedTags.value.indexOf(tagName)
  if (idx >= 0) selectedTags.value.splice(idx, 1)
  else selectedTags.value.push(tagName)
}

function handlePageChange({ pageNum: p, pageSize: s }) {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

function getStatusClass(status) {
  if (status === 0) return 'status-pending'
  if (status === 1) return 'status-enabled'
  if (status === 2) return 'status-disabled'
  return ''
}

function formatDate(ts) {
  if (!ts) return '--'
  const d = new Date(ts)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function goCreate() {
  router.push({ name: 'CapabilityCreate' })
}

function goRun(row) {
  router.push({ name: 'CapabilityRun', query: { capabilityId: row.id } })
}

function goVersionList(row) {
  router.push({ name: 'CapabilityVersionList', query: { capabilityId: row.id } })
}

async function handlePublish(row) {
  publishRow.value = row
  try {
    const res = await publishCapability(row.id)
    if (res && res.code === 200) {
      ElMessage.success(t('capability.publish.successMsg'))
      loadData()
    } else {
      publishNoVersionVisible.value = true
    }
  } catch (e) {
    publishNoVersionVisible.value = true
  }
}

function goCreateVersionFromPublish() {
  publishNoVersionVisible.value = false
  if (publishRow.value) {
    router.push({ name: 'CapabilityVersionCreate', query: { capabilityId: publishRow.value.id } })
  }
}

function handleCommand(cmd, row) {
  currentRow.value = row
  if (cmd === 'detail') {
    currentCapabilityId.value = row.id
    detailDrawerVisible.value = true
  } else if (cmd === 'edit') {
    router.push({ name: 'CapabilityEdit', query: { id: row.id } })
  } else if (cmd === 'disable') {
    disableDialogVisible.value = true
  } else if (cmd === 'enable') {
    enableDialogVisible.value = true
  } else if (cmd === 'delete') {
    deleteDialogVisible.value = true
  }
}

async function confirmDisable() {
  disableDialogVisible.value = false
  try {
    const res = await disableCapability(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('禁用成功')
      loadData()
    }
  } catch (e) {}
}

async function confirmEnable() {
  enableDialogVisible.value = false
  try {
    const res = await enableCapability(currentRow.value.id)
    if (res && res.code === 200) {
      ElMessage.success('启用成功')
      loadData()
    }
  } catch (e) {}
}

async function confirmDelete() {
  deleteDialogVisible.value = false
  try {
    const res = await deleteCapability(currentRow.value.id)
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
.page-main {
  max-width: 100%;
}
.page-title {
  font-size: 20px;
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
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.tag-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.filter-tag {
  cursor: pointer;
  background: #ecf5ff;
  color: #409eff;
  border-color: #b3d8ff;
  transition: all 0.2s;
}
.filter-tag.active {
  background: #409eff;
  color: #fff;
  border-color: #409eff;
}
.status-tabs {
  display: flex;
  gap: 0;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 16px;
}
.status-tab {
  padding: 8px 20px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
  user-select: none;
}
.status-tab.active {
  color: #409eff;
  border-bottom-color: #409eff;
  font-weight: 500;
}
.status-tab:hover {
  color: #409eff;
}
.table-wrap {
  background: #fff;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  margin-bottom: 16px;
}
.col-name {
  font-size: 14px;
  color: #303133;
}
.col-tags {
  margin-top: 4px;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}
.row-tag {
  background: #ecf5ff;
  color: #409eff;
  border-color: #b3d8ff;
  font-size: 11px;
}
.more-tags {
  color: #909399;
  font-size: 12px;
}
.col-empty {
  color: #909399;
  font-size: 13px;
}
.col-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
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
.status-pending .status-dot { background: #e6a23c; }
.status-pending { color: #e6a23c; }
.status-enabled .status-dot { background: #67c23a; }
.status-enabled { color: #67c23a; }
.status-disabled .status-dot { background: #909399; }
.status-disabled { color: #909399; }
.action-btns {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  flex-wrap: wrap;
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
/* 弹窗样式 */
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
.icon-warning-blue { background: #409eff; }
.confirm-icon-bell {
  flex-shrink: 0;
}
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
