<template>
  <div class="filing-form">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑备案' : '新建备案' }}</span>
          <el-button @click="handleBack">返回</el-button>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        status-icon
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资费名称" prop="tariffName">
              <el-input v-model="form.tariffName" placeholder="请输入资费名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="资费类型" prop="tariffType">
              <el-select v-model="form.tariffType" placeholder="请选择资费类型" @change="handleTariffTypeChange">
                <el-option label="套餐" :value="1" />
                <el-option label="单项业务" :value="2" />
                <el-option label="增值业务" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="标准资费 (元)" prop="standardPrice">
              <el-input-number v-model="form.standardPrice" :min="0" :precision="2" :step="0.01" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优惠资费 (元)" prop="discountPrice">
              <el-input-number v-model="form.discountPrice" :min="0" :precision="2" :step="0.01" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="计费单位" prop="billingUnit">
              <el-select v-model="form.billingUnit" placeholder="请选择计费单位">
                <el-option label="元/分钟" :value="1" />
                <el-option label="元/条" :value="2" />
                <el-option label="元/MB" :value="3" />
                <el-option label="元/月" :value="4" />
                <el-option label="元/年" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户类型" prop="userType">
              <el-select v-model="form.userType" placeholder="请选择用户类型">
                <el-option label="个人" :value="1" />
                <el-option label="企业" :value="2" />
                <el-option label="全部" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生效日期" prop="effectiveDate">
              <el-date-picker
                v-model="form.effectiveDate"
                type="datetime"
                placeholder="选择生效日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失效日期" prop="expiryDate">
              <el-date-picker
                v-model="form.expiryDate"
                type="datetime"
                placeholder="选择失效日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="适用地区" prop="applicableRegion">
              <el-input v-model="form.applicableRegion" placeholder="请输入适用地区，如：全国" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="业务规则" prop="businessRule">
              <el-input
                v-model="form.businessRule"
                type="textarea"
                :rows="4"
                placeholder="请详细描述业务规则、计费方式、使用限制等"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                :rows="2"
                placeholder="备注信息（选填）"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 校验结果展示 -->
        <el-row :gutter="20" v-if="validationResult">
          <el-col :span="24">
            <el-alert
              :title="validationResult.passed ? '校验通过' : '校验未通过'"
              :type="validationResult.passed ? 'success' : 'error'"
              :closable="false"
              show-icon
            >
              <template #default>
                <div>{{ validationResult.message }}</div>
                <div v-if="validationResult.details && validationResult.details.length > 0" style="margin-top: 10px">
                  <div v-for="(detail, index) in validationResult.details" :key="index" style="margin: 5px 0">
                    <el-tag :type="detail.level === 'ERROR' ? 'danger' : 'warning'" size="small">
                      {{ detail.field }}: {{ detail.message }}
                    </el-tag>
                    <span v-if="detail.suggestion" style="margin-left: 10px; color: #909399; font-size: 12px">
                      建议：{{ detail.suggestion }}
                    </span>
                  </div>
                </div>
              </template>
            </el-alert>
          </el-col>
        </el-row>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '创建备案' }}
          </el-button>
          <el-button @click="handleValidate">智能校验</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 灵犀助手推荐面板 -->
    <el-card class="recommend-card" v-if="showRecommend">
      <template #header>
        <div class="card-header">
          <span><el-icon><Star /></el-icon> 智能推荐</span>
          <el-button link @click="showRecommend = false">关闭</el-button>
        </div>
      </template>
      <div v-loading="recommendLoading">
        <div v-if="recommendations.length > 0">
          <div class="recommend-item" v-for="item in recommendations" :key="item.id" @click="handleSelectRecommend(item)">
            <div class="recommend-title">{{ item.tariffName }}</div>
            <div class="recommend-info">
              <span>类型：{{ getTariffTypeLabel(item.tariffType) }}</span>
              <span>价格：¥{{ item.standardPrice }}</span>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无推荐" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { useFilingStore } from '@/store/filing'
