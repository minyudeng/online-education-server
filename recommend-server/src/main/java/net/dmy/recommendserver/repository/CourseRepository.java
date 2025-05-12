package net.dmy.recommendserver.repository;

import net.dmy.recommendserver.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 课程数据访问接口
 */
@Mapper
public interface CourseRepository {
    
    /**
     * 查询所有已发布的课程
     */
    @Select("SELECT * FROM course WHERE status = 2 AND is_deleted = 0")
    List<Course> findAllPublishedCourses();
    
    /**
     * 根据ID查询课程
     */
    @Select("SELECT * FROM course WHERE id = #{id} AND is_deleted = 0")
    Course findById(@Param("id") Long id);
    
    /**
     * 根据分类ID查询课程列表
     */
    @Select("SELECT * FROM course WHERE category_id = #{categoryId} AND status = 2 AND is_deleted = 0")
    List<Course> findByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 根据关键词搜索课程
     */
    @Select("SELECT * FROM course WHERE (title LIKE CONCAT('%',#{keyword},'%') OR description LIKE CONCAT('%',#{keyword},'%')) AND status = 2 AND is_deleted = 0")
    List<Course> findByKeyword(@Param("keyword") String keyword);
    
    /**
     * 获取用户已选修的课程
     */
    @Select("SELECT c.* FROM course c JOIN course_enrollment e ON c.id = e.course_id WHERE e.user_id = #{userId} AND e.status = 0 AND c.is_deleted = 0")
    List<Course> findEnrolledCoursesByUserId(@Param("userId") Long userId);
} 