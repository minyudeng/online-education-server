package net.dmy.courseserver.model.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dmy
 * @date 2025−05−07
 */
@Data
public class DiscussionVO {

    /**
     * 讨论ID
     */
    private Long id;
    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 发起人ID
     */
    private Long userId;

    /**
     * 讨论标题
     */
    private String title;

    /**
     * 讨论内容
     */
    private String content;

    /**
     * 浏览数量
     */
    private Integer viewCount;

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 是否解决：0-否，1-是
     */
    private Integer isResolved;

    /**
     * 创建时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    /**
     * 回复数量
     */
    private Integer repliesCount;

    /**
     * 回复人昵称
     */
    private String nickName;

    /**
     * 回复人头像url
     */
    private String avatarUrl;
}