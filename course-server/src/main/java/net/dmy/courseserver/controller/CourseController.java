package net.dmy.courseserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.ApiResponse;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.mapper.CourseEnrollmentMapper;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.CourseEnrollment;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.model.vo.*;
import net.dmy.courseserver.mq.RocketMQProducer;
import net.dmy.courseserver.schedule.CourseEsScheduledTask;
import net.dmy.courseserver.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 课程控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course")
@Tag(name = "课程管理接口", description = "提供课程的增删改查等功能")
@RequiredArgsConstructor
@Slf4j
public class CourseController {

	private final CourseService courseService;
	private final CourseEnrollmentMapper courseEnrollmentMapper;
	private final JwtUtil jwtUtil;
	
	@Autowired
	private CourseEsScheduledTask courseEsTask;
	@Autowired
	private RocketMQProducer rocketMQProducer;

	/**
	 * 创建课程
	 */
	@PostMapping
	@Operation(summary = "创建课程", description = "创建一个新课程，初始状态为草稿")
	@RequiresPermissions("system:course:add")
	public Result<Long> createCourse(@RequestBody CourseDTO courseDTO, HttpServletRequest request) {
		Long courseId = courseService.createCourse(courseDTO, request);
		return Result.success(courseId);
	}

	/**
	 * 更新课程
	 */
	@PutMapping()
	@RequiresPermissions("system:course:update")
	@Operation(summary = "更新课程", description = "更新课程信息")
	public Result<Boolean> updateCourse(@RequestBody CourseDTO courseDTO, HttpServletRequest request) {
		boolean result = courseService.updateCourse(courseDTO, request);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("更新课程失败");
		}
	}

	/**
	 * 获取课程详情
	 */
	@GetMapping("/{id}")
	@RequiresPermissions("system:course:query")
	@Operation(summary = "获取课程详情", description = "根据课程ID获取课程详细信息")
	public Result<CourseDetailVO> getCourseDetail(@PathVariable("id") Long id,
			@Parameter(description = "当前用户ID") @RequestParam(required = false) Long userId) {

		CourseDetailVO course = courseService.getCourseDetail(id, userId);

		if (course != null) {
			return Result.success(course);
		}
		else {
			return Result.fail("课程不存在");
		}
	}

	/**
	 * 分页查询课程列表
	 */
	@GetMapping("/list")
	@Operation(summary = "分页查询课程列表", description = "分页查询课程列表，支持多条件筛选")
	@RequiresPermissions("system:course:list")
	public Result<PageInfo<CoursePageVO>> pageCourses(
			@Parameter(description = "页码") @RequestParam(defaultValue = "1") int current,
			@Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
			@Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
			@Parameter(description = "关键字") @RequestParam(required = false) String keyword,
			@Parameter(description = "教师ID") @RequestParam(required = false) Long teacherId,
			@Parameter(description = "课程状态") @RequestParam(required = false) Integer status,
			HttpServletRequest request) {

		PageInfo<CoursePageVO> result = courseService.pageCourses(current, size, categoryId, keyword, teacherId, status,
				request);

		return Result.success(result);
	}

	/**
	 * 删除课程
	 */
	@DeleteMapping("/{id}")
	@Operation(summary = "删除课程", description = "删除课程及其关联的章节、小节、附件")
	@RequiresPermissions("system:course:delete")
	public Result<Boolean> removeCourse(@PathVariable("id") Long id) {
		boolean result = courseService.removeCourseById(id);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("删除课程失败");
		}
	}

	/**
	 * 获取课程状态列表
	 */
	@GetMapping("/status-list")
	@Operation(summary = "获取课程状态列表", description = "获取所有课程状态")
	@RequiresPermissions("system:course:list")
	public ApiResponse<CourseStatusEnum[]> getCourseStatusList() {
		return ApiResponse.success(CourseStatusEnum.values());
	}

	/**
	 * 获取课程数据 -- for 前端展示
	 */
	@GetMapping("/courseData/{courseId}")
	@RequiresPermissions("system:course:query")
	public Result<CourseDataVo> getCourseData(@PathVariable Long courseId) {
		return Result.success(courseService.getCourseVoById(courseId));
	}

	/**
	 * 判断学生是否选课
	 */
	@GetMapping("/is_enrollment")
	public Result<Boolean> isEnrollment(@RequestParam Long courseId, @RequestParam Long userId) {
		Boolean result = courseService.isEnrolled(courseId, userId);
		return Result.success(result);
	}

	/**
	 * 学生选课
	 */
	@PostMapping("/enrollment/{courseId}")
	public Result<Boolean> enrollment(@PathVariable Long courseId, HttpServletRequest request,
									  @RequestParam(required = false) Long paymentId,
									  @RequestParam(required = false) String expiryTime) {
		Long userId = jwtUtil.getCurrentUser(request).getId();
		if (courseService.isEnrolled(courseId, userId)) {
			return Result.success(true);
		}
		Boolean result = courseService.enrollCourse(courseId, userId, paymentId, expiryTime);
		return Result.success(result);
	}

	/**
	 * 学生选课
	 */
	@PostMapping("/internal/enrollment/{courseId}")
	public Result<Boolean> internalEnrollment(@PathVariable Long courseId, HttpServletRequest request,
									  @RequestParam(required = false) Long paymentId,
									  @RequestParam(required = false) String expiryTime) {
		Long userId = jwtUtil.getCurrentUser(request).getId();
		if (courseService.isEnrolled(courseId, userId)) {
			return Result.success(true);
		}
		Boolean result = courseService.enrollCourse(courseId, userId, paymentId, expiryTime);
		return Result.success(result);
	}



	/**
	 * 获取课程卡片列表
	 */
	@GetMapping("/card-list")
	@Operation(summary = "课程卡片列表", description = "获取适用于前端卡片展示的课程列表，包含简化信息")
	public Result<PageInfo<CourseCardVO>> courseCardList(
			@Parameter(description = "页码") @RequestParam(defaultValue = "1") int current,
			@Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
			@Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
			@Parameter(description = "关键字") @RequestParam(required = false) String keyword,
			@Parameter(description = "难度等级") @RequestParam(required = false) Integer level,
			@Parameter(description = "排序方式") @RequestParam(required = false) String sortBy) {

		PageInfo<CourseCardVO> result = courseService.getCourseCardList(current, size, categoryId, 
				keyword, level, sortBy);
		rocketMQProducer.sendMessage("test-topic", "Hello World");
		return Result.success(result);
	}

	@GetMapping("/course-show")
	@Operation(summary = "获取课程展示数据", description = "获取适用于前端课程详情页展示的课程数据")
	public Result<CourseShowVO> getCourseShow(
			@Parameter(description = "课程ID") @RequestParam Long courseId, HttpServletRequest request) {
		return Result.success(courseService.getCourseShow(courseId, jwtUtil.getCurrentUser(request).getId()));
	}

	/**
	 * 获得推荐课程
	 */
	@GetMapping("/recommend/card-list")
	public Result<List<CourseCardVO>> getRecommendCourseCardList(HttpServletRequest request){
		Long userId = jwtUtil.getCurrentUser(request).getId();
		List<CourseCardVO> list = courseService.getRecommendCourseCardList(userId);
		return Result.success(list);
	}

	/**
	 * 重建Elasticsearch索引
	 */
	@PostMapping("/rebuild-index")
	@Operation(summary = "重建Elasticsearch索引", description = "清空并重新同步所有已发布课程到Elasticsearch")
	public Result<Boolean> rebuildIndex() {
		try {
			boolean result = courseEsTask.manualSyncCourses();
			if (result) {
				return Result.success();
			} else {
				return Result.fail("重建索引失败");
			}
		} catch (Exception e) {
			log.error("手动触发ES索引重建失败", e);
			return Result.fail("重建索引失败: " + e.getMessage());
		}
	}

	/**
	 * 同步单个课程到Elasticsearch
	 */
	@PostMapping("/sync-course/{courseId}")
	@Operation(summary = "同步单个课程到Elasticsearch", description = "将指定课程同步到Elasticsearch索引")
	public Result<Boolean> syncCourseToEs(@PathVariable Long courseId) {
		// 为了保持API兼容性，调用总体同步
		try {
			boolean result = courseEsTask.manualSyncCourses();
			if (result) {
				return Result.success();
			} else {
				return Result.fail("同步失败");
			}
		} catch (Exception e) {
			log.error("同步课程到Elasticsearch失败", e);
			return Result.fail("同步失败: " + e.getMessage());
		}
	}

}