
<template>
  <div class="pagination-wrapper">
    <span class="pagination-info">{{ $t('common.total', { total: total }) }}</span>
    <span class="pagination-info">{{ $t('common.totalPages', { pages: totalPages }) }}</span>
    <button class="page-btn" :disabled="currentPage <= 1" @click="goFirst">{{ $t('common.firstPage') }}</button>
    <button class="page-btn" :disabled="currentPage <= 1" @click="goPrev">{{ $t('common.prevPage') }}</button>
    <template v-for="p in displayPages" :key="p">
      <span v-if="p === '...'" class="page-ellipsis">...</span>
      <button
        v-else
        class="page-btn"
        :class="{ active: p === currentPage }"
        @click="goPage(p)"
      >{{ p }}</button>
    </template>
    <button class="page-btn" :disabled="currentPage >= totalPages" @click="goNext">{{ $t('common.nextPage') }}</button>
    <button class="page-btn" :disabled="currentPage >= totalPages" @click="goLast">{{ $t('common.lastPage') }}</button>
    <span class="pagination-info">{{ $t('common.jumpTo') }}</span>
    <input
      v-model.number="jumpInput"
      class="page-input"
      type="number"
      min="1"
      :max="totalPages"
      @keyup.enter="doJump"
    />
    <span class="pagination-info">{{ $t('common.page') }}</span>
    <button class="page-btn confirm-btn" @click="doJump">{{ $t('common.confirm') }}</button>
    <span class="pagination-info">{{ $t('common.pageSize') }}</span>
    <input
      v-model.number="pageSizeInput"
      class="page-input"
      type="number"
      min="1"
      @keyup.enter="doChangePageSize"
    />
    <span class="pagination-info">{{ $t('common.pageSizeUnit') }}</span>
    <button class="page-btn confirm-btn" @click="doChangePageSize">{{ $t('common.confirm') }}</button>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 }
})

const emit = defineEmits(['update:pageNum', 'update:pageSize', 'change'])

const currentPage = ref(props.pageNum)
const jumpInput = ref(props.pageNum)
const pageSizeInput = ref(props.pageSize)

const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.pageSize)))

watch(() => props.pageNum, val => {
  currentPage.value = val
  jumpInput.value = val
})
watch(() => props.pageSize, val => {
  pageSizeInput.value = val
})

const displayPages = computed(() => {
  const total = totalPages.value
  const cur = currentPage.value
  if (total <= 7) return Array.from({ length: total }, (_, i) => i + 1)
  const pages = []
  if (cur <= 4) {
    for (let i = 1; i <= 5; i++) pages.push(i)
    pages.push('...')
    pages.push(total)
  } else if (cur >= total - 3) {
    pages.push(1)
    pages.push('...')
    for (let i = total - 4; i <= total; i++) pages.push(i)
  } else {
    pages.push(1)
    pages.push('...')
    for (let i = cur - 1; i <= cur + 1; i++) pages.push(i)
    pages.push('...')
    pages.push(total)
  }
  return pages
})

function goPage(p) {
  if (typeof p !== 'number') return
  currentPage.value = p
  jumpInput.value = p
  emit('update:pageNum', p)
  emit('change', { pageNum: p, pageSize: props.pageSize })
}

function goFirst() { goPage(1) }
function goLast() { goPage(totalPages.value) }
function goPrev() { if (currentPage.value > 1) goPage(currentPage.value - 1) }
function goNext() { if (currentPage.value < totalPages.value) goPage(currentPage.value + 1) }

function doJump() {
  let p = jumpInput.value
  if (!p || isNaN(p)) p = 1
  if (p < 1) p = 1
  if (p > totalPages.value) p = totalPages.value
  goPage(p)
}

function doChangePageSize() {
  let s = pageSizeInput.value
  if (!s || isNaN(s) || s < 1) s = 10
  emit('update:pageSize', s)
  emit('change', { pageNum: 1, pageSize: s })
  currentPage.value = 1
  jumpInput.value = 1
}
</script>

<style scoped>
.pagination-wrapper {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  justify-content: flex-end;
  font-size: 13px;
  color: #606266;
}
.pagination-info {
  color: #606266;
  font-size: 13px;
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
  transition: all 0.2s;
}
.page-btn:hover:not(:disabled) {
  color: #409eff;
  border-color: #409eff;
}
.page-btn.active {
  background: #ecf5ff;
  color: #409eff;
  border-color: #409eff;
  font-weight: 600;
}
.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.page-ellipsis {
  color: #606266;
  padding: 0 4px;
}
.page-input {
  width: 48px;
  height: 28px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  font-size: 13px;
  outline: none;
  padding: 0 4px;
}
.page-input:focus {
  border-color: #409eff;
}
.confirm-btn {
  background: #fff;
  color: #409eff;
  border-color: #409eff;
}
</style>
