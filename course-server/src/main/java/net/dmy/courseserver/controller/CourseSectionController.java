package net.dmy.courseserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.ApiResponse;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.service.CourseSectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程小节控制器
 * 
 * @author dmy
 */
@RestController
@RequestMapping("/course/section")
@Tag(name = "课程小节管理接口", description = "提供课程小节的增删改查等功能")
@Slf4j
public class CourseSectionController {
    
    @Autowired
    private CourseSectionService courseSectionService;
    
    /**
     * 创建小节
     */
    @PostMapping
    @Operation(summary = "创建小节", description = "为章节创建一个新小节")
    public ApiResponse<Long> createSection(@RequestBody CourseSectionDTO sectionDTO) {
        Long sectionId = courseSectionService.createSection(sectionDTO);
        return ApiResponse.success("创建小节成功", sectionId);
    }
    
    /**
     * 更新小节
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新小节", description = "更新小节信息")
    public ApiResponse<Boolean> updateSection(@PathVariable("id") Long id, @RequestBody CourseSectionDTO sectionDTO) {
        sectionDTO.setId(id);
        boolean result = courseSectionService.updateSection(sectionDTO);
        
        if (result) {
            return ApiResponse.success("更新小节成功", true);
        } else {
            return ApiResponse.error("更新小节失败");
        }
    }
    
    /**
     * 获取小节详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取小节详情", description = "根据小节ID获取小节详细信息及其附件列表")
    public ApiResponse<CourseSectionDTO> getSectionDetail(@PathVariable("id") Long id) {
        CourseSectionDTO section = courseSectionService.getSectionById(id);
        
        if (section != null) {
            return ApiResponse.success(section);
        } else {
            return ApiResponse.error("小节不存在");
        }
    }
    
    /**
     * 删除小节
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除小节", description = "删除小节及其关联的附件")
    public ApiResponse<Boolean> removeSection(@PathVariable("id") Long id) {
        boolean result = courseSectionService.removeSectionById(id);
        
        if (result) {
            return ApiResponse.success("删除小节成功", true);
        } else {
            return ApiResponse.error("删除小节失败");
        }
    }
    
    /**
     * 获取章节的小节列表
     */
    @GetMapping("/list/{chapterId}")
    @Operation(summary = "获取章节的小节列表", description = "根据章节ID获取小节列表")
    public ApiResponse<List<CourseSectionDTO>> getSectionList(@PathVariable("chapterId") Long chapterId) {
        List<CourseSectionDTO> sections = courseSectionService.getSectionsByChapterId(chapterId);
        return ApiResponse.success(sections);
    }
    
    /**
     * 排序小节
     */
    @PutMapping("/{id}/sort")
    @Operation(summary = "排序小节", description = "设置小节的排序值")
    public ApiResponse<Boolean> sortSection(@PathVariable("id") Long id, @RequestParam("sort") Integer sort) {
        boolean result = courseSectionService.sortSection(id, sort);
        
        if (result) {
            return ApiResponse.success("设置小节排序成功", true);
        } else {
            return ApiResponse.error("设置小节排序失败");
        }
    }
    
    /**
     * 设置小节免费状态
     */
    @PutMapping("/{id}/free-status")
    @Operation(summary = "设置小节免费状态", description = "设置小节是否免费")
    public ApiResponse<Boolean> setFreeStatus(@PathVariable("id") Long id, @RequestParam("isFree") Integer isFree) {
        boolean result = courseSectionService.setFreeStatus(id, isFree);
        
        if (result) {
            return ApiResponse.success("设置小节免费状态成功", true);
        } else {
            return ApiResponse.error("设置小节免费状态失败");
        }
    }
} 