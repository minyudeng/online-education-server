package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.dmy.courseserver.model.entity.CourseReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 课程评价Mapper接口
 * 
 * @author dmy
 */
@Mapper
public interface CourseReviewMapper extends BaseMapper<CourseReview> {

    /**
     * 根据课程ID查询评价列表
     *
     * @param page 分页参数
     * @param courseId 课程ID
     * @return 评价分页列表
     */
    IPage<CourseReview> selectReviewsByCourseId(Page<CourseReview> page, @Param("courseId") Long courseId);
    
    /**
     * 计算课程平均评分
     *
     * @param courseId 课程ID
     * @return 平均评分
     */
    Double calculateAvgRating(@Param("courseId") Long courseId);
} 