import { validateRealTime, getRecommendations } from '@/api/filing'
import wsClient from '@/utils/websocket'

const router = useRouter()
const route = useRoute()
const filingStore = useFilingStore()

const formRef = ref(null)
const isEdit = computed(() => !!route.params.id)
const submitting = ref(false)
const showRecommend = ref(false)
const recommendLoading = ref(false)
const recommendations = ref([])
const validationResult = ref(null)

const form = reactive({
  id: null,
  tariffName: '',
  tariffType: null,
  standardPrice: 0,
  discountPrice: null,
  billingUnit: null,
  effectiveDate: null,
  expiryDate: null,
  userType: null,
  applicableRegion: '',
  businessRule: '',
  remark: ''
})

const rules = {
  tariffName: [{ required: true, message: '请输入资费名称', trigger: 'blur' }],
  tariffType: [{ required: true, message: '请选择资费类型', trigger: 'change' }],
  standardPrice: [{ required: true, message: '请输入标准资费', trigger: 'blur' }],
  billingUnit: [{ required: true, message: '请选择计费单位', trigger: 'change' }],
  effectiveDate: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  userType: [{ required: true, message: '请选择用户类型', trigger: 'change' }]
}

// 加载编辑数据
async function loadFiling() {
  if (isEdit.value) {
    try {
      const data = await filingStore.fetchFilingDetail(route.params.id)
      Object.assign(form, data)
    } catch (e) {
      console.error('加载备案详情失败:', e)
    }
  }
}

// 资费类型变化 - 获取推荐
function handleTariffTypeChange() {
  fetchRecommendations()
}

// 获取推荐
async function fetchRecommendations() {
  if (!form.tariffType) return
  
  recommendLoading.value = true
  showRecommend.value = true
  try {
    const res = await getRecommendations('')
    recommendations.value = res.data || []
  } catch (e) {
    console.error('获取推荐失败:', e)
  } finally {
    recommendLoading.value = false
  }
}

// 选择推荐
function handleSelectRecommend(item) {
  form.tariffName = item.tariffName + ' (副本)'
  form.tariffType = item.tariffType
  form.standardPrice = item.standardPrice
  form.discountPrice = item.discountPrice
  form.billingUnit = item.billingUnit
  form.userType = item.userType
  form.applicableRegion = item.applicableRegion
  form.businessRule = item.businessRule
  ElMessage.success('已填充推荐内容')
  showRecommend.value = false
}

// 智能校验
async function handleValidate() {
  try {
    const res = await validateRealTime(form)
    validationResult.value = res.data
    
    // 同时通过 WebSocket 发送校验请求
    if (wsClient.isConnected()) {
      wsClient.sendCheckReal(form)
    }
  } catch (e) {
    console.error('校验失败:', e)
  }
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (isEdit.value) {
      await filingStore.updateFiling(form)
      ElMessage.success('更新成功')
    } else {
      await filingStore.saveFiling(form)
      ElMessage.success('创建成功')
    }
    
    router.push('/')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交失败:', e)
    }
  } finally {
    submitting.value = false
  }
}

// 重置
function handleReset() {
  formRef.value?.resetFields()
  validationResult.value = null
}

// 返回
function handleBack() {
  router.back()
}

// 获取资费类型标签
function getTariffTypeLabel(type) {
  const map = { 1: '套餐', 2: '单项业务', 3: '增值业务' }
  return map[type] || '-'
}

onMounted(() => {
  loadFiling()
  
  // 连接 WebSocket
  wsClient.connect('ws://localhost:8080/ws/filing')
  
  // 监听 WebSocket 消息
  wsClient.on('message', (message) => {
    if (message.type === 'CHECK_REAL' && message.success) {
      validationResult.value = message.content
    }
  })
})
</script>

<style scoped>
.filing-form {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.recommend-card {
  margin-top: 20px;
  max-width: 400px;
  float: right;
}

.recommend-item {
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.recommend-item:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.recommend-title {
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.recommend-info {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}
</style>
