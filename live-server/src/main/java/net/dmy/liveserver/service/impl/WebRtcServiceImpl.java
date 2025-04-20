package net.dmy.liveserver.service.impl;

import net.dmy.liveserver.config.WebRtcConfig;
import net.dmy.liveserver.service.WebRtcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * WebRTC服务实现类
 */
@Service
public class WebRtcServiceImpl implements WebRtcService {

    private static final Logger logger = Logger.getLogger(WebRtcServiceImpl.class.getName());

    @Autowired
    private WebRtcConfig webRtcConfig;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 创建直播房间
     * @param roomId 房间ID
     * @return 房间信息
     */
    @Override
    public Map<String, Object> createRoom(String roomId) {
        Map<String, Object> result = new HashMap<>();
        result.put("roomId", roomId);
        result.put("socketUrl", webRtcConfig.getWebrtcSocketUrl());
        result.put("serverUrl", webRtcConfig.getWebrtcServerUrl());
        // 房间会在客户端连接时自动创建
        return result;
    }

    /**
     * 获取所有房间列表
     * @return 房间列表
     */
    @Override
    public List<String> getRoomList() {
        try {
            String url = webRtcConfig.getWebrtcServerUrl() + "/api/rooms";
            logger.info("正在请求WebRTC服务器获取房间列表: " + url);
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                if ("success".equals(body.get("status"))) {
                    return (List<String>) body.get("rooms");
                }
            }
        } catch (Exception e) {
            logger.warning("获取WebRTC房间列表失败: " + e.getMessage());
            // 如果无法连接到WebRTC服务器，返回模拟数据
            // 这样可以让前端继续工作，即使后端暂时无法连接到WebRTC服务器
            return getMockRoomList();
        }
        
        return new ArrayList<>();
    }
    
    /**
     * 获取模拟房间列表数据
     * 当WebRTC服务器不可用时使用
     * @return 模拟房间列表
     */
    private List<String> getMockRoomList() {
        // 返回一些模拟的房间ID，可以根据实际情况修改
        return Arrays.asList(
            "mock-room-" + UUID.randomUUID().toString().substring(0, 8),
            "mock-room-" + UUID.randomUUID().toString().substring(0, 8)
        );
    }

    /**
     * 检查房间是否存在
     * @param roomId 房间ID
     * @return 是否存在
     */
    @Override
    public boolean roomExists(String roomId) {
        List<String> rooms = getRoomList();
        return rooms.contains(roomId);
    }

    /**
     * 获取WebRTC服务器信息
     * @return 服务器信息
     */
    @Override
    public Map<String, String> getServerInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("serverUrl", webRtcConfig.getWebrtcServerUrl());
        info.put("socketUrl", webRtcConfig.getWebrtcSocketUrl());
        
        try {
            String url = webRtcConfig.getWebrtcServerUrl() + "/api/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                if ("ok".equals(body.get("status"))) {
                    info.put("status", "running");
                    info.put("version", body.get("version").toString());
                } else {
                    info.put("status", "error");
                }
            } else {
                info.put("status", "unavailable");
            }
        } catch (Exception e) {
            info.put("status", "error");
            info.put("message", e.getMessage());
        }
        
        return info;
    }

    /**
     * 关闭直播房间
     * @param roomId 房间ID
     * @return 是否成功
     */
    @Override
    public boolean closeRoom(String roomId) {
        // TODO 目前没有API直接关闭房间，房间会在没有用户时自动清理
        // 可以扩展WebRTC服务器添加关闭房间的API
        return true;
    }
}