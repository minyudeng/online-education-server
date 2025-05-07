package net.dmy.courseserver.service;

import com.github.pagehelper.PageInfo;
import net.dmy.courseserver.model.dto.CreateDiscussionDTO;
import net.dmy.courseserver.model.vo.DiscussionVO;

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

    Boolean likeDiscussion(Long discussionId, Long userId);
}