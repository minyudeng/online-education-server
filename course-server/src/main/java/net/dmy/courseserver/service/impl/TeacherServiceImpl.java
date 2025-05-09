package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.courseserver.feign.UserFeignClient;
import net.dmy.courseserver.mapper.CourseMapper;
import net.dmy.courseserver.mapper.TeacherMapper;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.model.vo.TeacherVO;
import net.dmy.courseserver.service.TeacherService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 教师Service实现类
 *
 * @author dmy
 */
@Service
@RequiredArgsConstructor
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {
	private final TeacherMapper teacherMapper;
	private final CourseMapper courseMapper;
	private final UserFeignClient userFeignClient;

	@Override
	public Page<Teacher> pageTeachers(Page<Teacher> page, String name, Integer title) {
		LambdaQueryWrapper<Teacher> queryWrapper = new LambdaQueryWrapper<>();

		// 添加查询条件
		if (StringUtils.hasText(name)) {
			queryWrapper.like(Teacher::getName, name);
		}

		if (title != null) {
			queryWrapper.eq(Teacher::getTitle, title);
		}

		// 按创建时间降序排序
		queryWrapper.orderByDesc(Teacher::getCreateTime);

		return this.page(page, queryWrapper);
	}

	@Override
	public Teacher getTeacherById(Long id) {
        return teacherMapper.selectOne(
				new LambdaQueryWrapper<Teacher>()
						.eq(Teacher::getUserId, id)
		);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long createTeacher(Teacher teacher) {
		// 设置创建和更新时间
		LocalDateTime now = LocalDateTime.now();
		teacher.setCreateTime(now);
		teacher.setUpdateTime(now);

		// 设置初始评分
		if (teacher.getRating() == null) {
			teacher.setRating(5.0f);
		}

		this.save(teacher);
		return teacher.getUserId();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateTeacher(Teacher teacher) {
		// 设置更新时间
		teacher.setUpdateTime(LocalDateTime.now());
		return this.updateById(teacher);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean deleteTeacher(Long id) {
		return this.removeById(id);
	}

	@Override
	public TeacherVO getTeacherVO(Long id) {
		Teacher teacher = this.getTeacherById(id);
		TeacherVO teacherVO = new TeacherVO();
		BeanUtils.copyProperties(teacher, teacherVO);

		UserDTO userDTO = userFeignClient.getUserById(id).getData();
		teacherVO.setAvatar(userDTO.getAvatar());

		List<Course> courses = courseMapper.selectList(
				new LambdaQueryWrapper<Course>()
						.eq(Course::getTeacherId, id)
						.eq(Course::getStatus, CourseStatusEnum.PUBLISHED.getCode())
		);
		int courseCount = courses.size();
		int studentCount = 0;
		for (Course course : courses) {
			studentCount += course.getLearningCount();
		}

		teacherVO.setCourseCount(courseCount);
		teacherVO.setStudentCount(studentCount);

		return teacherVO;
	}

}