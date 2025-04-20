package net.dmy.liveserver.service;

import java.util.List;
import java.util.Map;

/**
 * WebRTC服务接口
 */
public interface WebRtcService {

    /**
     * 创建直播房间
     * @param roomId 房间ID
     * @return 房间信息
     */
    Map<String, Object> createRoom(String roomId);

    /**
     * 获取所有房间列表
     * @return 房间列表
     */
    List<String> getRoomList();

    /**
     * 检查房间是否存在
     * @param roomId 房间ID
     * @return 是否存在
     */
    boolean roomExists(String roomId);

    /**
     * 获取WebRTC服务器信息
     * @return 服务器信息
     */
    Map<String, String> getServerInfo();

    /**
     * 关闭直播房间
     * @param roomId 房间ID
     * @return 是否成功
     */
    boolean closeRoom(String roomId);
}