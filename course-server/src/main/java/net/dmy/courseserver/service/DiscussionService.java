package net.dmy.courseserver.service;

import com.github.pagehelper.PageInfo;
import net.dmy.courseserver.model.dto.CreateDiscussionDTO;
import net.dmy.courseserver.model.vo.DiscussionVO;
import net.dmy.courseserver.model.vo.ReplyVo;

/**
 *
 * @author dmy
 * &#064;date  2025−05−07
 */
public interface DiscussionService {

    Boolean addDiscussion(CreateDiscussionDTO discussionDTO);

    /**
     * 分页获取讨论
     */
    PageInfo<DiscussionVO> getDiscussions(Integer pageNum, Integer pageSize,Long courseId, Integer status, String keyword, Long userId);

    /**
     * 用户查看讨论
     */
    Boolean viewDiscussion(Long discussionId, Long userId);

    /**
     * 用户点赞讨论
     */
    Boolean likeDiscussion(Long discussionId, Long userId);

    /**
     * 用户回复
     */
    Boolean replyDiscussion(Long discussionId, Long userId, Long replyId, String content);

    PageInfo<ReplyVo> pageReplies(Long discussionId, Integer pageNum, Integer pageSize);

    Boolean resolvedDiscussion(Long discussionId);
}