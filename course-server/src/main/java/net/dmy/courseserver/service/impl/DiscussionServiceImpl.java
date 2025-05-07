package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.utils.DateTimeUtil;
import net.dmy.courseserver.feign.UserFeignClient;
import net.dmy.courseserver.mapper.CourseDiscussionMapper;
import net.dmy.courseserver.mapper.DiscussionLikeMapper;
import net.dmy.courseserver.mapper.DiscussionReplyMapper;
import net.dmy.courseserver.mapper.DiscussionViewMapper;
import net.dmy.courseserver.model.dto.CreateDiscussionDTO;
import net.dmy.courseserver.model.entity.CourseDiscussion;
import net.dmy.courseserver.model.vo.DiscussionVO;
import net.dmy.courseserver.service.DiscussionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author dmy
 * &#064;date  2025−05−07
 */
@Service
@RequiredArgsConstructor
public class DiscussionServiceImpl implements DiscussionService {

    private final CourseDiscussionMapper courseDiscussionMapper;
    private final DiscussionViewMapper discussionViewMapper;
    private final DiscussionLikeMapper discussionLikeMapper;
    private final DiscussionReplyMapper discussionReplyMapper;
    private final UserFeignClient userFeignClient;

    @Override
    public Boolean addDiscussion(CreateDiscussionDTO discussionDTO) {
        CourseDiscussion courseDiscussion = new CourseDiscussion();
        BeanUtils.copyProperties(discussionDTO, courseDiscussion);
        courseDiscussion.setCreateTime(LocalDateTime.now());
        return courseDiscussionMapper.insert(courseDiscussion) > 0;
    }

    @Override
    public PageInfo<DiscussionVO> getDiscussions(Integer pageNum, Integer pageSize, Integer courseId, Integer status, String keyword) {
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);
        
        // 构建查询条件
        LambdaQueryWrapper<CourseDiscussion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseDiscussion::getCourseId, courseId);
        queryWrapper.eq(CourseDiscussion::getIsDeleted, 0);
        
        // 处理可选的筛选条件
        if (status != null) {
            queryWrapper.eq(CourseDiscussion::getIsResolved, status);
        }
        
        // 处理关键词搜索
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> 
                wrapper.like(CourseDiscussion::getTitle, keyword)
                    .or()
                    .like(CourseDiscussion::getContent, keyword)
            );
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(CourseDiscussion::getCreateTime);
        
        // 执行查询
        List<CourseDiscussion> discussions = courseDiscussionMapper.selectList(queryWrapper);
        
        // 转换为VO对象列表
        List<DiscussionVO> discussionVOList = new ArrayList<>();
        for (CourseDiscussion discussion : discussions) {
            // 获取用户信息
            UserDTO userDTO = userFeignClient.getUserById(discussion.getUserId()).getData();
            
            // 构建DiscussionVO对象
            DiscussionVO discussionVO = DiscussionVO.builder().build();
            BeanUtils.copyProperties(discussion, discussionVO);
            discussionVO.setCreateTime(DateTimeUtil.formatDateTime(discussion.getCreateTime()));
            discussionVO.setAvatarUrl(userDTO.getAvatar());
            discussionVO.setNickName(userDTO.getNickName());
            
            discussionVOList.add(discussionVO);
        }
        
        // 构建分页结果并返回
        return new PageInfo<>(discussionVOList);
    }
}