package net.dmy.courseserver.controller;

import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.model.entity.LearningProgress;
import net.dmy.courseserver.model.vo.LearningVO;
import net.dmy.courseserver.service.LearningProgressService;
import org.springframework.web.bind.annotation.*;

/**
 * 学习进度控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course/progress")
@RequiredArgsConstructor
public class LearningProgressController {

	private final LearningProgressService learningProgressService;

	private final JwtUtil jwtUtil;

	/**
	 * 获取学习进度
	 * @param courseId 课程ID
	 * @param sectionId 小节ID
	 * @return 学习进度
	 */
	@GetMapping("/get")
	public Result<LearningProgress> getProgress(@RequestParam Long courseId, @RequestParam Long sectionId,
			HttpServletRequest request) {

		Long userId = jwtUtil.getCurrentUser(request).getId();
		LearningProgress progress = learningProgressService.getProgress(userId, courseId, sectionId);
		return Result.success(progress);
	}

	/**
	 * 保存学习进度
	 * @param learningProgress 学习进度
	 * @return 操作结果
	 */
	@PostMapping("/save")
	public Result<Boolean> saveProgress(@RequestBody LearningProgress learningProgress, HttpServletRequest request) {
		// 设置当前用户ID
		Long userId = jwtUtil.getCurrentUser(request).getId();
		learningProgress.setUserId(userId);

		boolean result = learningProgressService.saveProgress(learningProgress);
		return Result.success(result);
	}

	/**
	 * 获取课程学习进度列表
	 * @param courseId 课程ID
	 * @return 学习进度列表
	 */
	@GetMapping("/list")
	public Result<LearningProgress[]> getProgressByCourse(@RequestParam Long courseId, HttpServletRequest request) {
		Long userId = jwtUtil.getCurrentUser(request).getId();
		LearningProgress[] progressList = learningProgressService.getProgressByCourse(userId, courseId);
		return Result.success(progressList);
	}

	/**
	 * 计算课程总体进度
	 * @param courseId 课程ID
	 * @return 进度百分比
	 */
	@GetMapping("/calculate")
	public Result<Integer> calculateCourseProgress(@RequestParam Long courseId, HttpServletRequest request) {
		Long userId = jwtUtil.getCurrentUser(request).getId();
		int progress = learningProgressService.calculateCourseProgress(userId, courseId);
		return Result.success(progress);
	}

	/**
	 * 标记小节为已完成
	 * @param courseId 课程ID
	 * @param sectionId 小节ID
	 * @return 操作结果
	 */
	@PostMapping("/complete")
	public Result<Boolean> markSectionCompleted(@RequestParam Long courseId, @RequestParam Long sectionId,
			HttpServletRequest request) {

		Long userId = jwtUtil.getCurrentUser(request).getId();
		boolean result = learningProgressService.markSectionCompleted(userId, courseId, sectionId);
		return Result.success(result);
	}

	/**
	 * 分页获取学生的学习记录列表
	 * @param pageNum 页码，默认为1
	 * @param pageSize 每页大小，默认为10
	 * @return 分页的学习记录列表
	 */
	@GetMapping("/progress/list")
	public Result<PageInfo<LearningVO>> getLearningVOList(
			@RequestParam(defaultValue = "1") Integer pageNum, 
			@RequestParam(defaultValue = "10") Integer pageSize, 
			HttpServletRequest request) {
		
		// 获取当前用户ID
		Long userId = jwtUtil.getCurrentUser(request).getId();
		
		// 调用服务获取分页的学习进度列表
		PageInfo<LearningVO> pageInfo = learningProgressService.getLearningVOList(userId, pageNum, pageSize);
		
		return Result.success(pageInfo);
	}

}