/**
 * WebSocket 客户端工具类
 */
class WebSocketClient {
  constructor() {
    this.ws = null
    this.url = null
    this.reconnectInterval = 3000
    this.reconnectTimer = null
    this.heartbeatInterval = 30000
    this.heartbeatTimer = null
    this.listeners = new Map()
  }

  // 连接 WebSocket
  connect(url) {
    this.url = url
    
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      console.log('WebSocket 已连接')
      return
    }

    try {
      this.ws = new WebSocket(url)
      
      this.ws.onopen = () => {
        console.log('WebSocket 连接成功')
        this.startHeartbeat()
        this.emit('open')
      }

      this.ws.onmessage = (event) => {
        try {
          const message = JSON.parse(event.data)
          console.log('收到 WebSocket 消息:', message)
          this.emit('message', message)
        } catch (e) {
          console.error('解析 WebSocket 消息失败:', e)
        }
      }

      this.ws.onclose = () => {
        console.log('WebSocket 连接关闭')
        this.stopHeartbeat()
        this.emit('close')
        this.reconnect()
      }

      this.ws.onerror = (error) => {
        console.error('WebSocket 错误:', error)
        this.emit('error', error)
      }
    } catch (e) {
      console.error('创建 WebSocket 连接失败:', e)
    }
  }

  // 发送消息
  send(message) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(message))
    } else {
      console.warn('WebSocket 未连接，无法发送消息')
    }
  }

  // 发送查询消息
  sendQuery(params) {
    this.send({
      type: 'QUERY',
      messageId: this.generateMessageId(),
      content: params
    })
  }

  // 发送推荐消息
  sendRecommend(params) {
    this.send({
      type: 'RECOMMEND',
      messageId: this.generateMessageId(),
      content: params
    })
  }

  // 发送实时校验消息
  sendCheckReal(filingData) {
    this.send({
      type: 'CHECK_REAL',
      messageId: this.generateMessageId(),
      content: filingData
    })
  }

  // 发送批量校验消息
  sendCheckAll(ids) {
    this.send({
      type: 'CHECK_ALL',
      messageId: this.generateMessageId(),
      content: { ids }
    })
  }

  // 发送心跳
  sendPing() {
    this.send({
      type: 'PING',
      messageId: this.generateMessageId(),
      content: 'ping'
    })
  }

  // 重连
  reconnect() {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
    }
    this.reconnectTimer = setTimeout(() => {
      console.log('尝试重新连接 WebSocket...')
      this.connect(this.url)
    }, this.reconnectInterval)
  }

  // 开始心跳
  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      this.sendPing()
    }, this.heartbeatInterval)
  }

  // 停止心跳
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  // 添加事件监听
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  // 移除事件监听
  off(event, callback) {
    if (this.listeners.has(event)) {
      const callbacks = this.listeners.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    }
  }

  // 触发事件
  emit(event, data) {
    if (this.listeners.has(event)) {
      this.listeners.get(event).forEach(callback => {
        try {
          callback(data)
        } catch (e) {
          console.error('触发事件回调失败:', e)
        }
      })
    }
  }

  // 关闭连接
  close() {
    this.stopHeartbeat()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
    }
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
  }

  // 生成消息 ID
  generateMessageId() {
    return 'msg_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
  }

  // 获取连接状态
  getReadyState() {
    return this.ws ? this.ws.readyState : WebSocket.CLOSED
  }

  // 是否已连接
  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }
}

// 创建单例
const wsClient = new WebSocketClient()

export default wsClient
