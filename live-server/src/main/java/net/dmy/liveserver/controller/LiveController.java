package net.dmy.liveserver.controller;

import net.dmy.common.response.Result;
import net.dmy.liveserver.model.LiveRoom;
import net.dmy.liveserver.model.LiveRoomVO;
import net.dmy.liveserver.service.WebRtcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 直播控制器
 */
@RestController
@RequestMapping("/live")
public class LiveController {

    @Autowired
    private WebRtcService webRtcService;

    /**
     * 创建直播房间
     */
    @PostMapping("/room")
    public Result<LiveRoom> createRoom(@RequestBody LiveRoom room) {
        try {
            // 生成房间ID
            if (room.getRoomId() == null || room.getRoomId().isEmpty()) {
                room.setRoomId(UUID.randomUUID().toString().replace("-", ""));
            }
            
            // 设置初始状态
            room.setStatus(0); // 未开始
            room.setStartTime(LocalDateTime.now());
            room.setViewerCount(0);
            
            // 创建WebRTC房间
            Map<String, Object> webrtcRoom = webRtcService.createRoom(room.getRoomId());
            
            // 添加WebRTC信息
            room.addWebrtcInfo("socketUrl", webrtcRoom.get("socketUrl").toString());
            room.addWebrtcInfo("serverUrl", webrtcRoom.get("serverUrl").toString());
            room.addWebrtcInfo("roomId", room.getRoomId());
            
            // 返回房间信息
            return Result.success(room);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("创建直播房间失败: " + e.getMessage());
        }
    }

    /**
     * 获取直播房间信息
     */
    @GetMapping("/room/{roomId}")
    public Result<LiveRoom> getRoomInfo(@PathVariable String roomId) {
        try {
            boolean exists = webRtcService.roomExists(roomId);
            
            LiveRoom room = new LiveRoom();
            room.setRoomId(roomId);
            room.setStatus(exists ? 1 : 0); // 1-直播中，0-未开始
            
            // 添加WebRTC信息
            Map<String, String> serverInfo = webRtcService.getServerInfo();
            room.setWebrtcInfo(serverInfo);
            room.addWebrtcInfo("roomId", roomId);
            
            return Result.success(room);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取直播房间信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取直播间列表
     */
    @GetMapping("/rooms")
    public Result<List<LiveRoomVO>> getRoomList() {
        try {
            List<String> roomIds = webRtcService.getRoomList();
            
            // 如果需要，可以根据roomIds从数据库获取更多房间信息
            List<LiveRoomVO> rooms = new ArrayList<>();
            
            // 示例：将简单的room ID转换为前端需要的数据结构
            for (String roomId : roomIds) {
                LiveRoomVO room = new LiveRoomVO();
                room.setRoomId(roomId);
                room.setRoomName("直播间 " + roomId.substring(roomId.length() - 5)); // 使用ID的一部分作为名称
                room.setStatus(1); // 假设所有房间都是直播中
                room.setCreatorName("主播" + roomId.substring(roomId.length() - 3));
                room.setViewerCount((int) (Math.random() * 100)); // 随机观众数
                rooms.add(room);
            }
            
            return Result.success(rooms);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取直播间列表失败: " + e.getMessage());
        }
    }

    /**
     * 开始直播
     */
    @PutMapping("/room/{roomId}/start")
    public Result<LiveRoom> startLive(@PathVariable String roomId) {
        try {
            LiveRoom room = new LiveRoom();
            room.setRoomId(roomId);
            room.setStatus(1); // 直播中
            room.setStartTime(LocalDateTime.now());
            
            // 添加WebRTC信息
            Map<String, Object> webrtcRoom = webRtcService.createRoom(roomId);
            room.addWebrtcInfo("socketUrl", webrtcRoom.get("socketUrl").toString());
            room.addWebrtcInfo("serverUrl", webrtcRoom.get("serverUrl").toString());
            room.addWebrtcInfo("roomId", roomId);
            
            return Result.success(room);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("开始直播失败: " + e.getMessage());
        }
    }

    /**
     * 结束直播
     */
    @PutMapping("/room/{roomId}/end")
    public Result<LiveRoom> endLive(@PathVariable String roomId) {
        try {
            LiveRoom room = new LiveRoom();
            room.setRoomId(roomId);
            room.setStatus(2); // 已结束
            room.setEndTime(LocalDateTime.now());
            
            // 关闭房间
            webRtcService.closeRoom(roomId);
            
            return Result.success(room);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("结束直播失败: " + e.getMessage());
        }
    }

    /**
     * 获取WebRTC服务器状态
     */
    @GetMapping("/webrtc/status")
    public Result<Map<String, String>> getWebRtcStatus() {
        try {
            Map<String, String> status = webRtcService.getServerInfo();
            return Result.success(status);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail("获取WebRTC服务器状态失败: " + e.getMessage());
        }
    }
}