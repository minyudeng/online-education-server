package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.vo.CourseDetailVO;
import net.dmy.courseserver.model.vo.CoursePageVO;

/**
 * 课程服务接口
 * 
 * @author dmy
 */
public interface CourseService extends IService<Course> {

    /**
     * 创建课程
     *
     * @param courseDTO 课程DTO
     * @return 课程ID
     */
    Long createCourse(CourseDTO courseDTO, HttpServletRequest request);
    
    /**
     * 更新课程
     *
     * @param courseDTO 课程DTO
     * @return 是否成功
     */
    boolean updateCourse(CourseDTO courseDTO);
    
    /**
     * 发布课程
     *
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean publishCourse(Long courseId);
    
    /**
     * 下架课程
     *
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean offlineCourse(Long courseId);
    
    /**
     * 根据ID获取课程详情
     *
     * @param courseId 课程ID
     * @param userId 当前用户ID，用于判断是否收藏
     * @return 课程详情
     */
    CourseDetailVO getCourseDetail(Long courseId, Long userId);
    
    /**
     * 分页查询课程列表
     *
     * @param page 分页参数
     * @param categoryId 分类ID
     * @param keyword 关键字
     * @param teacherId 教师ID
     * @param status 状态
     * @return 课程分页列表
     */
    IPage<CoursePageVO> pageCourses(Page<CoursePageVO> page, Long categoryId, String keyword, Long teacherId, Integer status);
    
    /**
     * 删除课程
     *
     * @param courseId 课程ID
     * @return 是否成功
     */
    boolean removeCourseById(Long courseId);
    
    /**
     * 更新课程学习人数
     *
     * @param courseId 课程ID
     * @param count 增加数量
     * @return 是否成功
     */
    boolean updateLearningCount(Long courseId, int count);
} 