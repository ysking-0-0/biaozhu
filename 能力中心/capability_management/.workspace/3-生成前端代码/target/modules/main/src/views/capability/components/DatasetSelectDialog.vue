
<template>
  <el-dialog
    v-model="visible"
    :title="$t('datasetSelect.title')"
    width="90%"
    style="max-width: 1100px;"
    :close-on-click-modal="false"
    class="dataset-select-dialog"
    @close="handleCancel"
  >
    <!-- 提示条 -->
    <div class="tip-bar">
      <el-icon color="#409eff"><InfoFilled /></el-icon>
      <span>{{ $t('datasetSelect.tip') }}</span>
    </div>

    <!-- 搜索与操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchName"
          :placeholder="$t('datasetSelect.searchPlaceholder')"
          clearable
          style="width: 200px;"
          @input="handleSearch"
        >
          <template #prefix>
            <img src="@backend_layout/assets/search-icon.png" style="width:14px;height:14px;" alt="search" />
          </template>
        </el-input>
        <el-select v-model="sortOrder" style="width: 180px;" @change="handleSearch">
          <el-option :label="$t('datasetSelect.sortDesc')" value="desc" />
          <el-option :label="$t('datasetSelect.sortAsc')" value="asc" />
        </el-select>
      </div>
      <el-button type="primary">+ {{ $t('datasetSelect.createBtn') }}</el-button>
    </div>

    <!-- 卡片网格 -->
    <div v-if="loading" class="card-loading">
      <el-skeleton :rows="3" animated />
    </div>
    <div v-else class="card-grid">
      <div
        v-for="item in datasetList"
        :key="item.id"
        class="dataset-card"
        :class="{ selected: selectedId === item.id }"
        @click="selectDataset(item)"
      >
        <div class="card-img-wrap">
          <img :src="item.cover_file_url || 'https://picsum.photos/id/1015/400/220'" :alt="item.dataset_name" class="card-img" />
          <input
            type="radio"
            :checked="selectedId === item.id"
            class="card-radio"
            @click.stop="selectDataset(item)"
          />
        </div>
        <div class="card-body">
          <p class="card-id">ID: {{ item.id }}</p>
          <p class="card-name">{{ item.dataset_name }}</p>
          <div class="card-meta">
            <img src="@backend_layout/assets/user-icon.png" style="width:12px;height:12px;" alt="user" />
            <span>{{ item.creator_name }}</span>
          </div>
          <div class="card-stats">
            <span class="card-stat">
              <img src="@backend_layout/assets/folder-icon.png" style="width:12px;height:12px;" alt="folder" />
              {{ item.file_count }}
            </span>
            <span class="card-stat">
              <img src="@backend_layout/assets/file-icon.png" style="width:12px;height:12px;" alt="file" />
              {{ formatSize(item.file_size) }}
            </span>
          </div>
          <p class="card-time">{{ formatTime(item.created_time) }}</p>
        </div>
      </div>
    </div>

    <!-- 底部分页与确认 -->
    <template #footer>
      <div class="dialog-footer">
        <div class="footer-pagination">
          <button class="page-btn" :disabled="pageNum <= 1" @click="goPrev">‹</button>
          <template v-for="p in displayPages" :key="p">
            <span v-if="p === '...'" class="page-ellipsis">...</span>
            <button v-else class="page-btn" :class="{ active: p === pageNum }" @click="goPage(p)">{{ p }}</button>
          </template>
          <button class="page-btn" :disabled="pageNum >= totalPages" @click="goNext">›</button>
        </div>
        <el-button type="primary" @click="handleConfirm">{{ $t('datasetSelect.confirmBtn') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { InfoFilled } from '@element-plus/icons-vue'
import { getDatasetPage } from '../../../api/capability.js'

const props = defineProps({
  modelValue: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue', 'confirm'])

const visible = ref(props.modelValue)
watch(() => props.modelValue, val => { visible.value = val })
watch(visible, val => { emit('update:modelValue', val) })

const searchName = ref('')
const sortOrder = ref('desc')
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)
const datasetList = ref([])
const selectedId = ref(null)
const selectedItem = ref(null)
const loading = ref(false)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

const displayPages = computed(() => {
  const t = totalPages.value
  const cur = pageNum.value
  if (t <= 7) return Array.from({ length: t }, (_, i) => i + 1)
  const pages = []
  if (cur <= 4) {
    for (let i = 1; i <= 5; i++) pages.push(i)
    pages.push('...')
    pages.push(t)
  } else if (cur >= t - 3) {
    pages.push(1)
    pages.push('...')
    for (let i = t - 4; i <= t; i++) pages.push(i)
  } else {
    pages.push(1)
    pages.push('...')
    for (let i = cur - 1; i <= cur + 1; i++) pages.push(i)
    pages.push('...')
    pages.push(t)
  }
  return pages
})

watch(visible, val => {
  if (val) {
    pageNum.value = 1
    selectedId.value = null
    selectedItem.value = null
    loadData()
  }
})

async function loadData() {
  loading.value = true
  try {
    const res = await getDatasetPage({
      page_num: pageNum.value,
      page_size: pageSize.value,
      dataset_name: searchName.value,
      sort_order: sortOrder.value
    })
    if (res && res.code === 200) {
      datasetList.value = res.data.records || []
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

function selectDataset(item) {
  selectedId.value = item.id
  selectedItem.value = item
}

function goPage(p) {
  pageNum.value = p
  loadData()
}
function goPrev() { if (pageNum.value > 1) { pageNum.value--; loadData() } }
function goNext() { if (pageNum.value < totalPages.value) { pageNum.value++; loadData() } }

function handleConfirm() {
  if (selectedItem.value) {
    emit('confirm', { id: selectedItem.value.id, dataset_name: selectedItem.value.dataset_name })
  }
  visible.value = false
}

function handleCancel() {
  visible.value = false
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  if (bytes >= 1024 * 1024) return (bytes / 1024 / 1024).toFixed(2) + ' MB'
  if (bytes >= 1024) return (bytes / 1024).toFixed(2) + ' KB'
  return bytes + ' B'
}

function formatTime(ts) {
  if (!ts) return '--'
  const now = Date.now()
  const diff = Math.floor((now - ts) / 1000)
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  const days = Math.floor(diff / 86400)
  if (days <= 7) return days + '天前'
  const d = new Date(ts)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
</script>

<style scoped>
.tip-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #ecf5ff;
  color: #409eff;
  font-size: 13px;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 16px;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.toolbar-left {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  max-height: 480px;
  overflow-y: auto;
  padding-bottom: 8px;
}
.card-loading {
  padding: 16px;
}
.dataset-card {
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.2s;
}
.dataset-card:hover {
  border-color: #409eff;
}
.dataset-card.selected {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}
.card-img-wrap {
  position: relative;
}
.card-img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  display: block;
}
.card-radio {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 16px;
  height: 16px;
  cursor: pointer;
}
.card-body {
  padding: 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.card-id {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}
.card-name {
  font-size: 13px;
  color: #303133;
  margin: 0;
}
.card-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}
.card-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}
.card-stat {
  display: flex;
  align-items: center;
  gap: 3px;
}
.card-time {
  font-size: 12px;
  color: #909399;
  margin: 0;
}
.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}
.footer-pagination {
  display: flex;
  align-items: center;
  gap: 4px;
}
.page-btn {
  min-width: 28px;
  height: 28px;
  padding: 0 6px;
  border: 1px solid #dcdfe6;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  color: #606266;
}
.page-btn:hover:not(:disabled) { color: #409eff; border-color: #409eff; }
.page-btn.active { background: #ecf5ff; color: #409eff; border-color: #409eff; font-weight: 600; }
.page-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.page-ellipsis { color: #606266; padding: 0 4px; }
</style>
