package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import net.dmy.courseserver.model.entity.DiscussionView;
import net.dmy.courseserver.model.entity.DiscussionLike;
import net.dmy.courseserver.model.entity.DiscussionReply;
import net.dmy.courseserver.model.vo.DiscussionVO;
import net.dmy.courseserver.model.vo.ReplyVo;
import net.dmy.courseserver.service.DiscussionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    public PageInfo<DiscussionVO> getDiscussions(Integer pageNum, Integer pageSize, Long courseId, Integer status, String keyword, Long userId) {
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

            // 获得用户点赞信息
            discussionVO.setIsLiked(isLiked(discussion.getId(), userId));
            
            discussionVOList.add(discussionVO);
        }
        
        // 构建分页结果并返回
        return new PageInfo<>(discussionVOList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean viewDiscussion(Long discussionId, Long userId) {
        DiscussionView view = discussionViewMapper.selectOne(
                new LambdaQueryWrapper<DiscussionView>()
                        .eq(DiscussionView::getDiscussionId, discussionId)
                        .eq(DiscussionView::getUserId, userId)
        );
        // 如果没有浏览过
        if (view == null) {
            discussionViewMapper.insert(DiscussionView.builder().discussionId(discussionId).userId(userId).viewTime(LocalDateTime.now()).build());
            courseDiscussionMapper.update(
                    null,
                    new LambdaUpdateWrapper<CourseDiscussion>()
                            .eq(CourseDiscussion::getIsDeleted, 0)
                            .eq(CourseDiscussion::getId, discussionId)
                            .setSql("view_count = view_count + 1")
            );
            return true;
        }
        //否则直接返回
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean likeDiscussion(Long discussionId, Long userId) {
        // 查询点赞记录(包括已逻辑删除的记录)
        DiscussionLike like = discussionLikeMapper.findLikeRecord(discussionId, userId);

        // 如果没有点赞记录，创建新记录并增加点赞数
        if (like == null) {
            // 创建新点赞记录
            discussionLikeMapper.createLikeRecord(discussionId, userId, LocalDateTime.now());
            
            // 增加讨论点赞数
            discussionLikeMapper.increaseLikeCount(discussionId);
            return true;
        }
        
        // 如果已有记录，切换点赞状态
        if (like.getIsDelete() == 1) {
            // 之前已取消点赞，现在恢复点赞
            discussionLikeMapper.updateLikeStatus(like.getId(), 0, LocalDateTime.now());
            
            // 增加讨论点赞数
            discussionLikeMapper.increaseLikeCount(discussionId);
        } else {
            // 之前已点赞，现在取消点赞
            discussionLikeMapper.updateLikeStatus(like.getId(), 1, LocalDateTime.now());
            
            // 减少讨论点赞数
            discussionLikeMapper.decreaseLikeCount(discussionId);
        }
        
        return true;
    }

    @Override
    @Transactional
    public Boolean replyDiscussion(Long discussionId, Long userId, Long replyId, String content) {
        // 创建讨论回复对象
        DiscussionReply reply = new DiscussionReply();
        reply.setDiscussionId(discussionId);
        reply.setUserId(userId);
        reply.setParentId(replyId); // 如果replyId为null，MyBatis-Plus会自动处理为null
        reply.setContent(content);
        reply.setCreateTime(LocalDateTime.now());
        reply.setIsDeleted(0);
        
        // 插入回复数据
        boolean inserted = discussionReplyMapper.insert(reply) > 0;
        
        // 更新讨论的回复数量
        if (inserted) {
            courseDiscussionMapper.update(
                    null,
                    new LambdaUpdateWrapper<CourseDiscussion>()
                            .eq(CourseDiscussion::getId, discussionId)
                            .eq(CourseDiscussion::getIsDeleted, 0)
                            .setSql("replies_count = replies_count + 1")
            );
        }
        
        return inserted;
    }

    @Override
    public PageInfo<ReplyVo> pageReplies(Long discussionId, Integer pageNum, Integer pageSize) {
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);
        
        // 查询指定讨论下的所有顶级回复（parentId为null的回复）
        LambdaQueryWrapper<DiscussionReply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiscussionReply::getDiscussionId, discussionId)
                    .isNull(DiscussionReply::getParentId)
                    .orderByAsc(DiscussionReply::getCreateTime);
        
        List<DiscussionReply> topLevelReplies = discussionReplyMapper.selectList(queryWrapper);
        
        // 将回复转换为ReplyVo对象
        List<ReplyVo> replyVoList = new ArrayList<>();
        for (DiscussionReply reply : topLevelReplies) {
            ReplyVo replyVo = convertToReplyVo(reply);
            
            // 查询并添加嵌套回复
            List<ReplyVo> nestedReplies = getNestedReplies(reply.getId());
            replyVo.setNestedReplies(nestedReplies);
            
            replyVoList.add(replyVo);
        }
        
        return new PageInfo<>(replyVoList);
    }

    @Override
    public Boolean resolvedDiscussion(Long discussionId) {
        LambdaUpdateWrapper<CourseDiscussion> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CourseDiscussion::getId, discussionId)
                .set(CourseDiscussion::getIsResolved, 1);

        return  courseDiscussionMapper.update(updateWrapper) > 1;
    }

    /**
     * 将DiscussionReply实体转换为ReplyVo视图对象
     */
    private ReplyVo convertToReplyVo(DiscussionReply reply) {
        ReplyVo replyVo = new ReplyVo();
        BeanUtils.copyProperties(reply, replyVo);
        replyVo.setCreateTime(DateTimeUtil.formatDateTime(reply.getCreateTime()));
        
        // 获取用户
        UserDTO userDTO = userFeignClient.getUserById(reply.getUserId()).getData();
        replyVo.setNickName(userDTO.getNickName());
        replyVo.setUserAvatar(userDTO.getAvatar());
        
        return replyVo;
    }

    /**
     * 递归获取所有嵌套回复
     */
    private List<ReplyVo> getNestedReplies(Long parentId) {
        LambdaQueryWrapper<DiscussionReply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiscussionReply::getParentId, parentId)
                    .eq(DiscussionReply::getIsDeleted, 0)
                    .orderByAsc(DiscussionReply::getCreateTime);
        
        List<DiscussionReply> nestedReplies = discussionReplyMapper.selectList(queryWrapper);
        
        if (nestedReplies.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<ReplyVo> nestedReplyVos = new ArrayList<>();
        for (DiscussionReply reply : nestedReplies) {
            ReplyVo replyVo = convertToReplyVo(reply);
            
            // 递归获取更深层次的嵌套回复
            List<ReplyVo> deeperNestedReplies = getNestedReplies(reply.getId());
            replyVo.setNestedReplies(deeperNestedReplies);
            
            nestedReplyVos.add(replyVo);
        }
        
        return nestedReplyVos;
    }

    private Boolean isLiked(Long discussionId, Long userId) {
        LambdaQueryWrapper<DiscussionLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiscussionLike::getDiscussionId, discussionId)
                .eq(DiscussionLike::getUserId, userId)
                .eq(DiscussionLike::getIsDelete, 0);
        return discussionLikeMapper.selectCount(queryWrapper) > 0;
    }




}