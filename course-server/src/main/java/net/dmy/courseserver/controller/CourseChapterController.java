package net.dmy.courseserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.ApiResponse;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.service.CourseChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程章节控制器
 * 
 * @author dmy
 */
@RestController
@RequestMapping("/course/chapter")
@Tag(name = "课程章节管理接口", description = "提供课程章节的增删改查等功能")
@Slf4j
public class CourseChapterController {
    
    @Autowired
    private CourseChapterService courseChapterService;
    
    /**
     * 创建章节
     */
    @PostMapping
    @Operation(summary = "创建章节", description = "为课程创建一个新章节")
    public ApiResponse<Long> createChapter(@RequestBody CourseChapterDTO chapterDTO) {
        Long chapterId = courseChapterService.createChapter(chapterDTO);
        return ApiResponse.success("创建章节成功", chapterId);
    }
    
    /**
     * 更新章节
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新章节", description = "更新章节信息")
    public ApiResponse<Boolean> updateChapter(@PathVariable("id") Long id, @RequestBody CourseChapterDTO chapterDTO) {
        chapterDTO.setId(id);
        boolean result = courseChapterService.updateChapter(chapterDTO);
        
        if (result) {
            return ApiResponse.success("更新章节成功", true);
        } else {
            return ApiResponse.error("更新章节失败");
        }
    }
    
    /**
     * 获取章节详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取章节详情", description = "根据章节ID获取章节详细信息及其小节列表")
    public ApiResponse<CourseChapterDTO> getChapterDetail(@PathVariable("id") Long id) {
        CourseChapterDTO chapter = courseChapterService.getChapterById(id);
        
        if (chapter != null) {
            return ApiResponse.success(chapter);
        } else {
            return ApiResponse.error("章节不存在");
        }
    }
    
    /**
     * 删除章节
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除章节", description = "删除章节及其关联的小节")
    public ApiResponse<Boolean> removeChapter(@PathVariable("id") Long id) {
        boolean result = courseChapterService.removeChapterById(id);
        
        if (result) {
            return ApiResponse.success("删除章节成功", true);
        } else {
            return ApiResponse.error("删除章节失败");
        }
    }
    
    /**
     * 获取课程的章节列表
     */
    @GetMapping("/list/{courseId}")
    @Operation(summary = "获取课程的章节列表", description = "根据课程ID获取章节列表")
    public ApiResponse<List<CourseChapterDTO>> getChapterList(@PathVariable("courseId") Long courseId) {
        List<CourseChapterDTO> chapters = courseChapterService.getChaptersByCourseId(courseId);
        return ApiResponse.success(chapters);
    }
    
    /**
     * 排序章节
     */
    @PutMapping("/{id}/sort")
    @Operation(summary = "排序章节", description = "设置章节的排序值")
    public ApiResponse<Boolean> sortChapter(@PathVariable("id") Long id, @RequestParam("sort") Integer sort) {
        boolean result = courseChapterService.sortChapter(id, sort);
        
        if (result) {
            return ApiResponse.success("设置章节排序成功", true);
        } else {
            return ApiResponse.error("设置章节排序失败");
        }
    }
} 