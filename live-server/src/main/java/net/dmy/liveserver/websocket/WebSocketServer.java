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
    
    // 保存每个直播间的信息
    private static ConcurrentHashMap<String, Map<String, Object>> roomInfoMap = new ConcurrentHashMap<>();
    
    // 保存每个直播间的状态（是否直播中）
    private static ConcurrentHashMap<String, Boolean> roomLiveStatus = new ConcurrentHashMap<>();
    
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
            
            // 发送当前直播间信息（如果存在）
            if (roomInfoMap.containsKey(sid)) {
                sendRoomInfo(roomInfoMap.get(sid), this);
            }
            
            // 发送当前直播状态
            sendLiveStatus(sid, this);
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
            // 解析消息
            JsonNode jsonNode = objectMapper.readTree(message);
            String messageType = jsonNode.has("type") ? jsonNode.get("type").asText() : "";
            
            // 处理不同类型的消息
            switch (messageType) {
                case "liveInfo":
                    // 处理直播信息更新（教师编辑的直播信息）
                    handleLiveInfoUpdate(message, jsonNode);
                    break;
                case "liveStatus":
                    // 处理直播状态更新（开始/结束直播）
                    handleLiveStatusUpdate(message, jsonNode);
                    break;
                default:
                    // 普通消息，广播给所有连接的客户端
                    broadcastToRoom(message);
                    break;
            }
        } catch (Exception e) {
            log.error("解析消息失败，按原样广播", e);
            broadcastToRoom(message);
        }
    }
    
    /**
     * 处理直播信息更新
     */
    private void handleLiveInfoUpdate(String message, JsonNode jsonNode) throws IOException {
        // 解析直播信息
        Map<String, Object> liveInfo = objectMapper.convertValue(jsonNode, Map.class);
        
        // 保存到房间信息映射
        roomInfoMap.put(sid, liveInfo);
        
        // 广播给房间内所有用户
        broadcastToRoom(message);
        
        log.info("直播间[{}]信息已更新: {}", sid, liveInfo);
    }
    
    /**
     * 处理直播状态更新
     */
    private void handleLiveStatusUpdate(String message, JsonNode jsonNode) throws IOException {
        // 检查是否包含isLive字段
        if (jsonNode.has("isLive")) {
            boolean isLive = jsonNode.get("isLive").asBoolean();
            
            // 更新直播状态
            roomLiveStatus.put(sid, isLive);
            
            // 广播给房间内所有用户
            broadcastToRoom(message);
            
            log.info("直播间[{}]状态已更新: {}", sid, isLive ? "直播中" : "未开播");
        }
    }
    
    /**
     * 发送直播信息给指定客户端
     */
    private void sendRoomInfo(Map<String, Object> roomInfo, WebSocketServer client) throws IOException {
        // 确保消息类型为liveInfo
        roomInfo.put("type", "liveInfo");
        
        // 发送消息
        client.sendMessage(objectMapper.writeValueAsString(roomInfo));
    }
    
    /**
     * 发送直播状态给指定客户端
     */
    private void sendLiveStatus(String roomId, WebSocketServer client) throws IOException {
        // 创建状态消息
        Map<String, Object> statusMessage = new HashMap<>();
        statusMessage.put("type", "liveStatus");
        statusMessage.put("isLive", roomLiveStatus.getOrDefault(roomId, false));
        
        // 发送消息
        client.sendMessage(objectMapper.writeValueAsString(statusMessage));
    }
    
    /**
     * 广播消息给指定直播间的所有用户
     */
    private void broadcastToRoom(String message) {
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

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("发生错误", error);
    }

    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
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
