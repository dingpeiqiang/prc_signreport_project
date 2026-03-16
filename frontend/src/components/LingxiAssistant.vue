<template>
  <div class="lingxi-assistant">
    <!-- 悬浮按钮 -->
    <div class="float-button" @click="toggleChat" v-show="!chatVisible">
      <el-icon :size="24"><ChatDotRound /></el-icon>
      <span>灵犀助手</span>
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" />
    </div>

    <!-- 聊天窗口 -->
    <el-card class="chat-window" v-show="chatVisible">
      <template #header>
        <div class="chat-header">
          <div class="chat-title">
            <el-icon><ChatDotRound /></el-icon>
            <span>灵犀助手</span>
          </div>
          <div class="chat-actions">
            <el-button link @click="toggleChat">
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>
      </template>

      <!-- 消息列表 -->
      <div class="message-list" ref="messageListRef">
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message', msg.from === 'user' ? 'message-user' : 'message-assistant']"
        >
          <div class="message-avatar">
            <el-avatar :icon="msg.from === 'user' ? 'User' : 'Service'" :size="36" />
          </div>
          <div class="message-content">
            <div class="message-bubble">
              {{ msg.content }}
            </div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>

        <!-- 加载提示 -->
        <div v-if="loading" class="message message-assistant">
          <div class="message-avatar">
            <el-avatar icon="Service" :size="36" />
          </div>
          <div class="message-content">
            <div class="message-bubble loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>思考中...</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入框 -->
      <div class="input-area">
        <el-input
          v-model="inputMessage"
          placeholder="输入问题，如：帮我推荐一个套餐资费"
          @keyup.enter="sendMessage"
          :disabled="loading"
        >
          <template #append>
            <el-button @click="sendMessage" :loading="loading">
              <el-icon><Promotion /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 快捷问题 -->
      <div class="quick-questions">
        <el-tag
          v-for="(q, index) in quickQuestions"
          :key="index"
          size="small"
          effect="plain"
          class="quick-tag"
          @click="sendQuickQuestion(q)"
        >
          {{ q }}
        </el-tag>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ChatDotRound, Close, Loading, Promotion, User, Service } from '@element-plus/icons-vue'
import wsClient from '@/utils/websocket'
import { getRecommendations, getFilingGuidance } from '@/api/filing'

const chatVisible = ref(false)
const loading = ref(false)
const inputMessage = ref('')
const unreadCount = ref(0)
const messageListRef = ref(null)

const messages = reactive([
  {
    from: 'assistant',
    content: '您好！我是灵犀助手，可以帮您：\n1. 智能推荐资费方案\n2. 填写引导和校验\n3. 查询备案信息\n请问有什么可以帮您？',
    time: getCurrentTime()
  }
])

const quickQuestions = [
  '推荐一个套餐资费',
  '如何填写备案',
  '资费校验规则',
  '查询待审核备案'
]

