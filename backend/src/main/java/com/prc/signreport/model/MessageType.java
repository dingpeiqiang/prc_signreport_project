package com.prc.signreport.model;

/**
 * WebSocket 消息类型枚举
 * WebSocket Message Type Enum
 */
public enum MessageType {
    /**
     * 查询消息
     */
    QUERY("QUERY", "查询消息"),
    
    /**
     * 推荐消息
     */
    RECOMMEND("RECOMMEND", "推荐消息"),
    
    /**
     * 实时校验消息
     */
    CHECK_REAL("CHECK_REAL", "实时校验"),
    
    /**
     * 批量校验消息
     */
    CHECK_ALL("CHECK_ALL", "批量校验"),
    
    /**
     * 通知消息
     */
    NOTICE("NOTICE", "通知消息"),
    
    /**
     * 心跳请求
     */
    PING("PING", "心跳请求"),
    
    /**
     * 心跳响应
     */
    PONG("PONG", "心跳响应");

    private final String code;
    private final String description;

    MessageType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static MessageType fromCode(String code) {
        for (MessageType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown message type: " + code);
    }
}
