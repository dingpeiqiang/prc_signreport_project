package com.prc.signreport.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * WebSocket 消息协议
 * WebSocket Message Protocol
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息 ID
     */
    private String messageId;

    /**
     * 消息类型
     */
    private MessageType type;

    /**
     * 发送者
     */
    private String from;

    /**
     * 接收者
     */
    private String to;

    /**
     * 消息内容 (JSON 格式)
     */
    private Object content;

    /**
     * 时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建成功响应消息
     */
    public static Message success(MessageType type, Object content) {
        return Message.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .type(type)
                .timestamp(LocalDateTime.now())
                .content(content)
                .success(true)
                .build();
    }

    /**
     * 创建错误响应消息
     */
    public static Message error(MessageType type, String errorMessage) {
        return Message.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .type(type)
                .timestamp(LocalDateTime.now())
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * 创建心跳响应
     */
    public static Message pong() {
        return Message.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .type(MessageType.PONG)
                .timestamp(LocalDateTime.now())
                .content("pong")
                .success(true)
                .build();
    }
}
