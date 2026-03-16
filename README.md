# 资费备案助手 (Tariff Filing Assistant)

资费备案助手是一个全栈应用，用于管理电信资费备案流程，提供智能推荐、实时校验和 WebSocket 双向通信功能。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.4
- Spring WebSocket
- MyBatis-Plus 3.5.5
- MySQL 8.0
- Redis
- Maven

### 前端
- Vue 3.4
- Vite 5
- Element Plus 2.6
- Pinia
- Vue Router
- Axios

## 项目结构

```
prc_signreport_project/
├── backend/                    # 后端项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/prc/signreport/
│       │   ├── SignReportApplication.java    # 主启动类
│       │   ├── config/                       # 配置类
│       │   │   ├── WebSocketConfig.java
│       │   │   └── RedisConfig.java
│       │   ├── handler/                      # WebSocket 处理器
│       │   │   └── WebSocketHandler.java
│       │   ├── model/                        # 消息模型
│       │   │   ├── Message.java
│       │   │   ├── MessageType.java
│       │   │   └── ValidationResult.java
│       │   ├── entity/                       # 实体类
│       │   │   └── TariffFiling.java
│       │   ├── mapper/                       # MyBatis Mapper
│       │   │   └── TariffFilingMapper.java
│       │   ├── service/                      # 服务层
│       │   │   ├── TariffFilingService.java
│       │   │   └── impl/
│       │   │       └── TariffFilingServiceImpl.java
│       │   ├── controller/                   # 控制器
│       │   │   └── FilingController.java
│       │   └── util/                         # 工具类
│       │       └── ValidationUtil.java
│       └── resources/
│           ├── application.yml               # 应用配置
│           └── schema.sql                    # 数据库脚本
└── frontend/                   # 前端项目
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.js
        ├── App.vue
        ├── api/                # API 接口
        ├── components/         # 组件
        │   └── LingxiAssistant.vue
        ├── router/             # 路由
        ├── store/              # Pinia 状态管理
        ├── utils/              # 工具类
        │   └── websocket.js
        └── views/              # 页面视图
            ├── Home.vue
            ├── FilingList.vue
            ├── FilingForm.vue
            └── FilingDetail.vue
```

## 快速开始

### 1. 数据库初始化

```bash
# 连接到 MySQL
mysql -h 106.54.7.205 -P 3306 -u prcreport -p

# 执行初始化脚本
source /path/to/backend/src/main/resources/schema.sql
```

### 2. 启动后端

```bash
cd backend

# 使用 Maven 启动
mvn spring-boot:run

# 或者打包后运行
mvn clean package -DskipTests
java -jar target/signreport-1.0.0.jar
```

后端服务将在 http://localhost:8080 启动

### 3. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 开发模式
npm run dev

# 生产构建
npm run build
```

前端服务将在 http://localhost:3000 启动

## 核心功能

### 1. WebSocket 双向通信

支持以下消息类型：
- `QUERY` - 查询备案信息
- `RECOMMEND` - 获取智能推荐
- `CHECK_REAL` - 实时校验
- `CHECK_ALL` - 批量校验
- `NOTICE` - 系统通知
- `PING/PONG` - 心跳检测

### 2. 备案参数填写引导

- 根据资费类型提供不同的填写指引
- 必填字段提示
- 价格规范提示
- 业务规则建议

### 3. 智能推荐回显

- 基于关键词搜索相似资费
- Redis 缓存推荐结果
- 一键填充推荐内容

### 4. 智能稽核校验

- 实时校验：填写过程中即时校验
- 批量校验：批量审核多个备案
- 校验详情：提供错误级别和建议

### 5. 存量模块兼容

- 支持草稿、待审核、已发布等状态
- 完整的备案生命周期管理
- 操作日志记录

## API 接口

### REST API

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/filing/{id} | 查询备案详情 |
| GET | /api/filing/page | 分页查询备案列表 |
| POST | /api/filing | 保存备案 |
| PUT | /api/filing | 更新备案 |
| DELETE | /api/filing/{id} | 删除备案 |
| POST | /api/filing/{id}/submit | 提交审核 |
| POST | /api/filing/{id}/audit/pass | 审核通过 |
| POST | /api/filing/{id}/audit/reject | 审核拒绝 |
| POST | /api/filing/{id}/publish | 发布备案 |
| POST | /api/filing/validate/realtime | 实时校验 |
| POST | /api/filing/validate/batch | 批量校验 |
| GET | /api/filing/recommend | 智能推荐 |
| GET | /api/filing/guidance | 获取填写引导 |
| GET | /api/filing/statistics | 获取统计信息 |

### WebSocket

连接地址：`ws://localhost:8080/ws/filing`

请求格式：
```json
{
  "messageId": "msg_xxx",
  "type": "QUERY",
  "content": {
    "id": 1
  }
}
```

响应格式：
```json
{
  "messageId": "msg_xxx",
  "type": "QUERY",
  "success": true,
  "content": {...},
  "timestamp": "2026-03-16 11:00:00"
}
```

## 配置说明

### 数据库配置 (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://106.54.7.205:3306/prcreport
    username: prcreport
    password: prcreport@134
  
  redis:
    host: 106.54.7.205
    port: 6379
    password: Kidsgame2026!Redis
```

### 前端代理配置 (vite.config.js)

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    },
    '/ws': {
      target: 'ws://localhost:8080',
      ws: true
    }
  }
}
```

## 开发说明

### 添加新的资费类型

1. 在 `MessageType.java` 中添加新的枚举值
2. 在 `WebSocketHandler.java` 中添加对应的处理逻辑
3. 在前端 `websocket.js` 中添加发送方法

### 自定义校验规则

在 `ValidationUtil.java` 中的 `validateFiling` 方法添加新的校验逻辑。

### 扩展推荐算法

在 `TariffFilingServiceImpl.java` 中的 `getRecommendations` 方法优化推荐逻辑。

## 常见问题

### 1. WebSocket 连接失败

- 检查后端服务是否启动
- 检查防火墙是否开放 8080 端口
- 检查 WebSocket 路径是否正确

### 2. 数据库连接失败

- 检查 MySQL 服务是否运行
- 检查数据库账号密码是否正确
- 检查数据库是否存在

### 3. Redis 连接失败

- 检查 Redis 服务是否运行
- 检查 Redis 密码是否正确
- 检查 Redis 配置中的 host 和 port

## 许可证

Copyright © 2026

## 联系方式

如有问题，请联系开发团队。
