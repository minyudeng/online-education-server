package net.dmy.userserver.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 消息查询参数
 *
 * @author dmy
 */
@Data
@Schema(description = "消息查询参数")
public class MessageQueryParam {

    /**
     * 页码
     */
    @Schema(description = "页码，默认1")
    private Integer page = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小，默认10")
    private Integer size = 10;

    /**
     * 消息状态
     */
    @Schema(description = "消息状态：all-全部, read-已读, unread-未读")
    private String status = "all";
} 