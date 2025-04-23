package net.dmy.courseserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.ApiResponse;
import net.dmy.courseserver.model.dto.CourseReviewDTO;
import net.dmy.courseserver.model.entity.CourseReview;
import net.dmy.courseserver.model.enums.ReviewStatusEnum;
import net.dmy.courseserver.service.CourseReviewService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程评价控制器
 * 
 * @author dmy
 */
@RestController
@RequestMapping("/course/review")
@Tag(name = "课程评价管理接口", description = "提供课程评价的增删改查等功能")
@Slf4j
public class CourseReviewController {
    
    @Autowired
    private CourseReviewService courseReviewService;
    
    /**
     * 创建评价
     */
    @PostMapping
    @Operation(summary = "创建评价", description = "对课程进行评价")
    public ApiResponse<Long> createReview(@RequestBody CourseReviewDTO reviewDTO) {
        // 检查用户是否已评价该课程
        if (courseReviewService.checkUserReviewed(reviewDTO.getCourseId(), reviewDTO.getUserId())) {
            return ApiResponse.error("您已经评价过该课程");
        }
        
        Long reviewId = courseReviewService.createReview(reviewDTO);
        
        if (reviewId != null) {
            return ApiResponse.success("评价成功", reviewId);
        } else {
            return ApiResponse.error("评价失败");
        }
    }
    
    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除评价", description = "删除课程评价")
    public ApiResponse<Boolean> removeReview(
            @PathVariable("id") Long id,
            @Parameter(description = "当前用户ID") @RequestParam("userId") Long userId) {
        
        boolean result = courseReviewService.removeReviewById(id, userId);
        
        if (result) {
            return ApiResponse.success("删除评价成功", true);
        } else {
            return ApiResponse.error("删除评价失败，您只能删除自己的评价");
        }
    }
    
    /**
     * 更新评价状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新评价状态", description = "更新评价的状态（待审核、已发布、已隐藏）")
    public ApiResponse<Boolean> updateReviewStatus(
            @PathVariable("id") Long id,
            @Parameter(description = "评价状态") @RequestParam("status") Integer status) {
        
        // 检查状态值是否有效
        if (ReviewStatusEnum.getByCode(status) == null) {
            return ApiResponse.error("无效的状态值");
        }
        
        boolean result = courseReviewService.updateReviewStatus(id, status);
        
        if (result) {
            return ApiResponse.success("更新评价状态成功", true);
        } else {
            return ApiResponse.error("更新评价状态失败");
        }
    }
    
    /**
     * 分页查询课程评价
     */
    @GetMapping("/list/{courseId}")
    @Operation(summary = "分页查询课程评价", description = "分页查询课程的评价列表")
    public ApiResponse<IPage<CourseReviewDTO>> pageReviews(
            @PathVariable("courseId") Long courseId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size) {
        
        Page<CourseReview> page = new Page<>(current, size);
        IPage<CourseReview> reviewPage = courseReviewService.pageReviewsByCourseId(page, courseId);
        
        // 转换为DTO
        IPage<CourseReviewDTO> result = reviewPage.convert(review -> {
            CourseReviewDTO reviewDTO = new CourseReviewDTO();
            BeanUtils.copyProperties(review, reviewDTO);
            return reviewDTO;
        });
        
        return ApiResponse.success(result);
    }
    
    /**
     * 获取课程平均评分
     */
    @GetMapping("/avg-rating/{courseId}")
    @Operation(summary = "获取课程平均评分", description = "获取课程的平均评分")
    public ApiResponse<Double> getAvgRating(@PathVariable("courseId") Long courseId) {
        Double avgRating = courseReviewService.getAvgRatingByCourseId(courseId);
        return ApiResponse.success(avgRating != null ? avgRating : 0.0);
    }
    
    /**
     * 检查用户是否已评价课程
     */
    @GetMapping("/check")
    @Operation(summary = "检查用户是否已评价课程", description = "检查指定用户是否已评价指定课程")
    public ApiResponse<Boolean> checkUserReviewed(
            @Parameter(description = "课程ID") @RequestParam("courseId") Long courseId,
            @Parameter(description = "用户ID") @RequestParam("userId") Long userId) {
        
        boolean hasReviewed = courseReviewService.checkUserReviewed(courseId, userId);
        return ApiResponse.success(hasReviewed);
    }
    
    /**
     * 获取评价状态列表
     */
    @GetMapping("/status-list")
    @Operation(summary = "获取评价状态列表", description = "获取所有评价状态")
    public ApiResponse<ReviewStatusEnum[]> getReviewStatusList() {
        return ApiResponse.success(ReviewStatusEnum.values());
    }
} 