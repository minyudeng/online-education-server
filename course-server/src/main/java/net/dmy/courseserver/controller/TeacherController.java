package net.dmy.courseserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教师控制器
 * 
 * @author dmy
 */
@RestController
@RequestMapping("/teacher")
@Tag(name = "教师管理接口", description = "提供教师信息的增删改查等功能")
@Slf4j
public class TeacherController {
    
    @Autowired
    private TeacherService teacherService;
    
    /**
     * 创建教师信息
     */
    @PostMapping
    @Operation(summary = "创建教师信息", description = "创建新的教师信息")
    public Result<Long> createTeacher(@RequestBody Teacher teacher) {
        Long teacherId = teacherService.createTeacher(teacher);
        return Result.success(teacherId);
    }
    
    /**
     * 更新教师信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新教师信息", description = "更新已有的教师信息")
    public Result<Boolean> updateTeacher(@PathVariable("id") Long id, @RequestBody Teacher teacher) {
        teacher.setId(id);
        boolean result = teacherService.updateTeacher(teacher);
        
        if (result) {
            return Result.success();
        } else {
            return Result.fail("更新教师信息失败");
        }
    }
    
    /**
     * 根据ID获取教师详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取教师详情", description = "根据教师ID获取教师详细信息")
    public Result<Teacher> getTeacherDetail(@PathVariable("id") Long id) {
        Teacher teacher = teacherService.getTeacherDetail(id);
        
        if (teacher != null) {
            return Result.success(teacher);
        } else {
            return Result.fail("教师不存在");
        }
    }
    
    /**
     * 分页查询教师列表
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询教师列表", description = "分页查询教师列表，支持多条件筛选")
    public Result<IPage<Teacher>> pageTeachers(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "教师姓名") @RequestParam(required = false) String name,
            @Parameter(description = "职称") @RequestParam(required = false) Integer title,
            @Parameter(description = "专业领域") @RequestParam(required = false) String expertise) {
        
        Page<Teacher> page = new Page<>(current, size);
        IPage<Teacher> result = teacherService.pageTeachers(page, name, title, expertise);
        
        return Result.success(result);
    }
    
    /**
     * 根据用户ID获取教师信息
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "根据用户ID获取教师信息", description = "根据用户ID获取关联的教师信息")
    public Result<Teacher> getTeacherByUserId(@PathVariable("userId") Long userId) {
        Teacher teacher = teacherService.getTeacherByUserId(userId);
        
        if (teacher != null) {
            return Result.success(teacher);
        } else {
            return Result.fail("该用户不是教师或教师信息不存在");
        }
    }
    
    /**
     * 删除教师信息
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除教师信息", description = "根据ID删除教师信息")
    public Result<Boolean> removeTeacher(@PathVariable("id") Long id) {
        boolean result = teacherService.removeTeacherById(id);
        
        if (result) {
            return Result.success();
        } else {
            return Result.fail("删除教师信息失败");
        }
    }
} 