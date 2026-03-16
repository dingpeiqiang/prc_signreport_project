import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as filingApi from '@/api/filing'

export const useFilingStore = defineStore('filing', () => {
  // 状态
  const filingList = ref([])
  const currentFiling = ref(null)
  const statistics = ref({})
  const loading = ref(false)
  const total = ref(0)

  // 计算属性
  const pendingCount = computed(() => statistics.value.pendingCount || 0)
  const publishedCount = computed(() => statistics.value.publishedCount || 0)

  // 获取备案列表
  async function fetchFilingList(params = {}) {
    loading.value = true
    try {
      const res = await filingApi.getFilingPage(params)
      filingList.value = res.data.records || []
      total.value = res.data.total || 0
    } finally {
      loading.value = false
    }
  }

  // 获取备案详情
  async function fetchFilingDetail(id) {
    loading.value = true
    try {
      const res = await filingApi.getFilingById(id)
      currentFiling.value = res.data
      return res.data
    } finally {
      loading.value = false
    }
  }

  // 保存备案
  async function saveFiling(data) {
    return await filingApi.saveFiling(data)
  }

  // 更新备案
  async function updateFiling(data) {
    return await filingApi.updateFiling(data)
  }

  // 删除备案
  async function removeFiling(id) {
    return await filingApi.deleteFiling(id)
  }

  // 提交审核
  async function submitAudit(id) {
    return await filingApi.submitForAudit(id)
  }

  // 审核通过
  async function passAudit(id, comment) {
    return await filingApi.auditPass(id, comment)
  }

  // 审核拒绝
  async function rejectAudit(id, comment) {
    return await filingApi.auditReject(id, comment)
  }

  // 发布备案
  async function publish(id) {
    return await filingApi.publishFiling(id)
  }

  // 获取统计信息
  async function fetchStatistics() {
    try {
      const res = await filingApi.getStatistics()
      statistics.value = res.data
    } catch (e) {
      console.error('获取统计信息失败:', e)
    }
  }

  // 清空当前备案
  function clearCurrentFiling() {
    currentFiling.value = null
  }

  return {
    filingList,
    currentFiling,
    statistics,
    loading,
    total,
    pendingCount,
    publishedCount,
    fetchFilingList,
    fetchFilingDetail,
    saveFiling,
    updateFiling,
    removeFiling,
    submitAudit,
    passAudit,
    rejectAudit,
    publish,
    fetchStatistics,
    clearCurrentFiling
  }
})
