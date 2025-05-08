package net.dmy.courseserver.model.vo;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author dmy
 * @date 2025−05−08
 */
@Data
public class ReplyVo {
    /**
     * 回复ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 讨论ID
     */
    private Long discussionId;

    /**
     * 父回复ID，用于回复嵌套
     */
    private Long parentId;

    /**
     * 回复用户ID
     */
    private Long userId;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 用户昵称
     */
    private String nickName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 嵌套评论
     */
    private List<ReplyVo> nestedReplies;

}