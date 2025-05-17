package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.dto.CourseStudentDTO;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.vo.CourseCardVO;
import net.dmy.courseserver.model.vo.CourseDataVo;
import net.dmy.courseserver.model.vo.CourseDetailVO;
import net.dmy.courseserver.model.vo.CoursePageVO;
import net.dmy.courseserver.model.vo.CourseShowVO;

import java.util.List;

/**
 * 课程服务接口
 *
 * @author dmy
 */
public interface CourseService extends IService<Course> {

	/**
	 * 创建课程
	 * @param courseDTO 课程DTO
	 * @return 课程ID
	 */
	Long createCourse(CourseDTO courseDTO, HttpServletRequest request);

	/**
	 * 更新课程
	 * @param courseDTO 课程DTO
	 * @return 是否成功
	 */
	boolean updateCourse(CourseDTO courseDTO, HttpServletRequest request);

	/**
	 * 根据ID获取课程详情
	 * @param courseId 课程ID
	 * @param userId 当前用户ID，用于判断是否收藏
	 * @return 课程详情
	 */
	CourseDetailVO getCourseDetail(Long courseId, Long userId);

	/**
	 * 分页查询课程列表
	 * @param current 当前页码
	 * @param size 每页大小
	 * @param categoryId 分类ID
	 * @param keyword 关键字
	 * @param teacherId 教师ID
	 * @param status 状态
	 * @return 课程分页列表
	 */
	PageInfo<CoursePageVO> pageCourses(int current, int size, Long categoryId, String keyword, Long teacherId,
			Integer status, HttpServletRequest request);

	/**
	 * 删除课程
	 * @param courseId 课程ID
	 * @return 是否成功
	 */
	boolean removeCourseById(Long courseId);

	/**
	 * 更新课程学习人数
	 * @param courseId 课程ID
	 * @param count 增加数量
	 * @return 是否成功
	 */
	boolean updateLearningCount(Long courseId, int count);

	CourseDataVo getCourseVoById(Long courseId);


	/**
	 * 获取课程卡片列表
	 * @param current 当前页
	 * @param size 每页大小
	 * @param categoryId 分类ID
	 * @param keyword 关键词
	 * @param level 难度等级
	 * @param sortBy 排序方式
	 * @return 分页课程卡片列表
	 */
	PageInfo<CourseCardVO> getCourseCardList(int current, int size, Long categoryId, String keyword, Integer level, String sortBy);

	Boolean isEnrolled(Long courseId, Long userId);

	Boolean enrollCourse(Long courseId, Long userId, Long paymentId, String expiryTime);

	/**
	 * 获取课程展示数据
	 * @param courseId 课程ID
	 * @return 课程展示数据
	 */
	CourseShowVO getCourseShow(Long courseId, Long userId);

    List<CourseCardVO> getRecommendCourseCardList(Long userId);

    List<CourseStudentDTO> getCourseStudents(Long courseId);
}