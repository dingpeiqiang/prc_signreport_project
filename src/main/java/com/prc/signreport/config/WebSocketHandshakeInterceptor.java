package com.prc.signreport.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.UUID;

/**
 * WebSocket 握手拦截器
 * WebSocket Handshake Interceptor
 *
 * @author PRC
 */
@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketHandshakeInterceptor.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        logger.info("WebSocket 握手请求：{}", request.getURI());

        // 生成会话 ID
        String sessionId = UUID.randomUUID().toString();
        attributes.put("sessionId", sessionId);
        attributes.put("connectTime", System.currentTimeMillis());

        // 获取 HTTP Session（如果存在）
        if (request instanceof ServletServerHttpRequest servletRequest) {
            HttpSession httpSession = servletRequest.getServletRequest().getSession();
            if (httpSession != null) {
                attributes.put("httpSession", httpSession);
            }
        }

        logger.info("新建 WebSocket 会话：{}", sessionId);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            logger.error("WebSocket 握手失败：{}", exception.getMessage(), exception);
        }
    }
}
