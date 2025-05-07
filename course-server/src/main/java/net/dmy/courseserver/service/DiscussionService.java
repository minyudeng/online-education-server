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
    PageInfo<DiscussionVO> getDiscussions(Integer pageNum, Integer pageSize,Integer courseId, Integer status, String keyword);
}