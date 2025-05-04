package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.mapper.*;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.dto.CourseReviewDTO;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.*;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.model.vo.CourseData.CourseDataChapter;
import net.dmy.courseserver.model.vo.CourseData.CourseDataSection;
import net.dmy.courseserver.model.vo.CourseDataVo;
import net.dmy.courseserver.model.vo.CourseDetailVO;
import net.dmy.courseserver.model.vo.CoursePageVO;
import net.dmy.courseserver.service.CourseChapterService;
import net.dmy.courseserver.service.CourseReviewService;
import net.dmy.courseserver.service.CourseSectionService;
import net.dmy.courseserver.service.CourseService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 课程服务实现类
 *
 * @author dmy
 */
@Service
@Slf4j
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

	@Autowired
	private CourseChapterService courseChapterService;

	@Autowired
	private CourseReviewService courseReviewService;

	@Autowired
	private CourseSectionService courseSectionService;

	@Autowired
	private CourseChapterMapper courseChapterMapper;

	@Autowired
	private CourseSectionMapper courseSectionMapper;

	@Autowired
	private CourseAttachmentMapper courseAttachmentMapper;

	@Autowired
	private CourseReviewMapper courseReviewMapper;

	@Autowired
	private CourseFavoriteMapper courseFavoriteMapper;

	@Autowired
	private TeacherMapper teacherMapper;

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long createCourse(CourseDTO courseDTO, HttpServletRequest request) {
		Course course = new Course();
		BeanUtils.copyProperties(courseDTO, course);

		// 设置默认值
		course.setStatus(CourseStatusEnum.DRAFT.getCode());
		course.setCreateTime(LocalDateTime.now());
		course.setUpdateTime(LocalDateTime.now());
		course.setLearningCount(0);
		course.setDuration(0);
		course.setIsDeleted(0);

		String authHeader = request.getHeader("Authorization");

		// 从Authorization头获取Token
		String token = jwtUtil.getToken(authHeader);
		String userId = jwtUtil.extractUserId(token);
		// 设置teacherId
		course.setTeacherId(teacherMapper.getByUserId(Long.valueOf(userId)).getId());

		// 保存课程
		save(course);

		return course.getId();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateCourse(CourseDTO courseDTO) {
		Course dbCourse = getById(courseDTO.getId());
		if (dbCourse == null) {
			log.error("课程不存在, id: {}", courseDTO.getId());
			throw new BusinessException("课程不存在");
		}

		// 只有草稿状态的课程才能修改所有信息
		if (!CourseStatusEnum.DRAFT.getCode().equals(dbCourse.getStatus())) {
			// 已发布的课程只能修改有限字段
			Course course = new Course();
			course.setTitle(courseDTO.getTitle());
			course.setDescription(courseDTO.getDescription());
			course.setCoverUrl(courseDTO.getCoverUrl());
			course.setPrice(courseDTO.getPrice());
			course.setUpdateTime(LocalDateTime.now());
			return updateById(course);
		}

		// 草稿状态可以修改所有字段
		Course course = new Course();
		BeanUtils.copyProperties(courseDTO, course);
		course.setUpdateTime(LocalDateTime.now());

		return updateById(course);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean publishCourse(Long courseId) {
		Course dbCourse = getById(courseId);
		if (dbCourse == null) {
			log.error("课程不存在, id: {}", courseId);
			return false;
		}

		// 检查课程是否有章节和小节
		int chapterCount = courseChapterMapper
			.selectCount(new LambdaQueryWrapper<CourseChapter>().eq(CourseChapter::getCourseId, courseId))
			.intValue();

		int sectionCount = courseSectionMapper
			.selectCount(new LambdaQueryWrapper<CourseSection>().eq(CourseSection::getCourseId, courseId))
			.intValue();

		if (chapterCount == 0 || sectionCount == 0) {
			log.error("课程发布失败，课程必须包含至少一个章节和小节, id: {}", courseId);
			throw new BusinessException("课程发布失败，课程必须包含至少一个章节和小节");
		}

		Course course = new Course();
		course.setId(courseId);
		course.setStatus(CourseStatusEnum.PUBLISHED.getCode());
		course.setUpdateTime(LocalDateTime.now());

		return updateById(course);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean offlineCourse(Long courseId) {
		Course dbCourse = getById(courseId);
		if (dbCourse == null) {
			log.error("课程不存在, id: {}", courseId);
			throw new BusinessException("课程不存在");
		}

		Course course = new Course();
		course.setId(courseId);
		course.setStatus(CourseStatusEnum.OFFLINE.getCode());
		course.setUpdateTime(LocalDateTime.now());

		return updateById(course);
	}

	@Override
	public CourseDetailVO getCourseDetail(Long courseId, Long userId) {
		Course course = getById(courseId);
		if (course == null) {
			log.error("课程不存在, id: {}", courseId);
			return null;
		}

		CourseDetailVO detailVO = new CourseDetailVO();
		BeanUtils.copyProperties(course, detailVO);

		// 设置状态描述
		CourseStatusEnum statusEnum = CourseStatusEnum.getByCode(course.getStatus());
		if (statusEnum != null) {
			detailVO.setStatusDesc(statusEnum.getDesc());
		}

		// 获取课程章节列表
		List<CourseChapterDTO> chapters = courseChapterService.getChaptersByCourseId(courseId);
		detailVO.setChapters(chapters);

		// 获取课程评价列表（最新10条）
		Page<CourseReview> reviewPage = new Page<>(1, 10);
		IPage<CourseReview> reviewIPage = courseReviewService.pageReviewsByCourseId(reviewPage, courseId);
		List<CourseReviewDTO> reviews = reviewIPage.getRecords().stream().map(review -> {
			CourseReviewDTO reviewDTO = new CourseReviewDTO();
			BeanUtils.copyProperties(review, reviewDTO);
			return reviewDTO;
		}).collect(Collectors.toList());
		detailVO.setReviews(reviews);

		// 获取课程平均评分
		Double avgRating = courseReviewService.getAvgRatingByCourseId(courseId);
		detailVO.setAvgRating(avgRating != null ? avgRating : 0.0);

		// 获取评价总数
		LambdaQueryWrapper<CourseReview> reviewCountQuery = new LambdaQueryWrapper<>();
		reviewCountQuery.eq(CourseReview::getCourseId, courseId);
		// 已发布的评价
		reviewCountQuery.eq(CourseReview::getStatus, 1);
		int reviewCount = courseReviewMapper.selectCount(reviewCountQuery).intValue();
		detailVO.setReviewCount(reviewCount);

		// 根据用户收藏表判断是否收藏
		CourseFavorite courseFavorite = courseFavoriteMapper
			.selectOne(new LambdaQueryWrapper<CourseFavorite>().eq(CourseFavorite::getCourseId, courseId)
				.eq(CourseFavorite::getUserId, userId));
		detailVO.setIsFavorite(courseFavorite != null);

		return detailVO;
	}

	@Override
	public PageInfo<CoursePageVO> pageCourses(int current, int size, Long categoryId, String keyword, Long teacherId,
			Integer status) {
		// 使用 PageHelper 设置分页参数
		PageHelper.startPage(current, size);
		// 调用 mapper 查询数据
		List<CoursePageVO> list = baseMapper.selectCoursePageList(categoryId, keyword, teacherId, status);
		// 返回分页信息
		return new PageInfo<>(list);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean removeCourseById(Long courseId) {
		Course dbCourse = getById(courseId);
		if (dbCourse == null) {
			log.error("课程不存在, id: {}", courseId);
			return false;
		}

		// 删除章节
		LambdaQueryWrapper<CourseChapter> chapterQuery = new LambdaQueryWrapper<>();
		chapterQuery.eq(CourseChapter::getCourseId, courseId);
		courseChapterMapper.delete(chapterQuery);

		// 删除小节
		LambdaQueryWrapper<CourseSection> sectionQuery = new LambdaQueryWrapper<>();
		sectionQuery.eq(CourseSection::getCourseId, courseId);
		courseSectionMapper.delete(sectionQuery);

		// 删除附件
		LambdaQueryWrapper<CourseAttachment> attachmentQuery = new LambdaQueryWrapper<>();
		attachmentQuery.eq(CourseAttachment::getCourseId, courseId);
		courseAttachmentMapper.delete(attachmentQuery);

		// 删除课程评价
		LambdaQueryWrapper<CourseReview> reviewQuery = new LambdaQueryWrapper<>();
		reviewQuery.eq(CourseReview::getCourseId, courseId);
		courseReviewMapper.delete(reviewQuery);

		// 删除课程收藏
		LambdaQueryWrapper<CourseFavorite> favoriteQuery = new LambdaQueryWrapper<>();
		favoriteQuery.eq(CourseFavorite::getCourseId, courseId);
		courseFavoriteMapper.delete(favoriteQuery);

		// 删除课程
		return removeById(courseId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateLearningCount(Long courseId, int count) {
		Course dbCourse = getById(courseId);
		if (dbCourse == null) {
			log.error("课程不存在, id: {}", courseId);
			return false;
		}

		Course course = new Course();
		course.setId(courseId);

		Integer learningCount = dbCourse.getLearningCount();
		if (learningCount == null) {
			learningCount = 0;
		}

		course.setLearningCount(learningCount + count);
		course.setUpdateTime(LocalDateTime.now());

		return updateById(course);
	}

	@Override
	public CourseDataVo getCourseVoById(Long courseId) {
		// 查询课程基本信息
		Course course = getById(courseId);
		if (course == null) {
			log.error("课程不存在, id: {}", courseId);
			return null;
		}

		// 创建返回对象并复制基本属性
		CourseDataVo courseDataVo = new CourseDataVo();
		courseDataVo.setId(courseId);
		courseDataVo.setTitle(course.getTitle());
		courseDataVo.setDescription(course.getDescription());
		courseDataVo.setStatus(course.getStatus());
		courseDataVo.setStudentCount(course.getLearningCount());
		courseDataVo.setLastUpdated(course.getUpdateTime());
		courseDataVo.setCoverImage(course.getCoverUrl());
		courseDataVo.setPrice(course.getPrice());
		courseDataVo.setLevel(course.getLevel());

		// 获取课程章节信息并填充小节信息
		List<CourseChapterDTO> courseChapterDTOs = courseChapterService.getChaptersByCourseId(courseId);
		if (courseChapterDTOs != null && !courseChapterDTOs.isEmpty()) {
			List<CourseDataChapter> courseDataChapters = courseChapterDTOs.stream().map(chapter -> {
				CourseDataChapter courseDataChapter = new CourseDataChapter();
				courseDataChapter.setId(chapter.getId());
				courseDataChapter.setTitle(chapter.getTitle());

				// 获取章节下的小节列表
				List<CourseSectionDTO> sectionDTOs = courseSectionService.getSectionsByChapterId(chapter.getId());
				if (sectionDTOs != null && !sectionDTOs.isEmpty()) {
					List<CourseDataSection> sectionList = sectionDTOs.stream().map(section -> {
						CourseDataSection dataSection = new CourseDataSection();
						dataSection.setId(section.getId());
						dataSection.setTitle(section.getTitle());
						dataSection.setDuration(section.getDuration() != null ? section.getDuration() : 0);
						dataSection.setFree(section.getIsFree() != null && section.getIsFree() == 1);
						dataSection.setResourceType(section.getResourceType() != null ? section.getResourceType() : 0);
						return dataSection;
					}).collect(Collectors.toList());
					courseDataChapter.setSections(sectionList);
				}
				else {
					courseDataChapter.setSections(new ArrayList<>());
				}

				return courseDataChapter;
			}).collect(Collectors.toList());

			courseDataVo.setChapters(courseDataChapters);
		}
		else {
			courseDataVo.setChapters(new ArrayList<>());
		}

		return courseDataVo;
	}

}