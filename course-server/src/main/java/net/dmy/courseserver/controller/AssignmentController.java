package net.dmy.courseserver.controller;

import cn.hutool.core.util.ObjectUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.mapper.AssignmentSubmissionMapper;
import net.dmy.courseserver.model.dto.AssignmentDTO;
import net.dmy.courseserver.model.dto.GradeSubmissionDTO;
import net.dmy.courseserver.model.dto.SubmitAssignmentDTO;
import net.dmy.courseserver.model.entity.AssignmentSubmission;
import net.dmy.courseserver.model.vo.AssignmentForStudentVO;
import net.dmy.courseserver.model.vo.AssignmentVO;
import net.dmy.courseserver.model.vo.SubmissionVO;
import net.dmy.courseserver.service.AssignmentService;
import net.dmy.courseserver.service.TeacherService;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业管理控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course/assignment")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "作业管理接口", description = "提供作业管理相关功能")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentSubmissionMapper assignmentSubmissionMapper;
    private final JwtUtil jwtUtil;

    /**
     * 创建作业
     */
    @PostMapping
    @Operation(summary = "创建作业", description = "创建新的作业")
    @RequiresPermissions("course:assignment:add")
    public Result<Long> createAssignment(@RequestBody AssignmentDTO assignmentDTO, HttpServletRequest request) {
        Long teacherId = jwtUtil.getCurrentUser(request).getId();
        Long assignmentId = assignmentService.createAssignment(assignmentDTO, teacherId);
        return Result.success(assignmentId);
    }

    /**
     * 更新作业
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新作业", description = "更新作业信息")
    @RequiresPermissions("course:assignment:update")
    public Result<Boolean> updateAssignment(@PathVariable("id") Long id, 
                                           @RequestBody AssignmentDTO assignmentDTO) {
        assignmentDTO.setId(id);
        boolean result = assignmentService.updateAssignment(assignmentDTO);
        return Result.success(result);
    }

    /**
     * 删除作业
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除作业", description = "删除作业")
    @RequiresPermissions("course:assignment:delete")
    public Result<Boolean> removeAssignment(@PathVariable("id") Long id) {
        boolean result = assignmentService.removeAssignment(id);
        return Result.success(result);
    }

    /**
     * 获取作业详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取作业详情", description = "根据ID获取作业详情")
    @RequiresPermissions("course:assignment:query")
    public Result<AssignmentVO> getAssignmentDetail(@PathVariable("id") Long id) {
        AssignmentVO assignment = assignmentService.getAssignmentDetail(id);
        if (assignment != null) {
            return Result.success(assignment);
        } else {
            return Result.fail("作业不存在");
        }
    }

    /**
     * 获取教师的所有作业
     */
    @GetMapping("/list")
    @Operation(summary = "获取教师作业列表", description = "获取当前教师创建的所有作业")
    @RequiresPermissions("course:assignment:list")
    public Result<List<AssignmentVO>> getTeacherAssignments(
            @Parameter(description = "状态筛选") @RequestParam(required = false) Integer status,
            @Parameter(description = "课程筛选") @RequestParam(required = false) Long courseId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        Long teacherId = jwtUtil.getCurrentUser(request).getId();
        List<AssignmentVO> assignments = assignmentService.getAssignmentsByTeacher(teacherId, status, courseId, keyword);
        return Result.success(assignments);
    }

    /**
     * 获取作业提交记录
     */
    @GetMapping("/{id}/submissions")
    @Operation(summary = "获取作业提交列表", description = "获取指定作业的提交记录")
    @RequiresPermissions("course:assignment:list")
    public Result<List<SubmissionVO>> getSubmissionsByAssignment(
            @PathVariable("id") Long assignmentId,
            @Parameter(description = "状态筛选: pending, graded, all") @RequestParam(required = false, defaultValue = "all") String status) {
        List<SubmissionVO> submissions = assignmentService.getSubmissionsByAssignment(assignmentId, status);
        return Result.success(submissions);
    }

    /**
     * 获取提交详情
     */
    @GetMapping("/submission/{id}")
    @Operation(summary = "获取提交详情", description = "获取指定提交的详细信息")
    @RequiresPermissions("course:assignment:query")
    public Result<SubmissionVO> getSubmissionDetail(@PathVariable("id") Long submissionId) {
        SubmissionVO submission = assignmentService.getSubmissionDetail(submissionId);
        if (submission == null) {
            return Result.fail("提交记录不存在");
        }
        return Result.success(submission);
    }
    
    /**
     * 批改作业
     */
    @PostMapping("/grade")
    @Operation(summary = "批改作业", description = "教师批改学生作业")
    @RequiresPermissions("course:assignment:update")
    public Result<Boolean> gradeSubmission(@RequestBody GradeSubmissionDTO gradeDTO) {
        if (gradeDTO.getId() == null) {
            return Result.fail("提交ID不能为空");
        }
        
        if (gradeDTO.getScore() == null) {
            return Result.fail("分数不能为空");
        }
        
        boolean success = assignmentService.gradeSubmission(gradeDTO);
        return success ? Result.success() : Result.fail("批改失败");
    }

    @PostMapping("/submit")
    @RequiresPermissions("course:assignment:add")
    public Result<Boolean> submitAssignment(@RequestBody SubmitAssignmentDTO submitAssignmentDTO) {
        AssignmentSubmission submission = new AssignmentSubmission();
        BeanUtils.copyProperties(submitAssignmentDTO, submission);
        submission.setSubmitTime(LocalDateTime.now());
        assignmentSubmissionMapper.insert(submission);
        return Result.success(true);
    }

    @GetMapping
    public Result<List<AssignmentForStudentVO>> getStudentAssignment(
            @RequestParam Long courseId,
            @RequestParam Long studentId){
        return Result.success(assignmentService.getAssignmentsForStudent(courseId, studentId));
    }
} 