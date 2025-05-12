package net.dmy.recommendserver.controller;

import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.common.pojo.dto.RecommendCourseDTO;
import net.dmy.recommendserver.service.RecommendService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程推荐控制器
 */
@RestController
@RequestMapping("/recommend/internal")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;
    
    /**
     * 获取与指定课程相似的课程
     */
    @GetMapping("/similar/{courseId}")
    public Result<List<RecommendCourseDTO>> getSimilarCourses(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "3") int limit) {
        return Result.success(recommendService.getSimilarCourses(courseId, limit));
    }
    
    /**
     * 根据关键词获取推荐课程
     */
    @GetMapping("/keyword")
    public Result<List<RecommendCourseDTO>> getRecommendationsByKeyword(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "3") int limit) {
        return Result.success(recommendService.getRecommendationsByKeyword(keyword, limit));
    }
    
    /**
     * 获取个性化推荐课程
     */
    @GetMapping("/personalized/{userId}")
    public Result<List<RecommendCourseDTO>> getPersonalizedRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "3") int limit) {
        return Result.success(recommendService.getPersonalizedRecommendations(userId, limit));
    }
} 