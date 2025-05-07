package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.DiscussionLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 讨论点赞Mapper
 * @author dmy
 * @date 2025−05−07
 */
@Mapper
public interface DiscussionLikeMapper extends BaseMapper<DiscussionLike> {

    /**
     * 查询用户对讨论的点赞记录（包括已逻辑删除的）
     * @param discussionId 讨论ID
     * @param userId 用户ID
     * @return 点赞记录，如果不存在则返回null
     */
    DiscussionLike findLikeRecord(@Param("discussionId") Long discussionId, @Param("userId") Long userId);
    
    /**
     * 创建新点赞记录
     * @param discussionId 讨论ID
     * @param userId 用户ID
     * @param likeTime 点赞时间
     * @return 影响行数
     */
    int createLikeRecord(@Param("discussionId") Long discussionId, 
                         @Param("userId") Long userId, 
                         @Param("likeTime") LocalDateTime likeTime);
    
    /**
     * 更新点赞记录状态
     * @param id 点赞记录ID
     * @param isDelete 是否删除状态
     * @param likeTime 点赞时间
     * @return 影响行数
     */
    int updateLikeStatus(@Param("id") Long id, 
                         @Param("isDelete") Integer isDelete, 
                         @Param("likeTime") LocalDateTime likeTime);
    
    /**
     * 增加讨论点赞数
     * @param discussionId 讨论ID
     * @return 影响行数
     */
    int increaseLikeCount(@Param("discussionId") Long discussionId);
    
    /**
     * 减少讨论点赞数
     * @param discussionId 讨论ID
     * @return 影响行数
     */
    int decreaseLikeCount(@Param("discussionId") Long discussionId);
}