package net.dmy.courseserver.controller;

import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.Result;
import net.dmy.courseserver.model.dto.CourseAttachmentDTO;
import net.dmy.courseserver.model.entity.CourseAttachment;
import net.dmy.courseserver.service.CourseAttachmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author dmy
 * &#064;date  2025−05−01
 */
@RestController
@RequestMapping("/course/attachment")
@Tag(name = "课程附件管理接口")
@RequiredArgsConstructor
public class CourseAttachmentController {
    private final CourseAttachmentService courseAttachmentService;


    @PostMapping
    @Operation(summary = "创建课程附件")
    @RequiresPermissions("course:attachment:add")
    public Result<CourseAttachment> createAttachment(@RequestBody CourseAttachmentDTO attachmentDTO) {
        CourseAttachment attachment = courseAttachmentService.createAttachment(attachmentDTO);
        return Result.success(attachment);
    }
    
    @GetMapping("/section/{sectionId}")
    @Operation(summary = "获取小节附件列表")
    @RequiresPermissions("course:attachment:list")
    public Result<List<CourseAttachment>> getAttachmentsBySectionId(
            @Parameter(description = "小节ID") @PathVariable Long sectionId) {
        List<CourseAttachment> attachments = courseAttachmentService.getAttachmentsBySectionId(sectionId);
        return Result.success(attachments);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取附件详情")
    @RequiresPermissions("course:attachment:query")
    public Result<CourseAttachment> getAttachmentById(@Parameter(description = "附件ID") @PathVariable Long id) {
        CourseAttachment attachment = courseAttachmentService.getById(id);
        return Result.success(attachment);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除附件")
    @GlobalTransactional
    @RequiresPermissions("course:attachment:delete")
    public Result<Boolean> deleteAttachment(@Parameter(description = "附件ID") @PathVariable Long id) {
        boolean result = courseAttachmentService.deleteAttachment(id);
        return Result.success(result);
    }
}