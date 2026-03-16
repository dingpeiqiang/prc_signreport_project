package com.prc.signreport.handler;

import com.alibaba.fastjson2.JSON;
import com.prc.signreport.entity.TariffFiling;
import com.prc.signreport.model.Message;
import com.prc.signreport.model.MessageType;
import com.prc.signreport.model.ValidationResult;
import com.prc.signreport.service.TariffFilingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket 消息处理器
 * WebSocket Message Handler
 */
@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketHandler.class);

    @Autowired
    private TariffFilingService filingService;

    /**
     * 存储所有活跃的 WebSocket 会话
     */
    private static final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    /**
     * 会话连接建立时调用
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String sessionId = session.getId();
        sessions.put(sessionId, session);
        logger.info("WebSocket 连接建立，会话 ID: {}, 当前连接数：{}", sessionId, sessions.size());

        // 发送欢迎消息
        Message welcomeMsg = Message.builder()
                .messageId(UUID.randomUUID().toString())
                .type(MessageType.NOTICE)
                .timestamp(LocalDateTime.now())
                .content("欢迎使用资费备案助手！")
                .success(true)
                .build();
        sendMessage(session, welcomeMsg);
    }

    /**
     * 接收客户端消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        logger.info("收到 WebSocket 消息：{}", payload);

        try {
            // 解析消息
            Map<String, Object> msgMap = JSON.parseObject(payload, Map.class);
            String typeCode = (String) msgMap.get("type");
            Object contentObj = msgMap.get("content");
            String messageId = (String) msgMap.get("messageId");

            MessageType type = MessageType.fromCode(typeCode);

            // 处理不同类型的消息
            Message response;
            switch (type) {
                case PING:
                    response = Message.pong();
                    break;
                case QUERY:
                    response = handleQuery(session, contentObj, messageId);
                    break;
                case RECOMMEND:
                    response = handleRecommend(session, contentObj, messageId);
                    break;
                case CHECK_REAL:
                    response = handleCheckReal(session, contentObj, messageId);
                    break;
                case CHECK_ALL:
                    response = handleCheckAll(session, contentObj, messageId);
                    break;
                default:
                    response = Message.error(type, "不支持的消息类型：" + typeCode);
            }

            // 发送响应
            sendMessage(session, response);

        } catch (Exception e) {
            logger.error("处理 WebSocket 消息失败", e);
            Message errorMsg = Message.error(MessageType.NOTICE, "消息处理失败：" + e.getMessage());
            sendMessage(session, errorMsg);
        }
    }

    /**
     * 处理查询消息
     */
    private Message handleQuery(WebSocketSession session, Object content, String messageId) {
        try {
            Map<String, Object> queryData = (Map<String, Object>) content;
            String businessCode = (String) queryData.get("businessCode");
            Long id = null;
            if (queryData.get("id") != null) {
                id = Long.valueOf(queryData.get("id").toString());
            }

            TariffFiling filing;
            if (id != null) {
                filing = filingService.getById(id);
            } else if (businessCode != null) {
                filing = filingService.getByBusinessCode(businessCode);
            } else {
                return Message.error(MessageType.QUERY, "缺少查询参数");
            }

            if (filing != null) {
                return Message.success(MessageType.QUERY, filing);
            } else {
                return Message.error(MessageType.QUERY, "未找到相关备案信息");
            }
        } catch (Exception e) {
            logger.error("处理查询消息失败", e);
            return Message.error(MessageType.QUERY, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 处理推荐消息
     */
    private Message handleRecommend(WebSocketSession session, Object content, String messageId) {
        try {
            Map<String, Object> recommendData = (Map<String, Object>) content;
            String keyword = (String) recommendData.get("keyword");
            Integer tariffType = null;
            if (recommendData.get("tariffType") != null) {
                tariffType = Integer.valueOf(recommendData.get("tariffType").toString());
            }

            List<TariffFiling> recommendations = filingService.getRecommendations(keyword);
            
            // 获取填写引导
            Map<String, Object> guidance = filingService.getFilingGuidance(tariffType);

            Map<String, Object> result = new HashMap<>();
            result.put("recommendations", recommendations);
            result.put("guidance", guidance);

            return Message.success(MessageType.RECOMMEND, result);
        } catch (Exception e) {
            logger.error("处理推荐消息失败", e);
            return Message.error(MessageType.RECOMMEND, "推荐失败：" + e.getMessage());
        }
    }

    /**
     * 处理实时校验消息
     */
    private Message handleCheckReal(WebSocketSession session, Object content, String messageId) {
        try {
            // 将 content 转换为 TariffFiling 对象
            String jsonStr = JSON.toJSONString(content);
            TariffFiling filing = JSON.parseObject(jsonStr, TariffFiling.class);

            ValidationResult validation = filingService.validateRealTime(filing);
            return Message.success(MessageType.CHECK_REAL, validation);
        } catch (Exception e) {
            logger.error("处理实时校验消息失败", e);
            return Message.error(MessageType.CHECK_REAL, "校验失败：" + e.getMessage());
        }
    }

    /**
     * 处理批量校验消息
     */
    private Message handleCheckAll(WebSocketSession session, Object content, String messageId) {
        try {
            Map<String, Object> checkData = (Map<String, Object>) content;
            List<Long> ids = new ArrayList<>();
            Object idsObj = checkData.get("ids");
            if (idsObj instanceof List) {
                for (Object idObj : (List<?>) idsObj) {
                    if (idObj instanceof Number) {
                        ids.add(((Number) idObj).longValue());
                    } else {
                        ids.add(Long.valueOf(idObj.toString()));
                    }
                }
            }

            Map<Long, ValidationResult> validations = filingService.validateBatch(ids);
            return Message.success(MessageType.CHECK_ALL, validations);
        } catch (Exception e) {
            logger.error("处理批量校验消息失败", e);
            return Message.error(MessageType.CHECK_ALL, "批量校验失败：" + e.getMessage());
        }
    }

    /**
     * 发送消息到客户端
     */
    private void sendMessage(WebSocketSession session, Message message) throws IOException {
        if (session != null && session.isOpen()) {
            String jsonStr = JSON.toJSONString(message);
            session.sendMessage(new TextMessage(jsonStr));
            logger.debug("发送 WebSocket 消息：{}", jsonStr);
        }
    }

    /**
     * 广播消息到所有客户端
     */
    public void broadcast(Message message) {
        String jsonStr = JSON.toJSONString(message);
        TextMessage textMessage = new TextMessage(jsonStr);
        
        for (WebSocketSession session : sessions.values()) {
            if (session != null && session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    logger.error("广播消息失败", e);
                }
            }
        }
        logger.info("广播消息到 {} 个客户端", sessions.size());
    }

    /**
     * 发送通知
     */
    public void sendNotice(String content) {
        Message notice = Message.builder()
                .messageId(UUID.randomUUID().toString())
                .type(MessageType.NOTICE)
                .timestamp(LocalDateTime.now())
                .content(content)
                .success(true)
                .build();
        broadcast(notice);
    }

    /**
     * 会话关闭时调用
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String sessionId = session.getId();
        sessions.remove(sessionId);
        logger.info("WebSocket 连接关闭，会话 ID: {}, 当前连接数：{}", sessionId, sessions.size());
    }

    /**
     * 传输错误时调用
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        logger.error("WebSocket 传输错误，会话 ID: {}", session.getId(), exception);
    }
}
