<template>
  <div class="filing-list">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-label">备案总数</div>
            <div class="stat-value">{{ statistics.total || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-label">草稿箱</div>
            <div class="stat-value">{{ statistics.draftCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-label">待审核</div>
            <div class="stat-value" style="color: #e6a23c">{{ statistics.pendingCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-item">
            <div class="stat-label">已发布</div>
            <div class="stat-value" style="color: #67c23a">{{ statistics.publishedCount || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="资费名称">
          <el-input v-model="searchForm.tariffName" placeholder="请输入资费名称" clearable />
        </el-form-item>
        <el-form-item label="资费类型">
          <el-select v-model="searchForm.tariffType" placeholder="请选择" clearable>
            <el-option label="套餐" :value="1" />
            <el-option label="单项业务" :value="2" />
            <el-option label="增值业务" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备案状态">
          <el-select v-model="searchForm.filingStatus" placeholder="请选择" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="待审核" :value="1" />
            <el-option label="审核通过" :value="2" />
            <el-option label="审核拒绝" :value="3" />
            <el-option label="已发布" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="filingList" v-loading="loading" border stripe>
        <el-table-column prop="businessCode" label="业务编号" width="180" />
        <el-table-column prop="tariffName" label="资费名称" width="200" />
        <el-table-column prop="tariffType" label="资费类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTariffTypeTag(row.tariffType)">
              {{ getTariffTypeLabel(row.tariffType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="standardPrice" label="标准资费" width="100">
          <template #default="{ row }">
            ¥{{ row.standardPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="filingStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.filingStatus)">
              {{ getStatusLabel(row.filingStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userType" label="用户类型" width="100">
          <template #default="{ row }">
            {{ getUserTypeLabel(row.userType) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleSubmit(row)" v-if="row.filingStatus === 0">提交</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { useFilingStore } from '@/store/filing'

const router = useRouter()
const filingStore = useFilingStore()

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  tariffName: '',
  tariffType: null,
  filingStatus: null
})

const statistics = ref({})

// 获取备案列表
async function fetchList() {
  loading.value = true
  try {
    await filingStore.fetchFilingList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    total.value = filingStore.total
  } finally {
    loading.value = false
  }
}

// 获取统计信息
async function fetchStats() {
  try {
    await filingStore.fetchStatistics()
    statistics.value = filingStore.statistics
  } catch (e) {
    console.error('获取统计信息失败:', e)
  }
}

// 搜索
function handleSearch() {
  pageNum.value = 1
  fetchList()
}

// 重置
function handleReset() {
  searchForm.tariffName = ''
  searchForm.tariffType = null
  searchForm.filingStatus = null
  handleSearch()
}

// 分页大小变化
function handleSizeChange() {
  fetchList()
}

// 页码变化
function handleCurrentChange() {
  fetchList()
}

// 查看
function handleView(row) {
  router.push(`/filing/detail/${row.id}`)
}

// 编辑
function handleEdit(row) {
  router.push(`/filing/edit/${row.id}`)
}

// 提交审核
async function handleSubmit(row) {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await filingStore.submitAudit(row.id)
    ElMessage.success('提交成功')
    fetchList()
    fetchStats()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交失败:', e)
    }
  }
}

// 删除
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该备案吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await filingStore.removeFiling(row.id)
    ElMessage.success('删除成功')
    fetchList()
    fetchStats()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败:', e)
    }
  }
}

// 获取资费类型标签
function getTariffTypeLabel(type) {
  const map = { 1: '套餐', 2: '单项业务', 3: '增值业务' }
  return map[type] || '-'
}

function getTariffTypeTag(type) {
  const map = { 1: '', 2: 'success', 3: 'warning' }
  return map[type] || 'info'
}

// 获取状态标签
function getStatusLabel(status) {
  const map = { 0: '草稿', 1: '待审核', 2: '审核通过', 3: '审核拒绝', 4: '已发布' }
  return map[status] || '-'
}

function getStatusTag(status) {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: '' }
  return map[status] || 'info'
}

// 获取用户类型标签
function getUserTypeLabel(type) {
  const map = { 1: '个人', 2: '企业', 3: '全部' }
  return map[type] || '-'
}

onMounted(() => {
  fetchList()
  fetchStats()
})
</script>

<style scoped>
.filing-list {
  padding: 0;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-item {
  padding: 10px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  min-height: 500px;
}
</style>