// 获取当前时间
function getCurrentTime() {
  const now = new Date()
  return now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// 切换聊天窗口
function toggleChat() {
  chatVisible.value = !chatVisible.value
  if (chatVisible.value) {
    unreadCount.value = 0
    nextTick(() => {
      scrollToBottom()
    })
  }
}

// 滚动到底部
function scrollToBottom() {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

// 发送消息
async function sendMessage() {
  const content = inputMessage.value.trim()
  if (!content || loading.value) return

  // 添加用户消息
  messages.push({
    from: 'user',
    content,
    time: getCurrentTime()
  })
  inputMessage.value = ''
  loading.value = true
  scrollToBottom()

  try {
    // 通过 WebSocket 发送查询
    if (wsClient.isConnected()) {
      wsClient.sendQuery({ keyword: content })
    }

    // 模拟 AI 回复（实际应该调用后端 AI 接口）
    await handleAIResponse(content)
  } catch (e) {
    console.error('发送消息失败:', e)
    messages.push({
      from: 'assistant',
      content: '抱歉，处理您的请求时出错，请稍后再试。',
      time: getCurrentTime()
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

// 处理 AI 回复
async function handleAIResponse(content) {
  // 简单关键词匹配回复
  let reply = ''
  
  if (content.includes('推荐') || content.includes('套餐')) {
    // 获取推荐
    try {
      const res = await getRecommendations('套餐')
      const items = res.data || []
      if (items.length > 0) {
        reply = `为您推荐以下资费方案：\n\n`
        items.slice(0, 3).forEach((item, i) => {
          reply += `${i + 1}. ${item.tariffName}\n`
          reply += `   类型：${getTariffTypeLabel(item.tariffType)}\n`
          reply += `   价格：¥${item.standardPrice}\n\n`
        })
        reply += `您可以在备案列表查看更多信息，或点击"新建备案"创建类似资费。`
      } else {
        reply = '暂未找到相关推荐，您可以尝试其他关键词或手动创建备案。'
      }
    } catch (e) {
      reply = '获取推荐失败，请稍后再试。'
    }
  } else if (content.includes('填写') || content.includes('引导')) {
    // 获取填写引导
    try {
      const res = await getFilingGuidance()
      const guidance = res.data || {}
      reply = '备案填写指南：\n\n'
      reply += '【必填字段】\n'
      if (guidance.requiredFields) {
        guidance.requiredFields.forEach(field => {
          reply += `- ${getFieldLabel(field)}\n`
        })
      }
      reply += '\n【注意事项】\n'
      if (guidance.priceTips) {
        guidance.priceTips.forEach(tip => {
          reply += `- ${tip}\n`
        })
      }
    } catch (e) {
      reply = '获取填写引导失败，请稍后再试。'
    }
  } else if (content.includes('校验') || content.includes('规则')) {
    reply = '资费校验规则：\n\n' +
      '1. 资费名称不能为空，建议控制在 50 个字符以内\n' +
      '2. 标准资费必须大于 0\n' +
      '3. 优惠资费不得高于标准资费\n' +
      '4. 生效日期必须早于失效日期\n' +
      '5. 必须选择资费类型、计费单位和用户类型\n\n' +
      '您可以在填写表单后点击"智能校验"按钮进行实时校验。'
  } else if (content.includes('待审核') || content.includes('查询')) {
    reply = '您可以在备案列表中查看待审核的备案。\n\n' +
      '操作步骤：\n' +
      '1. 点击顶部导航栏的"备案列表"\n' +
      '2. 在搜索栏中选择状态为"待审核"\n' +
      '3. 点击搜索即可查看所有待审核备案\n\n' +
      '待审核备案可以进行审核通过或审核拒绝操作。'
  } else {
    reply = '我理解您的问题是："' + content + '"\n\n' +
      '我可以帮您：\n' +
      '• 推荐资费方案 - 说"推荐套餐"\n' +
      '• 填写引导 - 说"如何填写备案"\n' +
      '• 校验规则 - 说"资费校验规则"\n' +
      '• 查询备案 - 说"查询待审核备案"\n\n' +
      '请选择您需要的帮助。'
  }

  messages.push({
    from: 'assistant',
    content: reply,
    time: getCurrentTime()
  })

  // 如果窗口未打开，增加未读数
  if (!chatVisible.value) {
    unreadCount.value++
  }
}

// 发送快捷问题
function sendQuickQuestion(question) {
  inputMessage.value = question
  sendMessage()
}

// 获取字段标签
function getFieldLabel(field) {
  const map = {
    tariffName: '资费名称',
    tariffType: '资费类型',
    standardPrice: '标准资费',
    billingUnit: '计费单位',
    effectiveDate: '生效日期',
    userType: '用户类型'
  }
  return map[field] || field
}

// 获取资费类型标签
function getTariffTypeLabel(type) {
  const map = { 1: '套餐', 2: '单项业务', 3: '增值业务' }
  return map[type] || '-'
}

onMounted(() => {
  // 连接 WebSocket
  wsClient.connect('ws://localhost:8080/ws/filing')
  
  // 监听 WebSocket 消息
  wsClient.on('message', (message) => {
    if (message.type === 'NOTICE' && message.success) {
      // 收到通知消息
      messages.push({
        from: 'assistant',
        content: '【系统通知】' + message.content,
        time: getCurrentTime()
      })
      if (!chatVisible.value) {
        unreadCount.value++
      }
      nextTick(() => scrollToBottom())
    }
    
    if (message.type === 'RECOMMEND' && message.success) {
      // 收到推荐消息
      const data = message.content
      if (data.recommendations && data.recommendations.length > 0) {
        let reply = '为您推荐以下资费：\n\n'
        data.recommendations.slice(0, 5).forEach((item, i) => {
          reply += `${i + 1}. ${item.tariffName} - ¥${item.standardPrice}\n`
        })
        messages.push({
          from: 'assistant',
          content: reply,
          time: getCurrentTime()
        })
        nextTick(() => scrollToBottom())
      }
    }
  })
})
</script>

<style scoped>
.lingxi-assistant {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
}

.float-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 30px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  transition: all 0.3s;
  position: relative;
}

.float-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
}

.float-button :deep(.el-badge) {
  position: absolute;
  top: -5px;
  right: -5px;
}

.chat-window {
  width: 380px;
  height: 550px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  border-radius: 12px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  font-size: 16px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  background: #f5f7fa;
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
}

.message-user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  max-width: 280px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: white;
  color: #303133;
  line-height: 1.5;
  white-space: pre-wrap;
}

.message-user .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-bubble.loading {
  display: flex;
  align-items: center;
  gap: 8px;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  text-align: right;
}

.message-user .message-time {
  text-align: left;
}

.input-area {
  padding: 15px;
  border-top: 1px solid #e4e7ed;
}

.quick-questions {
  padding: 10px 15px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  border-top: 1px solid #e4e7ed;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.quick-tag:hover {
  background: #667eea;
  color: white;
}
</style>
