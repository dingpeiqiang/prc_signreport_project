<template>
  <div class="filing-detail">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>备案详情</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border v-if="filing">
        <el-descriptions-item label="业务编号">{{ filing.businessCode }}</el-descriptions-item>
        <el-descriptions-item label="备案状态">
          <el-tag :type="getStatusTag(filing.filingStatus)">
            {{ getStatusLabel(filing.filingStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="资费名称">{{ filing.tariffName }}</el-descriptions-item>
        <el-descriptions-item label="资费类型">
          <el-tag :type="getTariffTypeTag(filing.tariffType)">
            {{ getTariffTypeLabel(filing.tariffType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标准资费">¥{{ filing.standardPrice }}</el-descriptions-item>
        <el-descriptions-item label="优惠资费">
          {{ filing.discountPrice ? '¥' + filing.discountPrice : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="计费单位">{{ getBillingUnitLabel(filing.billingUnit) }}</el-descriptions-item>
        <el-descriptions-item label="用户类型">{{ getUserTypeLabel(filing.userType) }}</el-descriptions-item>
        <el-descriptions-item label="生效日期">{{ filing.effectiveDate }}</el-descriptions-item>
        <el-descriptions-item label="失效日期">{{ filing.expiryDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="适用地区">{{ filing.applicableRegion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ filing.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ filing.updateTime }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ filing.creator || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核意见" :span="2">
          {{ filing.auditComment || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="业务规则" :span="2">
          {{ filing.businessRule || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ filing.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 操作按钮 -->
      <div class="action-buttons" style="margin-top: 20px">
        <el-button type="primary" @click="handleEdit" v-if="filing?.filingStatus === 0">编辑</el-button>
        <el-button type="success" @click="handleSubmit" v-if="filing?.filingStatus === 0">提交审核</el-button>
        <el-button type="success" @click="handleAuditPass" v-if="filing?.filingStatus === 1">审核通过</el-button>
        <el-button type="danger" @click="handleAuditReject" v-if="filing?.filingStatus === 1">审核拒绝</el-button>
        <el-button type="warning" @click="handlePublish" v-if="filing?.filingStatus === 2">发布</el-button>
        <el-button type="danger" @click="handleDelete">删除</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElInput } from 'element-plus'
import { useFilingStore } from '@/store/filing'

const router = useRouter()
const route = useRoute()
const filingStore = useFilingStore()

const loading = ref(false)
const filing = ref(null)

// 加载备案详情
async function loadFiling() {
  loading.value = true
  try {
    filing.value = await filingStore.fetchFilingDetail(route.params.id)
  } catch (e) {
    console.error('加载备案详情失败:', e)
  } finally {
    loading.value = false
  }
}

// 返回
function handleBack() {
  router.back()
}

// 编辑
function handleEdit() {
  router.push(`/filing/edit/${filing.value.id}`)
}

// 提交审核
async function handleSubmit() {
  try {
    await ElMessageBox.confirm('确定要提交审核吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await filingStore.submitAudit(filing.value.id)
    ElMessage.success('提交成功')
    loadFiling()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交失败:', e)
    }
  }
}

// 审核通过
async function handleAuditPass() {
  try {
    const { value } = await ElMessageBox.prompt('请输入审核意见', '审核通过', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '审核意见不能为空'
    })
    await filingStore.passAudit(filing.value.id, value)
    ElMessage.success('审核通过')
    loadFiling()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审核通过失败:', e)
    }
  }
}

// 审核拒绝
async function handleAuditReject() {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '审核拒绝', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '拒绝原因不能为空'
    })
    await filingStore.rejectAudit(filing.value.id, value)
    ElMessage.success('已拒绝')
    loadFiling()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审核拒绝失败:', e)
    }
  }
}

// 发布
async function handlePublish() {
  try {
    await ElMessageBox.confirm('确定要发布该备案吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await filingStore.publish(filing.value.id)
    ElMessage.success('发布成功')
    loadFiling()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('发布失败:', e)
    }
  }
}

// 删除
async function handleDelete() {
  try {
    await ElMessageBox.confirm('确定要删除该备案吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await filingStore.removeFiling(filing.value.id)
    ElMessage.success('删除成功')
    router.push('/')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败:', e)
    }
  }
}

// 获取标签
function getStatusLabel(status) {
  const map = { 0: '草稿', 1: '待审核', 2: '审核通过', 3: '审核拒绝', 4: '已发布' }
  return map[status] || '-'
}

function getStatusTag(status) {
  const map = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: '' }
  return map[status] || 'info'
}

function getTariffTypeLabel(type) {
  const map = { 1: '套餐', 2: '单项业务', 3: '增值业务' }
  return map[type] || '-'
}

function getTariffTypeTag(type) {
  const map = { 1: '', 2: 'success', 3: 'warning' }
  return map[type] || 'info'
}

function getBillingUnitLabel(unit) {
  const map = { 1: '元/分钟', 2: '元/条', 3: '元/MB', 4: '元/月', 5: '元/年' }
  return map[unit] || '-'
}

function getUserTypeLabel(type) {
  const map = { 1: '个人', 2: '企业', 3: '全部' }
  return map[type] || '-'
}

onMounted(() => {
  loadFiling()
})
</script>

<style scoped>
.filing-detail {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-buttons {
  text-align: center;
}
</style>
