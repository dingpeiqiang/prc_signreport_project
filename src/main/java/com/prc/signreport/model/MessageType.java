package com.prc.signreport.model;

/**
 * WebSocket 消息类型枚举
 * WebSocket Message Type Enum
 *
 * @author PRC
 */
public enum MessageType {
    /**
     * 查询请求 - Query request
     */
    QUERY,

    /**
     * 推荐响应 - Recommendation response
     */
    RECOMMEND,

    /**
     * 实时稽核校验请求 - Real-time validation request
     */
    CHECK_REAL,

    /**
     * 批量稽核校验请求 - Batch validation request
     */
    CHECK_ALL,

    /**
     * 通知消息 - Notice message
     */
    NOTICE,

    /**
     * 心跳请求 - Ping request
     */
    PING,

    /**
     * 心跳响应 - Pong response
     */
    PONG,

    /**
     * 错误消息 - Error message
     */
    ERROR,

    /**
     * 备案引导消息 - Filing guidance message
     */
    GUIDANCE,

    /**
     * 引导确认 - Guidance confirmation
     */
    GUIDANCE_CONFIRM;
}
