package net.dmy.recommendserver.service;

import net.dmy.common.pojo.dto.RecommendCourseDTO;

import java.util.List;

/**
 * 课程推荐服务接口
 */
public interface RecommendService {
    
    /**
     * 根据课程ID获取相似课程推荐
     * @param courseId 课程ID
     * @param limit 限制返回数量
     * @return 推荐课程列表
     */
    List<RecommendCourseDTO> getSimilarCourses(Long courseId, int limit);
    
    /**
     * 根据关键词获取相关课程推荐
     * @param keyword 关键词
     * @param limit 限制返回数量
     * @return 推荐课程列表
     */
    List<RecommendCourseDTO> getRecommendationsByKeyword(String keyword, int limit);
    
    /**
     * 根据用户兴趣获取个性化推荐
     * @param userId 用户ID
     * @param limit 限制返回数量
     * @return 推荐课程列表
     */
    List<RecommendCourseDTO> getPersonalizedRecommendations(Long userId, int limit);
} 