package net.dmy.courseserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.service.CourseSectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 课程小节控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course/section")
@Tag(name = "课程小节管理接口", description = "提供课程小节的增删改查等功能")
@Slf4j
public class CourseSectionController {

	@Autowired
	private CourseSectionService courseSectionService;
	@Autowired
    private JwtUtil jwtUtil;

	/**
	 * 创建小节
	 */
	@PostMapping
	@Operation(summary = "创建小节", description = "为章节创建一个新小节")
	@RequiresPermissions("course:section:add")
	public Result<Long> createSection(@RequestBody CourseSectionDTO sectionDTO) {
		courseSectionService.createSection(sectionDTO);
		return Result.success();
	}

	/**
	 * 更新小节
	 */
	@PutMapping("/{id}")
	@Operation(summary = "更新小节", description = "更新小节信息")
	@RequiresPermissions("course:section:update")
	public Result<Boolean> updateSection(@PathVariable("id") Long id, @RequestBody CourseSectionDTO sectionDTO) {
		sectionDTO.setId(id);
		boolean result = courseSectionService.updateSection(sectionDTO);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("更新小节失败");
		}
	}

	/**
	 * 更新小节视频url
	 */
	@PutMapping("/url")
	@Operation(summary = "更新小节视频url", description = "更新小节视频url")
	@RequiresPermissions("course:section:update")
	public Result<Boolean> updateSectionUrl(@RequestBody CourseSectionDTO sectionDTO) {
		courseSectionService.updateSectionUrl(sectionDTO);
		return Result.success();
	}

	/**
	 * 获取小节详情
	 */
	@GetMapping("/{id}")
	@Operation(summary = "获取小节详情", description = "根据小节ID获取小节详细信息及其附件")
	@RequiresPermissions("course:section:query")
	public Result<CourseSectionDTO> getSectionDetail(@PathVariable("id") Long id) {
		CourseSectionDTO section = courseSectionService.getSectionById(id);

		if (section != null) {
			return Result.success(section);
		}
		else {
			return Result.fail("小节不存在");
		}
	}

	/**
	 * 删除小节
	 */
	@DeleteMapping("/{id}")
	@Operation(summary = "删除小节", description = "删除小节及其关联的附件")
	@RequiresPermissions("course:section:delete")
	public Result<Boolean> removeSection(@PathVariable("id") Long id) {
		boolean result = courseSectionService.removeSectionById(id);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("删除小节失败");
		}
	}

	/**
	 * 获取章节的小节列表
	 */
	@GetMapping("/list/{chapterId}")
	@Operation(summary = "获取章节的小节列表", description = "根据章节ID获取小节列表")
	@RequiresPermissions("course:section:query")
	public Result<List<CourseSectionDTO>> getSectionList(@PathVariable("chapterId") Long chapterId) {
		List<CourseSectionDTO> sections = courseSectionService.getSectionsByChapterId(chapterId);
		return Result.success(sections);
	}

	/**
	 * 排序小节
	 */
	@PutMapping("/{id}/sort")
	@Operation(summary = "排序小节", description = "设置小节的排序值")
	@RequiresPermissions("course:section:query")
	public Result<Boolean> sortSection(@PathVariable("id") Long id, @RequestParam("sort") Integer sort) {
		boolean result = courseSectionService.sortSection(id, sort);

		if (result) {
			return Result.success();
		}
		else {
			return Result.fail("设置小节排序失败");
		}
	}

	/**
	 * 删除小节视频
	 */
	@DeleteMapping("/video/{id}")
	public Result<Boolean> deleteSectionVideo(@PathVariable("id") Long id, HttpServletRequest request){
		Long userId = jwtUtil.getCurrentUser(request).getId();
		return Result.success(courseSectionService.delSectionVideo(id, userId));
	}

}