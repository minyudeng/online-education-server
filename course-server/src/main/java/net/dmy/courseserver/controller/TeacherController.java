package net.dmy.courseserver.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.response.Result;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.model.vo.TeacherVO;
import net.dmy.courseserver.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 教师管理控制器
 *
 * @author dmy
 */
@RestController
@RequestMapping("/course/teacher")
public class TeacherController {

	@Autowired
	private TeacherService teacherService;

	/**
	 * 分页查询教师列表
	 * @param page 当前页码
	 * @param size 每页大小
	 * @param name 教师姓名(可选)
	 * @param title 职称(可选)
	 * @return 教师分页列表
	 */
	@GetMapping
	@RequiresPermissions("course:teacher:list")
	public Result<Page<Teacher>> pageTeachers(@RequestParam(defaultValue = "1") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(required = false) String name,
			@RequestParam(required = false) Integer title) {
		Page<Teacher> pageParam = new Page<>(page, size);
		return Result.success(teacherService.pageTeachers(pageParam, name, title));
	}

	/**
	 * 根据ID获取教师详情
	 * @param id 教师ID
	 * @return 教师详情
	 */
	@GetMapping("/{id}")
	@RequiresPermissions("course:teacher:query")
	public Result<Teacher> getTeacherById(@PathVariable Long id) {
		Teacher teacher = teacherService.getTeacherById(id);
		return Result.success(teacher);
	}

	/**
	 * 创建教师
	 * @param teacher 教师信息
	 * @return 创建的教师ID
	 */
	@PostMapping
	@RequiresPermissions("course:teacher:add")
	public Result<Long> createTeacher(@RequestBody Teacher teacher) {
		Long id = teacherService.createTeacher(teacher);
		return Result.success(id);
	}

	/**
	 * 更新教师信息
	 * @param id 教师ID
	 * @param teacher 教师信息
	 * @return 是否成功
	 */
	@PutMapping("/{id}")
	@RequiresPermissions("course:teacher:update")
	public Result<Boolean> updateTeacher(@PathVariable Long id, @RequestBody Teacher teacher) {
		teacher.setUserId(id);
		boolean success = teacherService.updateTeacher(teacher);
		return Result.success(success);
	}

	/**
	 * 删除教师
	 * @param id 教师ID
	 * @return 是否成功
	 */
	@DeleteMapping("/{id}")
	@RequiresPermissions("course:teacher:delete")
	public Result<Boolean> deleteTeacher(@PathVariable Long id) {
		boolean success = teacherService.deleteTeacher(id);
		return Result.success(success);
	}

	@GetMapping("/info/{id}")
	public Result<TeacherVO> getTeacherVO(@PathVariable Long id) {
		return Result.success(teacherService.getTeacherVO(id));
	}

}