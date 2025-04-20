package net.dmy.liveserver.model;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 直播间VO对象，用于前端展示
 */
@Data
public class LiveRoomVO {

    /**
     * 房间ID
     */
    private String roomId;
    
    /**
     * 房间名称
     */
    private String roomName;
    
    /**
     * 房间状态：0-未开始，1-直播中，2-已结束
     */
    private Integer status;
    
    /**
     * 创建者名称
     */
    private String creatorName;
    
    /**
     * 观看人数
     */
    private Integer viewerCount;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 直播封面URL
     */
    private String coverUrl;
    
    /**
     * 直播介绍
     */
    private String description;
} 