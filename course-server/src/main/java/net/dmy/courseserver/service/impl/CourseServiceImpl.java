package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.mq.MqConstants;
import net.dmy.common.pojo.dto.RecommendCourseDTO;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.pojo.entity.Todo;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.courseserver.feign.RecommendFeignClient;
import net.dmy.courseserver.feign.UserFeignClient;
import net.dmy.courseserver.mapper.*;
import net.dmy.courseserver.model.document.CourseDocument;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.model.dto.CourseDTO;
import net.dmy.courseserver.model.dto.CourseReviewDTO;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.dto.CourseAttachmentDTO;
import net.dmy.courseserver.model.dto.CourseStudentDTO;
import net.dmy.courseserver.model.entity.*;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.model.vo.CourseCardVO;
import net.dmy.courseserver.model.vo.CourseData.CourseDataChapter;
import net.dmy.courseserver.model.vo.CourseData.CourseDataSection;
import net.dmy.courseserver.model.vo.CourseDataVo;
import net.dmy.courseserver.model.vo.CourseDetailVO;
import net.dmy.courseserver.model.vo.CoursePageVO;
import net.dmy.courseserver.model.vo.CourseShowVO;
import net.dmy.courseserver.repository.CourseDocumentRepository;
import net.dmy.courseserver.service.CourseChapterService;
import net.dmy.courseserver.service.CourseReviewService;
import net.dmy.courseserver.service.CourseSectionService;
import net.dmy.courseserver.service.CourseService;
import net.dmy.courseserver.mq.RocketMQProducer;
import net.dmy.common.pojo.entity.Message;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
	private CourseMapper courseMapper;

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
	private TeacherMapper teacherMapper;

	@Autowired
	private TodoMapper todoMapper;

	@Autowired 
	private CourseEnrollmentMapper courseEnrollmentMapper;

	@Autowired
	private CourseCategoryMapper courseCategoryMapper;
	
	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private CourseDocumentRepository courseDocumentRepository;

	@Autowired
	private ElasticsearchTemplate elasticsearchTemplate;

	@Autowired
	private RecommendFeignClient recommendFeignClient;

	@Autowired
	private RocketMQProducer rocketMQProducer;
	@Autowired
    private UserFeignClient userFeignClient;

	@Autowired
    private LearningProgressServiceImpl learningProgressServiceImpl;

	@Override
	@Transactional
	public Long createCourse(CourseDTO courseDTO, HttpServletRequest request) {
		// 获取当前用户ID作为教师ID
		Long teacherId = jwtUtil.getCurrentUser(request).getId();

		Course course = new Course();
		BeanUtils.copyProperties(courseDTO, course);
		
		// 设置教师ID和初始状态
		course.setTeacherId(teacherId);
		course.setStatus(CourseStatusEnum.DRAFT.getCode());
		course.setLearningCount(0);
		course.setCreateTime(LocalDateTime.now());
		course.setUpdateTime(LocalDateTime.now());
		
		// 保存课程
		courseMapper.insert(course);
		
		// 为老师添加选课
		CourseEnrollment courseEnrollment = new CourseEnrollment();
		courseEnrollment.setCourseId(course.getId());
		courseEnrollment.setUserId(teacherId);
		courseEnrollment.setStatus(0);
		courseEnrollment.setEnrollTime(LocalDateTime.now());
		courseEnrollmentMapper.insert(courseEnrollment);
		
		return course.getId();
	}

	@Override
	@Transactional
	public boolean updateCourse(CourseDTO courseDTO, HttpServletRequest request) {
		// 验证课程存在并获取原课程信息
		Course existingCourse = getById(courseDTO.getId());
		if (existingCourse == null) {
			throw new BusinessException("课程不存在");
		}
		
		if (courseDTO.getStatus() == null) {
			courseDTO.setStatus(existingCourse.getStatus());
		}
		
		Course course = new Course();
		BeanUtils.copyProperties(courseDTO, course);
		course.setUpdateTime(LocalDateTime.now());
		
		// 从草稿变待发布，新增代办
		if (existingCourse.getStatus().equals(CourseStatusEnum.DRAFT.getCode())
				&& courseDTO.getStatus().equals(CourseStatusEnum.PENDING_REVIEW.getCode())) {
			
			// 从token中获取用户id
			Long uid = jwtUtil.getCurrentUser(request).getId();
			// 构建todo
			Todo todo = Todo.builder()
				.title("审核新课程：" + existingCourse.getTitle())
				.priority("中")
				.createTime(LocalDateTime.now())
				.status(0)
				.userId(uid)
				.relatedId(existingCourse.getId())
				.relatedType("COURSE")
				.description("有一个待处理的新课程")
				.deadline(null)
				.build();
			// 新增代办
			todoMapper.insert(todo);
		}
		
		// 从待审核到草稿或者已发布，更新代办
		if (existingCourse.getStatus().equals(CourseStatusEnum.PENDING_REVIEW.getCode())
				&& (courseDTO.getStatus().equals(CourseStatusEnum.DRAFT.getCode())
						|| courseDTO.getStatus().equals(CourseStatusEnum.PUBLISHED.getCode()))) {
			Todo todo = todoMapper.selectOne(new LambdaQueryWrapper<Todo>().eq(Todo::getRelatedType, "COURSE")
				.eq(Todo::getRelatedId, existingCourse.getId())
				.eq(Todo::getStatus, 0));
			
			if (todo != null) {
				todo.setStatus(2);
				todoMapper.updateById(todo);
			}
		}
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

		// 处理章节和小节信息，添加附件数据
		if (chapters != null && !chapters.isEmpty()) {
			for (CourseChapterDTO chapter : chapters) {
				// 获取章节下的所有小节
				List<CourseSectionDTO> sections = courseSectionService.getSectionsByChapterId(chapter.getId());
				if (sections != null && !sections.isEmpty()) {
					for (CourseSectionDTO section : sections) {
						// 获取小节的附件数据
						LambdaQueryWrapper<CourseAttachment> attachmentQuery = new LambdaQueryWrapper<>();
						attachmentQuery.eq(CourseAttachment::getSectionId, section.getId());
						List<CourseAttachment> attachments = courseAttachmentMapper.selectList(attachmentQuery);

						// 将 CourseAttachment 转换为 CourseAttachmentDTO
						if (attachments != null && !attachments.isEmpty()) {
							List<CourseAttachmentDTO> attachmentDTOs = attachments.stream().map(attachment -> {
								CourseAttachmentDTO attachmentDTO = new CourseAttachmentDTO();
								BeanUtils.copyProperties(attachment, attachmentDTO);
								// 格式化文件大小
								attachmentDTO.setFileSize(attachment.getFileSize());
								return attachmentDTO;
							}).collect(Collectors.toList());

							// 设置附件数据到小节DTO
							section.setAttachments(attachmentDTOs);
						}
					}
				}
				chapter.setSections(sections);
			}
		}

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

		// 教师名
		Teacher teacher = teacherMapper
			.selectOne(new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, course.getTeacherId()));
		detailVO.setTeacherName(teacher.getName());

		return detailVO;
	}

	@Override
	public PageInfo<CoursePageVO> pageCourses(int current, int size, Long categoryId, String keyword, Long teacherId,
			Integer status, HttpServletRequest request) {
		// 使用 PageHelper 设置分页参数
		PageHelper.startPage(current, size);
		// 调用 mapper 查询数据
		List<CoursePageVO> list = baseMapper.selectCoursePageList(categoryId, keyword, teacherId, status);
		// 返回分页信息
		return new PageInfo<>(list);
	}

	@Override
	@Transactional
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
		courseDataVo.setCategoryId(course.getCategoryId());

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

	/**
	 * 获取课程卡片列表
	 */
	@Override
	public PageInfo<CourseCardVO> getCourseCardList(int current, int size, Long categoryId, String keyword, Integer level, String sortBy) {
		try {
			// 构建Elasticsearch查询条件
			Criteria criteria = new Criteria();
			
			// 只查询已发布的课程
			criteria = criteria.and("status").is(CourseStatusEnum.PUBLISHED.getCode());
			
			// 按分类ID筛选（如果有分类ID）
			if (categoryId != null && categoryId > 0) {
				// 获取该分类及其所有子分类
				List<Long> categoryIds = new ArrayList<>();
				categoryIds.add(categoryId);
				
				// 添加子分类
				List<CourseCategory> childCategories = getChildCategoriesRecursively(categoryId);
				if (childCategories != null && !childCategories.isEmpty()) {
					categoryIds.addAll(childCategories.stream().map(CourseCategory::getId).collect(Collectors.toList()));
				}
				
				// 使用terms查询匹配任何一个分类ID
				criteria = criteria.and("categoryId").in(categoryIds);
			}
			
			// 按关键词搜索
			if (StringUtils.hasText(keyword)) {
				// 在title和description字段中搜索关键词
				Criteria keywordCriteria = new Criteria("title").contains(keyword)
						.or("description").contains(keyword)
						.or("teacherName").contains(keyword);
				criteria = criteria.and(keywordCriteria);
			}
			
			// 按难度级别筛选
			if (level != null && level > 0) {
				criteria = criteria.and("level").is(level);
			}
			
			// 构建查询对象
			Query query = new CriteriaQuery(criteria);
			
			// 添加分页
			query.setPageable(PageRequest.of(current - 1, size));
			
			// 添加排序
			if (StringUtils.hasText(sortBy)) {
				Sort sort = null;
				switch (sortBy) {
					case "newest":
						sort = Sort.by(Sort.Direction.DESC, "createTime");
						break;
					case "popular":
						sort = Sort.by(Sort.Direction.DESC, "learningCount");
						break;
					case "price-asc":
						sort = Sort.by(Sort.Direction.ASC, "price");
						break;
					case "price-desc":
						sort = Sort.by(Sort.Direction.DESC, "price");
						break;
					default:
						sort = Sort.by(Sort.Direction.DESC, "createTime");
				}
				query.addSort(sort);
			} else {
				query.addSort(Sort.by(Sort.Direction.DESC, "createTime"));
			}
			
			// 执行查询
			SearchHits<CourseDocument> searchHits = elasticsearchTemplate.search(query, CourseDocument.class);
			
			// 转换查询结果为课程卡片VO对象
			List<CourseCardVO> courseCardVOList = searchHits.getSearchHits().stream()
					.map(hit -> convertDocumentToCardVO(hit.getContent()))
					.collect(Collectors.toList());
			
			// 创建分页对象
			PageInfo<CourseCardVO> pageInfo = new PageInfo<>();
			pageInfo.setList(courseCardVOList);
			pageInfo.setTotal(searchHits.getTotalHits());
			pageInfo.setPageNum(current);
			pageInfo.setPageSize(size);
			pageInfo.setPages((int) Math.ceil((double) searchHits.getTotalHits() / size));
			
			return pageInfo;
		} catch (Exception e) {
			log.error("Elasticsearch查询失败，回退到数据库查询", e);
			return getCourseCardListFromDatabase(current, size, categoryId, keyword, level, sortBy);
		}
	}
	
	/**
	 * 将CourseDocument转换为CourseCardVO
	 */
	private CourseCardVO convertDocumentToCardVO(CourseDocument document) {
		CourseCardVO cardVO = new CourseCardVO();
		BeanUtils.copyProperties(document, cardVO);
		return cardVO;
	}
	
	/**
	 * 从数据库获取课程卡片列表（作为Elasticsearch查询的回退方案）
	 */
	private PageInfo<CourseCardVO> getCourseCardListFromDatabase(int current, int size, Long categoryId, String keyword, Integer level, String sortBy) {
		// 设置分页参数
		PageHelper.startPage(current, size);
		
		// 构建查询条件
		QueryWrapper<Course> queryWrapper = new QueryWrapper<>();
		
		// 只查询已发布的课程
		queryWrapper.eq("status", CourseStatusEnum.PUBLISHED.getCode());
		
		// 按分类ID筛选（如果有分类ID）
		if (categoryId != null && categoryId > 0) {
			// 获取该分类及其所有子分类
			List<Long> categoryIds = new ArrayList<>();
			categoryIds.add(categoryId);
			
			// 添加子分类
			List<CourseCategory> childCategories = getChildCategoriesRecursively(categoryId);
			if (childCategories != null && !childCategories.isEmpty()) {
				categoryIds.addAll(childCategories.stream().map(CourseCategory::getId).collect(Collectors.toList()));
			}
			
			// 构建分类查询条件
			queryWrapper.in("category_id", categoryIds);
		}
		
		// 按关键词搜索
		if (StringUtils.hasText(keyword)) {
			// 先查找匹配关键词的教师ID
			List<Long> teacherIds = new ArrayList<>();
			List<Teacher> teachers = teacherMapper.selectList(
				new LambdaQueryWrapper<Teacher>()
					.like(Teacher::getName, keyword)
			);
			if (!teachers.isEmpty()) {
				teacherIds.addAll(teachers.stream().map(Teacher::getUserId).toList());
			}
			
			// 构建查询条件：课程标题、描述匹配或教师名匹配
			final List<Long> finalTeacherIds = teacherIds;
			queryWrapper.and(wrapper -> 
				wrapper.like("title", keyword)
					.or()
					.like("description", keyword)
					.or()
					.in(!finalTeacherIds.isEmpty(), "teacher_id", finalTeacherIds)
			);
		}
		
		// 按难度级别筛选
		if (level != null && level > 0) {
			queryWrapper.eq("level", level);
		}
		
		// 排序处理
		if (StringUtils.hasText(sortBy)) {
			switch (sortBy) {
				case "newest":
					queryWrapper.orderByDesc("create_time");
					break;
				case "popular":
					queryWrapper.orderByDesc("learning_count");
					break;
				case "price-asc":
					queryWrapper.orderByAsc("price");
					break;
				case "price-desc":
					queryWrapper.orderByDesc("price");
					break;
				default:
					// 默认按创建时间降序
					queryWrapper.orderByDesc("create_time");
			}
		} else {
			// 默认按创建时间降序
			queryWrapper.orderByDesc("create_time");
		}
		
		// 执行查询
		List<Course> courses = courseMapper.selectList(queryWrapper);
		
		// 转换为卡片VO对象
		List<CourseCardVO> courseCardVOList = courses.stream()
				.map(this::convertToCourseCardVO)
				.collect(Collectors.toList());
		
		// 封装结果
		return new PageInfo<>(courseCardVOList);
	}

	/**
	 * 将Course实体转换为CourseCardVO
	 */
	private CourseCardVO convertToCourseCardVO(Course course) {
		CourseCardVO cardVO = new CourseCardVO();
		BeanUtils.copyProperties(course, cardVO);
		
		// 获取课程平均评分
		Double avgRating = courseReviewService.getAvgRatingByCourseId(course.getId());
		cardVO.setAvgRating(avgRating != null ? avgRating : 0.0);
		
		// 获取教师名称
		Teacher teacher = teacherMapper.selectOne(
				new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, course.getTeacherId())
		);
		if (teacher != null) {
			cardVO.setTeacherName(teacher.getName());
		}
		
		return cardVO;
	}
	
	/**
	 * 递归获取所有子分类
	 */
	private List<CourseCategory> getChildCategoriesRecursively(Long parentId) {
		List<CourseCategory> result = new ArrayList<>();
		
		// 获取直接子分类
		List<CourseCategory> directChildren = courseCategoryMapper.selectList(
				new QueryWrapper<CourseCategory>()
						.eq("parent_id", parentId)
						.eq("is_deleted", 0)
		);
		
		if (directChildren != null && !directChildren.isEmpty()) {
			result.addAll(directChildren);
			
			// 递归获取每个子分类的子分类
			for (CourseCategory child : directChildren) {
				List<CourseCategory> grandChildren = getChildCategoriesRecursively(child.getId());
				if (grandChildren != null && !grandChildren.isEmpty()) {
					result.addAll(grandChildren);
				}
			}
		}
		
		return result;
	}

	@Override
	public CourseShowVO getCourseShow(Long courseId, Long userId) {
		// 查询课程基本信息
		Course course = getById(courseId);
		if (course == null) {
			log.error("课程不存在, id: {}", courseId);
			return null;
		}
		
		// 创建返回对象
		CourseShowVO courseShowVO = CourseShowVO.builder()
				.id(course.getId().intValue())
				.title(course.getTitle())
				.description(course.getDescription())
				.coverUrl(course.getCoverUrl())
				.price(course.getPrice())
				.status(course.getStatus())
				.teacherId(course.getTeacherId())
				.categoryId(course.getCategoryId())
				.learningCount(course.getLearningCount())
				.duration(course.getDuration())
				.level(course.getLevel())
				.createTime(course.getCreateTime().toString())
				.isEnrollment(this.isEnrolled(courseId,userId))
				.build();
		
		// 获取分类名称
		if (course.getCategoryId() != null) {
			CourseCategory category = courseCategoryMapper.selectById(course.getCategoryId());
			if (category != null) {
				courseShowVO.setCategoryName(category.getName());
			}
		}
		
		return courseShowVO;
	}

	@Override
	public List<CourseCardVO> getRecommendCourseCardList(Long userId) {
		List<RecommendCourseDTO> recommendCourses = recommendFeignClient.getPersonalizedRecommendations(userId, 3).getData();
		List<CourseCardVO> cardVOS = new ArrayList<>();
		if (recommendCourses != null && !recommendCourses.isEmpty()) {
			for (RecommendCourseDTO recommendCourseDTO : recommendCourses) {
				CourseCardVO cardVO = new CourseCardVO();
				BeanUtils.copyProperties(recommendCourseDTO, cardVO);

				Course dbCourse = courseMapper.selectById(recommendCourseDTO.getId());

				cardVO.setCategoryId(dbCourse.getCategoryId());

				cardVO.setAvgRating(courseReviewMapper.calculateAvgRating(recommendCourseDTO.getId()));

				Teacher teacher = teacherMapper.getByUserId(dbCourse.getTeacherId());
				cardVO.setTeacherName(teacher.getName());
				cardVOS.add(cardVO);
			}
			return cardVOS;
		}
		return List.of();
	}

	@Override
	public Boolean isEnrolled(Long courseId, Long userId) {
		CourseEnrollment courseEnrollment = courseEnrollmentMapper.selectOne(
				new LambdaQueryWrapper<CourseEnrollment>()
						.eq(CourseEnrollment::getCourseId, courseId)
						.eq(CourseEnrollment::getUserId, userId)
						.eq(CourseEnrollment::getStatus, 0)
		);
		if (courseEnrollment == null){
			return false;
		}
		if (courseEnrollment.getExpiryTime()!=null && courseEnrollment.getExpiryTime().isBefore(LocalDateTime.now())) {
			courseEnrollment.setStatus(1);
			courseEnrollmentMapper.updateById(courseEnrollment);
			return false;
		}
		return true;
	}

	@Override
	@Transactional
	public Boolean enrollCourse(Long courseId, Long userId, Long paymentId, String expiryTime) {
		CourseEnrollment courseEnrollment = CourseEnrollment
				.builder()
				.courseId(courseId)
				.userId(userId)
				.status(0)
				.paymentId(paymentId)
				.enrollTime(LocalDateTime.now())
				.build();
		if (expiryTime != null && !expiryTime.isEmpty()){
			courseEnrollment.setExpiryTime(LocalDateTime.parse(expiryTime));
		}
		Course course = courseMapper.selectById(courseId);
		if (courseEnrollmentMapper.insert(courseEnrollment) > 0) {
			// 选课人数
			Long count = courseEnrollmentMapper.selectCount(
					new LambdaQueryWrapper<CourseEnrollment>()
							.eq(CourseEnrollment::getCourseId, courseId)
							.eq(CourseEnrollment::getStatus, 0)
			);
			//更新选课人数
			course.setLearningCount(Math.toIntExact(count));
			courseMapper.updateById(course);

			// 发送选课成功消息
			Message message = new Message();
			message.setReceiverId(userId);
			message.setCourseId(courseId);
			message.setSenderId(course.getTeacherId());
			message.setTitle("选课成功通知");
			message.setContent("你已成功选课：" + course.getTitle() + "， 欢迎加入！");
			message.setSendTime(LocalDateTime.now());
			message.setMessageType("enroll");



			rocketMQProducer.sendMessage(MqConstants.Topics.NOTIFICATION_TOPIC, message);
		}

		return true;
	}

	/**
	 * 获取课程学生列表
	 *
	 * @param courseId 课程ID
	 * @return 学生列表
	 */
	@Override
	public List<CourseStudentDTO> getCourseStudents(Long courseId) {
		// 1. 验证课程是否存在
		Course course = getById(courseId);
		if (course == null) {
			throw new RuntimeException("课程不存在");
		}

		// 2. 查询课程选课记录
		List<CourseEnrollment> enrollments = courseEnrollmentMapper.selectList(
			new LambdaQueryWrapper<CourseEnrollment>()
				.eq(CourseEnrollment::getCourseId, courseId)
		);

		if (enrollments.isEmpty()) {
			return Collections.emptyList();
		}

		// 3. 获取所有用户ID
		List<Long> userIds = enrollments.stream()
			.map(CourseEnrollment::getUserId)
			.collect(Collectors.toList());

		// 4. 获取用户信息
		List<CourseStudentDTO> result = new ArrayList<>();
		for (CourseEnrollment enrollment : enrollments) {
			Long userId = enrollment.getUserId();
			// 通过Feign调用获取单个用户信息
			Result<UserDTO> userResult = userFeignClient.getUserById(userId);
			if (userResult != null && userResult.getData() != null) {
				UserDTO userInfo = userResult.getData();

				// 获取学习进度
				Integer progress = learningProgressServiceImpl.calculateCourseProgress(userInfo.getId(),courseId);
				
				// 格式化加入时间
				String joinDateFormatted = formatJoinDate(enrollment.getEnrollTime());
				
				CourseStudentDTO studentDTO = CourseStudentDTO.builder()
					.id(userInfo.getId())
					.name(userInfo.getUserName())
					.email(userInfo.getEmail())
					.progress(progress)
					.joinDate(enrollment.getEnrollTime())
					.joinDateFormatted(joinDateFormatted)
					.build();
				
				result.add(studentDTO);
			}
		}

		return result;
	}


	/**
	 * 格式化加入时间
	 *
	 * @param joinDate 加入时间
	 * @return 格式化后的时间字符串
	 */
	private String formatJoinDate(LocalDateTime joinDate) {
		if (joinDate == null) {
			return "";
		}
		
		LocalDate today = LocalDate.now();
		LocalDate enrollDate = joinDate.toLocalDate();
		
		// 判断是否是今天
		if (enrollDate.isEqual(today)) {
			return "今天 " + joinDate.format(DateTimeFormatter.ofPattern("HH:mm"));
		}
		
		// 判断是否是昨天
		if (enrollDate.isEqual(today.minusDays(1))) {
			return "昨天 " + joinDate.format(DateTimeFormatter.ofPattern("HH:mm"));
		}
		
		// 判断是否是本周内
		if (enrollDate.isAfter(today.minusDays(7))) {
			long days = ChronoUnit.DAYS.between(enrollDate, today);
			return days + "天前";
		}
		
		// 其他情况，返回具体日期
		return joinDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
	}

}