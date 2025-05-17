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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

@ServerEndpoint("/websocket/{sid}")
@Component
@Slf4j
public class WebSocketServer {
    private static int onlineCount = 0;
    private static CopyOnWriteArraySet<WebSocketServer> webSocketSet = new CopyOnWriteArraySet<>();
    
    // 保存每个直播间的在线人数
    private static ConcurrentHashMap<String, Integer> roomViewers = new ConcurrentHashMap<>();
    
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
        
        // 更新直播间人数
        updateRoomViewers(sid, 1);
        
        try {
            // 发送系统连接成功消息
            Map<String, Object> message = new HashMap<>();
            message.put("type", "message");
            message.put("user", "系统");
            message.put("message", "连接成功");
            message.put("time", java.time.LocalTime.now().toString().substring(0, 5));
            
            sendMessage(objectMapper.writeValueAsString(message));
            
            // 广播观看人数更新
            broadcastViewersCount(sid);
        } catch (IOException e) {
            log.error("websocket IO异常", e);
        }
    }

    @OnClose
    public void onClose() {
        webSocketSet.remove(this);
        subOnlineCount();
        log.info("有一连接关闭！当前在线人数为" + getOnlineCount());
        
        // 更新直播间人数
        updateRoomViewers(sid, -1);
        
        // 广播观看人数更新
        try {
            broadcastViewersCount(sid);
        } catch (IOException e) {
            log.error("广播观看人数失败", e);
        }
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到来自窗口" + sid + "的信息:" + message);
        
        try {
            // 解析消息，检查是否包含客户端ID
            JsonNode jsonNode = objectMapper.readTree(message);
            
            // 广播消息到所有连接的客户端，包括发送者自己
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
     * 更新直播间观看人数
     * @param roomId 直播间ID
     * @param delta 变化量，+1表示增加一个观众，-1表示减少一个观众
     */
    private static synchronized void updateRoomViewers(String roomId, int delta) {
        int count = roomViewers.getOrDefault(roomId, 0) + delta;
        if (count < 0) count = 0; // 确保人数不会为负
        roomViewers.put(roomId, count);
        log.info("直播间[{}]当前观看人数: {}", roomId, count);
    }
    
    /**
     * 广播直播间观看人数给指定直播间的所有用户
     * @param roomId 直播间ID
     */
    private static void broadcastViewersCount(String roomId) throws IOException {
        int count = roomViewers.getOrDefault(roomId, 0);
        
        Map<String, Object> viewersMessage = new HashMap<>();
        viewersMessage.put("type", "viewers");
        viewersMessage.put("count", count);
        
        String jsonMessage = objectMapper.writeValueAsString(viewersMessage);
        
        // 向直播间所有用户广播观看人数
        for (WebSocketServer item : webSocketSet) {
            if (item.sid.equals(roomId)) {
                try {
                    item.sendMessage(jsonMessage);
                } catch (IOException e) {
                    log.error("发送观看人数失败", e);
                }
            }
        }
    }
    
    /**
     * 获取指定直播间的观看人数
     * @param roomId 直播间ID
     * @return 观看人数
     */
    public static int getRoomViewers(String roomId) {
        return roomViewers.getOrDefault(roomId, 0);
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
