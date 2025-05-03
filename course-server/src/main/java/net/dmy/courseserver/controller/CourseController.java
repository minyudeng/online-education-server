package net.dmy.courseserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.ApiResponse;
import net.dmy.common.response.Result;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.model.vo.CourseDataVo;
import net.dmy.courseserver.model.vo.CourseDetailVO;
import net.dmy.courseserver.model.vo.CoursePageVO;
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

/**
 * 课程控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course")
@Tag(name = "课程管理接口", description = "提供课程的增删改查等功能")
@Slf4j
public class CourseController {

	@Autowired
	private CourseService courseService;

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
	@Operation(summary = "更新课程", description = "更新课程信息，草稿状态可以修改所有字段，已发布状态只能修改部分字段")
	public Result<Boolean> updateCourse(@RequestBody CourseDTO courseDTO) {
		boolean result = courseService.updateCourse(courseDTO);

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
	public Result<IPage<CoursePageVO>> pageCourses(
			@Parameter(description = "页码") @RequestParam(defaultValue = "1") long current,
			@Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
			@Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
			@Parameter(description = "关键字") @RequestParam(required = false) String keyword,
			@Parameter(description = "教师ID") @RequestParam(required = false) Long teacherId,
			@Parameter(description = "课程状态") @RequestParam(required = false) Integer status) {

		Page<CoursePageVO> page = new Page<>(current, size);
		IPage<CoursePageVO> result = courseService.pageCourses(page, categoryId, keyword, teacherId, status);

		return Result.success(result);
	}

	/**
	 * 发布课程
	 */
	@PutMapping("/{id}/publish")
	@Operation(summary = "发布课程", description = "将课程从草稿状态变为已发布状态")
	@RequiresPermissions("system:course:update")
	public Result<Boolean> publishCourse(@PathVariable("id") Long id) {
		boolean result = courseService.publishCourse(id);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("发布课程失败，请确保课程包含至少一个章节和小节");
		}
	}

	/**
	 * 下架课程
	 */
	@PutMapping("/{id}/offline")
	@RequiresPermissions("system:course:update")
	@Operation(summary = "下架课程", description = "将课程从已发布状态变为已下架状态")
	public Result<Boolean> offlineCourse(@PathVariable("id") Long id) {
		boolean result = courseService.offlineCourse(id);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("下架课程失败");
		}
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

}