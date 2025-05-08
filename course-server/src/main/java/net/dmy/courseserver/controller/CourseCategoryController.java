package net.dmy.courseserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.Result;
import net.dmy.courseserver.model.entity.CourseCategory;
import net.dmy.courseserver.service.CourseCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程分类控制器
 * @author dmy
 */
@RestController
@RequestMapping("/course/categories")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "课程分类接口", description = "提供课程分类管理相关功能")
public class CourseCategoryController {

    private final CourseCategoryService categoryService;

    /**
     * 获取所有课程分类（树形结构）
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树", description = "以树形结构获取所有课程分类")
    @RequiresPermissions("course:category:list")
    public Result<List<CourseCategory>> getCategoryTree() {
        List<CourseCategory> categoryTree = categoryService.getTreeList();
        return Result.success(categoryTree);
    }

    /**
     * 获取子分类列表
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "获取子分类", description = "获取指定父分类下的所有子分类")
    @RequiresPermissions("course:category:list")
    public Result<List<CourseCategory>> getChildCategories(@PathVariable Long parentId) {
        List<CourseCategory> children = categoryService.getChildCategories(parentId);
        return Result.success(children);
    }

    /**
     * 获取单个分类详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "根据ID获取课程分类详情")
    @RequiresPermissions("course:category:query")
    public Result<CourseCategory> getCategoryById(@PathVariable Long id) {
        CourseCategory category = categoryService.getById(id);
        if (category != null) {
            return Result.success(category);
        } else {
            return Result.fail("分类不存在");
        }
    }

    /**
     * 添加课程分类
     */
    @PostMapping
    @Operation(summary = "添加分类", description = "创建新的课程分类")
    @RequiresPermissions("course:category:add")
    public Result<CourseCategory> addCategory(@RequestBody CourseCategory category) {
        try {
            boolean success = categoryService.addCategory(category);
            if (success) {
                return Result.success(category);
            } else {
                return Result.fail("分类添加失败");
            }
        } catch (Exception e) {
            log.error("添加课程分类失败", e);
            return Result.fail("添加分类时出现错误: " + e.getMessage());
        }
    }

    /**
     * 更新课程分类
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "更新现有课程分类")
    @RequiresPermissions("course:category:update")
    public Result<Boolean> updateCategory(
            @PathVariable Long id,
            @RequestBody CourseCategory category) {
        
        // 确保ID一致
        category.setId(id);
        
        try {
            boolean success = categoryService.updateCategory(category);
            if (success) {
                return Result.success(true);
            } else {
                return Result.fail("分类更新失败");
            }
        } catch (Exception e) {
            log.error("更新课程分类失败", e);
            return Result.fail("更新分类时出现错误: " + e.getMessage());
        }
    }

    /**
     * 删除课程分类
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "删除指定ID的课程分类")
    @RequiresPermissions("course:category:delete")
    public Result<Boolean> deleteCategory(@PathVariable Long id) {
        // 检查是否有子分类
        if (categoryService.hasChildren(id)) {
            return Result.fail("该分类下存在子分类，无法删除");
        }
        
        try {
            boolean success = categoryService.deleteCategory(id);
            if (success) {
                return Result.success(true);
            } else {
                return Result.fail("分类删除失败");
            }
        } catch (Exception e) {
            log.error("删除课程分类失败", e);
            return Result.fail("删除分类时出现错误: " + e.getMessage());
        }
    }
} 