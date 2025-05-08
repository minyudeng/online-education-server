package net.dmy.courseserver.controller;

import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.model.dto.CreateDiscussionDTO;
import net.dmy.courseserver.model.vo.DiscussionVO;
import net.dmy.courseserver.model.vo.ReplyVo;
import net.dmy.courseserver.service.DiscussionService;
import org.springframework.web.bind.annotation.*;

/**
 * @author dmy
 * &#064;date  2025−05−07
 */
@RestController
@RequestMapping("/course/discussion")
@RequiredArgsConstructor
@Tag(name = "课程讨论接口", description = "提供课程讨论的增删改查等功能")
public class DiscussionController {
    private final DiscussionService discussionService;
    private final JwtUtil jwtUtil;

    @PostMapping()
    public Result<Boolean> addDiscussion(@RequestBody CreateDiscussionDTO discussionDTO) {
        return Result.success(discussionService.addDiscussion(discussionDTO));
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询回复列表", description = "分页查询回复列表，支持多条件筛选")
    public Result<PageInfo<DiscussionVO>> getDiscussions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam() Long courseId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request
    ) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        PageInfo<DiscussionVO> result = discussionService.getDiscussions(pageNum, pageSize, courseId, status, keyword, userId);
        return Result.success(result);
    }

    @PutMapping("/resolved")
    @Operation(summary = "将讨论变成已解决")
    public Result<Boolean> resolvedDiscussion(@RequestParam Long discussionId) {
        Boolean result = discussionService.resolvedDiscussion(discussionId);
        return Result.success(result);
    }

    @PostMapping("/view")
    @Operation(summary = "浏览讨论")
    public Result<Boolean> viewDiscussion(@RequestParam Long discussionId, @RequestParam Long userId) {
        Boolean result = discussionService.viewDiscussion(discussionId,userId);
        return Result.success(result);
    }

    @PostMapping("/like")
    @Operation(summary = "点赞讨论")
    public Result<Boolean> likeDiscussion(@RequestParam Long discussionId, @RequestParam Long userId) {
        Boolean result = discussionService.likeDiscussion(discussionId,userId);
        return Result.success(result);
    }

    @PostMapping("/reply")
    @Operation(summary = "回复讨论")
    public Result<Boolean> replyDiscussion(
            @RequestParam Long discussionId, 
            @RequestParam Long userId, 
            @RequestParam(required = false) Long replyId,
            @RequestParam String content) {
        Boolean result = discussionService.replyDiscussion(discussionId, userId, replyId, content);
        return Result.success(result);
    }

    @GetMapping("/replies")
    @Operation(summary = "获取讨论的全部回复")
    public Result<PageInfo<ReplyVo>> getDiscussionReplies(
            @RequestParam Long discussionId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(discussionService.pageReplies(discussionId, pageNum, pageSize));
    }

}