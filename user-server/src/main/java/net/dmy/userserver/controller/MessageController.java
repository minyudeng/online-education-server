package net.dmy.userserver.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.common.pojo.entity.Message;
import net.dmy.userserver.param.MessageQueryParam;
import net.dmy.userserver.service.MessageService;
import net.dmy.userserver.vo.MessageVO;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 *
 * @author dmy
 */
@Tag(name = "用户消息", description = "用户消息相关接口")
@RestController
@RequestMapping("/user/message")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    private final JwtUtil jwtUtil;

    /**
     * 获取未读消息数量
     */
    @Operation(summary = "获取未读消息数量")
    @GetMapping("/unread/count")
    public Result<Integer> getUnreadCount(HttpServletRequest request) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        int count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    /**
     * 获取消息列表
     */
    @Operation(summary = "获取消息列表")
    @GetMapping("/list")
    public Result<Page<MessageVO>> getMessageList(MessageQueryParam param, HttpServletRequest request) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        Page<MessageVO> page = messageService.getMessageList(userId, param.getPage(), param.getSize(), param.getStatus());
        return Result.success(page);
    }

    /**
     * 获取消息详情
     */
    @Operation(summary = "获取消息详情")
    @GetMapping("/{id}")
    public Result<MessageVO> getMessageDetail(
            @Parameter(description = "消息ID", required = true) @PathVariable("id") Long messageId, HttpServletRequest request) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        MessageVO message = messageService.getMessageDetail(userId, messageId);
        if (message == null) {
            return Result.fail("消息不存在或无权查看");
        }
        return Result.success(message);
    }

    /**
     * 标记消息为已读
     */
    @Operation(summary = "标记消息为已读")
    @PutMapping("/{id}/read")
    public Result<Boolean> markAsRead(
            @Parameter(description = "消息ID", required = true) @PathVariable("id") Long messageId, HttpServletRequest request) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        boolean success = messageService.markAsRead(userId, messageId);
        return Result.success(success);
    }

    /**
     * 标记所有消息为已读
     */
    @Operation(summary = "标记所有消息为已读")
    @PutMapping("/read/all")
    public Result<Boolean> markAllAsRead(HttpServletRequest request) {
        Long userId = jwtUtil.getCurrentUser(request).getId();
        boolean success = messageService.markAllAsRead(userId);
        return Result.success(success);
    }

    /**
     * 发送消息（内部接口，仅供系统内部调用）
     */
    @Operation(summary = "发送消息(内部接口)")
    @PostMapping("/send")
    public Result<Boolean> sendMessage(@RequestBody Message message) {
        boolean success = messageService.sendMessage(message);
        return Result.success(success);
    }
}