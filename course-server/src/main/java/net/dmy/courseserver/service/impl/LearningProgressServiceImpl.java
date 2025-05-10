package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import net.dmy.courseserver.mapper.CourseMapper;
import net.dmy.courseserver.mapper.CourseSectionMapper;
import net.dmy.courseserver.mapper.LearningProgressMapper;
import net.dmy.courseserver.mapper.TeacherMapper;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.CourseSection;
import net.dmy.courseserver.model.entity.LearningProgress;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.model.vo.LearningVO;
import net.dmy.courseserver.service.LearningProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 学习进度服务实现类
 *
 * @author dmy
 */
@Service
public class LearningProgressServiceImpl extends ServiceImpl<LearningProgressMapper, LearningProgress>
		implements LearningProgressService {

	@Autowired
	private LearningProgressMapper learningProgressMapper;

	@Autowired
	private CourseSectionMapper courseSectionMapper;

	@Autowired
	private TeacherMapper teacherMapper;
	
	@Autowired
	private CourseMapper courseMapper;

	@Override
	public LearningProgress getProgress(Long userId, Long courseId, Long sectionId) {
		return learningProgressMapper.getProgress(userId, courseId, sectionId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean saveProgress(LearningProgress learningProgress) {
		// 检查记录是否已存在
		LearningProgress existProgress = getProgress(learningProgress.getUserId(), learningProgress.getCourseId(),
				learningProgress.getSectionId());

		if (existProgress != null) {
			// 更新现有记录
			learningProgress.setId(existProgress.getId());
			learningProgress.setUpdateTime(LocalDateTime.now());
			return this.updateById(learningProgress);
		}
		else {
			// 创建新记录
			learningProgress.setCreateTime(LocalDateTime.now());
			learningProgress.setUpdateTime(LocalDateTime.now());
			return this.save(learningProgress);
		}
	}

	@Override
	public LearningProgress[] getProgressByCourse(Long userId, Long courseId) {
		return learningProgressMapper.getProgressListByCourse(userId, courseId);
	}

	@Override
	public int calculateCourseProgress(Long userId, Long courseId) {
		// 获取课程所有小节数量
		LambdaQueryWrapper<CourseSection> sectionWrapper = new LambdaQueryWrapper<>();
		sectionWrapper.eq(CourseSection::getCourseId, courseId).eq(CourseSection::getIsDeleted, 0);
		int totalSections = Math.toIntExact(courseSectionMapper.selectCount(sectionWrapper));

		if (totalSections == 0) {
			return 0;
		}

		// 获取已完成的小节数量
		Integer completedSections = learningProgressMapper.getCompletedSectionCount(userId, courseId);
		if (completedSections == null) {
			completedSections = 0;
		}

		// 计算百分比
		return (int) Math.round((double) completedSections / totalSections * 100);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean markSectionCompleted(Long userId, Long courseId, Long sectionId) {
		LearningProgress progress = getProgress(userId, courseId, sectionId);

		if (progress == null) {
			// 创建新进度记录
			progress = new LearningProgress();
			progress.setUserId(userId);
			progress.setCourseId(courseId);
			progress.setSectionId(sectionId);
			progress.setProgress(100);
			progress.setStatus(2); // 已完成
			progress.setLastPosition(0);
			progress.setCreateTime(LocalDateTime.now());
			progress.setUpdateTime(LocalDateTime.now());
			return this.save(progress);
		}
		else {
			// 更新进度为已完成
			progress.setProgress(100);
			progress.setStatus(2); // 已完成
			progress.setUpdateTime(LocalDateTime.now());
			return this.updateById(progress);
		}
	}

	
	/**
	 * 格式化时间为"多久前"的形式
	 * @param dateTime 时间
	 * @return 格式化后的字符串
	 */
	private String formatTimeAgo(LocalDateTime dateTime) {
		if (dateTime == null) {
			return "--";
		}
		
		LocalDateTime now = LocalDateTime.now();
		long minutes = ChronoUnit.MINUTES.between(dateTime, now);
		
		if (minutes < 60) {
			return minutes <= 0 ? "刚刚" : minutes + "分钟前";
		}
		
		long hours = ChronoUnit.HOURS.between(dateTime, now);
		if (hours < 24) {
			return hours + "小时前";
		}
		
		long days = ChronoUnit.DAYS.between(dateTime, now);
		if (days < 30) {
			return days + "天前";
		}
		
		long months = ChronoUnit.MONTHS.between(dateTime, now);
		if (months < 12) {
			return months + "个月前";
		}
		
		long years = ChronoUnit.YEARS.between(dateTime, now);
		return years + "年前";
	}

	@Override
	public PageInfo<LearningVO> getLearningVOList(Long userId, int pageNum, int pageSize) {
		// 使用PageHelper开始分页
		PageHelper.startPage(pageNum, pageSize);
		
		// 获取用户的所有选课和学习记录（包括已选课但未学习的课程）
		List<Map<String, Object>> enrollmentAndProgressList = learningProgressMapper.getEnrollmentAndProgressList(userId);
		
		// 转换为VO列表
		List<LearningVO> learningVOList = new ArrayList<>();
		
		for (Map<String, Object> record : enrollmentAndProgressList) {
			Long courseId = ((Number) record.get("course_id")).longValue();
			String courseName = (String) record.get("course_name");
			String description = (String) record.get("description");
			String courseCover = (String) record.get("course_cover");
			Long teacherId = record.get("teacher_id") != null ? ((Number) record.get("teacher_id")).longValue() : null;
			
			// 获取教师名称
			String teacherName = "未知讲师";
			if (teacherId != null) {
				Teacher teacher = teacherMapper.getByUserId(teacherId);
				if (teacher != null) {
					teacherName = teacher.getName();
				}
			}
			
			// 处理学习进度信息
			Long progressId = record.get("progress_id") != null ? ((Number) record.get("progress_id")).longValue() : null;
			Long sectionId = record.get("section_id") != null ? ((Number) record.get("section_id")).longValue() : null;
			LocalDateTime updateTime = record.get("update_time") != null ? (LocalDateTime) record.get("update_time") : null;
			LocalDateTime enrollTime = record.get("enroll_time") != null ? (LocalDateTime) record.get("enroll_time") : null;
			
			String lastLearn;
			String progressInfo;
			
			if (progressId != null) {
				// 有学习记录
				lastLearn = formatTimeAgo(updateTime);
				
				// 获取小节信息
				progressInfo = "未开始学习";
				if (sectionId != null) {
					CourseSection section = courseSectionMapper.selectById(sectionId);
					if (section != null) {
						// 获取章节信息
						Integer chapterIndex = courseSectionMapper.getChapterIndexBySectionId(sectionId);
						Integer sectionIndex = courseSectionMapper.getSectionIndex(sectionId);
						
						if (chapterIndex != null && sectionIndex != null) {
							progressInfo = "第" + chapterIndex + "章-第" + sectionIndex + "节";
						} else {
							progressInfo = section.getTitle();
						}
					}
				}
			} else {
				// 没有学习记录，只有选课记录
				lastLearn = enrollTime != null ? "选课于" + formatTimeAgo(enrollTime) : "未知时间";
				progressInfo = "未开始学习";
			}
			
			// 构建LearningVO对象并添加到列表
			LearningVO learningVO = LearningVO.builder()
					.id(progressId != null ? progressId : courseId) // 如果没有学习记录，使用课程ID作为标识
					.courseId(courseId.intValue())
					.courseName(courseName)
					.description(description)
					.courseCover(courseCover)
					.teacherName(teacherName)
					.lastLearn(lastLearn)
					.lastLearnProgress(progressInfo)
					.build();
			
			learningVOList.add(learningVO);
		}
		
		// 创建PageInfo对象
		return new PageInfo<>(learningVOList);
	}
}