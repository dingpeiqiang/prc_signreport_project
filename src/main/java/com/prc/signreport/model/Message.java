package com.prc.signreport.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * WebSocket 消息协议
 * WebSocket Message Protocol
 *
 * @author PRC
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     */
    private MessageType type;

    /**
     * 消息内容（JSON 对象或字符串）
     */
    private Object content;

    /**
     * 消息 ID（用于请求 - 响应匹配）
     */
    private String messageId;

    /**
     * 会话 ID
     */
    private String sessionId;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 错误码（错误消息时使用）
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 扩展数据
     */
    private Map<String, Object> extras;

    /**
     * 创建成功响应消息
     */
    public static Message success(MessageType type, Object content, String messageId) {
        return Message.builder()
                .type(type)
                .content(content)
                .messageId(messageId)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建错误响应消息
     */
    public static Message error(String errorCode, String errorMessage, String messageId) {
        return Message.builder()
                .type(MessageType.ERROR)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .messageId(messageId)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建心跳请求
     */
    public static Message ping() {
        return Message.builder()
                .type(MessageType.PING)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建心跳响应
     */
    public static Message pong() {
        return Message.builder()
                .type(MessageType.PONG)
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
