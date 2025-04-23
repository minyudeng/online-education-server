package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.dto.CourseReviewDTO;
import net.dmy.courseserver.model.entity.CourseReview;

/**
 * 课程评价服务接口
 * 
 * @author dmy
 */
public interface CourseReviewService extends IService<CourseReview> {

    /**
     * 创建评价
     *
     * @param reviewDTO 评价DTO
     * @return 评价ID
     */
    Long createReview(CourseReviewDTO reviewDTO);
    
    /**
     * 删除评价
     *
     * @param reviewId 评价ID
     * @param userId 用户ID（用于权限验证）
     * @return 是否成功
     */
    boolean removeReviewById(Long reviewId, Long userId);
    
    /**
     * 更新评价状态
     *
     * @param reviewId 评价ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateReviewStatus(Long reviewId, Integer status);
    
    /**
     * 分页查询课程评价
     *
     * @param page 分页参数
     * @param courseId 课程ID
     * @return 评价分页列表
     */
    IPage<CourseReview> pageReviewsByCourseId(Page<CourseReview> page, Long courseId);
    
    /**
     * 获取课程平均评分
     *
     * @param courseId 课程ID
     * @return 平均评分
     */
    Double getAvgRatingByCourseId(Long courseId);
    
    /**
     * 检查用户是否已评价课程
     *
     * @param courseId 课程ID
     * @param userId 用户ID
     * @return 是否已评价
     */
    boolean checkUserReviewed(Long courseId, Long userId);
} 