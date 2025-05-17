package net.dmy.liveserver.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint("/websocket/{sid}")
@Component
@Slf4j
public class WebSocketServer {
    private static int onlineCount = 0;
    private static CopyOnWriteArraySet<WebSocketServer> webSocketSet = new CopyOnWriteArraySet<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private Session session;
    private String sid = "";

    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        this.session = session;
        webSocketSet.add(this);
        addOnlineCount();
        log.info("有新窗口开始监听:" + sid + ", 当前在线人数为" + getOnlineCount());
        this.sid = sid;
        try {
            // 发送系统连接成功消息
            Map<String, Object> message = new HashMap<>();
            message.put("type", "message");
            message.put("user", "系统");
            message.put("message", "连接成功");
            message.put("time", java.time.LocalTime.now().toString().substring(0, 5));
            
            sendMessage(objectMapper.writeValueAsString(message));
        } catch (IOException e) {
            log.error("websocket IO异常", e);
        }
    }

    @OnClose
    public void onClose() {
        webSocketSet.remove(this);
        subOnlineCount();
        log.info("有一连接关闭！当前在线人数为" + getOnlineCount());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到来自窗口" + sid + "的信息:" + message);
        
        try {
            // 解析消息，检查是否包含客户端ID
            JsonNode jsonNode = objectMapper.readTree(message);
            String clientId = null;
            
            // 检查消息中是否包含客户端ID
            if (jsonNode.has("_clientId")) {
                clientId = jsonNode.get("_clientId").asText();
            }
            
            // 广播消息到所有连接的客户端，除了发送者自己
            for (WebSocketServer item : webSocketSet) {
                try {
                    // 只发送给同一直播间的用户
                    if (item.sid.equals(this.sid)) {
                        // 如果当前用户是发送者且消息包含客户端ID，则不重复发送
                        if (item.session == session && clientId != null) {
                            continue;
                        }
                        
                        item.sendMessage(message);
                    }
                } catch (IOException e) {
                    log.error("广播消息失败", e);
                }
            }
        } catch (Exception e) {
            log.error("解析消息失败，按原样广播", e);
            broadcastMessage(message);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("发生错误", error);
    }

    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }
    
    /**
     * 广播消息给指定直播间的所有用户
     * @param message 消息内容
     */
    private void broadcastMessage(String message) {
        for (WebSocketServer item : webSocketSet) {
            try {
                // 只发送给同一直播间的用户
                if (item.sid.equals(this.sid)) {
                    item.sendMessage(message);
                }
            } catch (IOException e) {
                log.error("广播消息失败", e);
            }
        }
    }

    /**
     * 发送消息到特定直播间
     * @param message 消息内容
     * @param sid 直播间ID
     */
    public static void sendInfo(String message, @PathParam("sid") String sid) {
        log.info("推送消息到窗口" + sid + "，推送内容:" + message);
        for (WebSocketServer item : webSocketSet) {
            try {
                if (sid == null) {
                    item.sendMessage(message);
                } else if (item.sid.equals(sid)) {
                    item.sendMessage(message);
                }
            } catch (IOException e) {
                log.error("向直播间广播消息失败", e);
            }
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocketServer.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        WebSocketServer.onlineCount--;
    }

    public static CopyOnWriteArraySet<WebSocketServer> getWebSocketSet() {
        return webSocketSet;
    }
}
