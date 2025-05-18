package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.courseserver.mapper.CourseAttachmentMapper;
import net.dmy.courseserver.mapper.CourseMapper;
import net.dmy.courseserver.mapper.CourseSectionMapper;
import net.dmy.courseserver.model.dto.CourseAttachmentDTO;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.CourseAttachment;
import net.dmy.courseserver.model.entity.CourseSection;
import net.dmy.courseserver.service.CourseSectionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程小节服务实现类
 *
 * @author dmy
 */
@Service
@Slf4j
public class CourseSectionServiceImpl extends ServiceImpl<CourseSectionMapper, CourseSection>
		implements CourseSectionService {

	@Autowired
	private CourseAttachmentMapper courseAttachmentMapper;

	@Autowired
	private CourseSectionMapper courseSectionMapper;
	@Autowired
    private CourseMapper courseMapper;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long createSection(CourseSectionDTO sectionDTO) {
		CourseSection section = new CourseSection();
		BeanUtils.copyProperties(sectionDTO, section);

		// 设置默认值
		section.setCreateTime(LocalDateTime.now());
		section.setUpdateTime(LocalDateTime.now());
		if (section.getIsFree() == null) {
			section.setIsFree(0); // 默认不免费
		}
		if (section.getResourceType() == null) {
			section.setResourceType(1); // 默认为视频类型
		}
		section.setIsDeleted(0);

		// 如果没有设置排序，则自动设置为当前最大排序+1
		if (section.getSort() == null) {
			LambdaQueryWrapper<CourseSection> wrapper = new LambdaQueryWrapper<>();
			wrapper.eq(CourseSection::getChapterId, sectionDTO.getChapterId());
			wrapper.orderByDesc(CourseSection::getSort);
			wrapper.last("LIMIT 1");
			CourseSection maxSortSection = getOne(wrapper);

			if (maxSortSection != null) {
				section.setSort(maxSortSection.getSort() + 1);
			}
			else {
				section.setSort(1);
			}
		}

		// 保存小节
		save(section);

		return section.getId();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateSection(CourseSectionDTO sectionDTO) {
		CourseSection dbSection = getById(sectionDTO.getId());
		if (dbSection == null) {
			log.error("小节不存在, id: {}", sectionDTO.getId());
			return false;
		}

		CourseSection section = new CourseSection();
		BeanUtils.copyProperties(sectionDTO, section);
		section.setUpdateTime(LocalDateTime.now());

		// 更新小节
		boolean result = updateById(section);

		// 处理附件
		if (result && sectionDTO.getAttachments() != null) {
			// 删除旧附件
			LambdaQueryWrapper<CourseAttachment> deleteWrapper = new LambdaQueryWrapper<>();
			deleteWrapper.eq(CourseAttachment::getSectionId, sectionDTO.getId());
			courseAttachmentMapper.delete(deleteWrapper);

			// 添加新附件
			sectionDTO.getAttachments().forEach(attachmentDTO -> {
				CourseAttachment attachment = new CourseAttachment();
				BeanUtils.copyProperties(attachmentDTO, attachment);
				attachment.setSectionId(section.getId());
				attachment.setCreateTime(LocalDateTime.now());
				attachment.setIsDeleted(0);
				courseAttachmentMapper.insert(attachment);
			});
		}

		return result;
	}

	@Override
	public boolean updateSectionUrl(CourseSectionDTO sectionDTO) {
		courseSectionMapper.updateSectionUrl(sectionDTO.getId(), sectionDTO.getUrl());
		return true;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean removeSectionById(Long sectionId) {
		CourseSection dbSection = getById(sectionId);
		if (dbSection == null) {
			log.error("小节不存在, id: {}", sectionId);
			return false;
		}

		// 删除小节附件
		LambdaQueryWrapper<CourseAttachment> attachmentQuery = new LambdaQueryWrapper<>();
		attachmentQuery.eq(CourseAttachment::getSectionId, sectionId);
		courseAttachmentMapper.delete(attachmentQuery);

		// 删除小节
		return removeById(sectionId);
	}

	@Override
	public List<CourseSectionDTO> getSectionsByChapterId(Long chapterId) {
		// 查询章节所有小节
		LambdaQueryWrapper<CourseSection> sectionQuery = new LambdaQueryWrapper<>();
		sectionQuery.eq(CourseSection::getChapterId, chapterId);
		sectionQuery.orderByAsc(CourseSection::getSort);
		List<CourseSection> sections = list(sectionQuery);

		if (sections.isEmpty()) {
			return new ArrayList<>();
		}

		// 获取小节ID列表
		List<Long> sectionIds = sections.stream().map(CourseSection::getId).collect(Collectors.toList());

		// 查询所有附件
		LambdaQueryWrapper<CourseAttachment> attachmentQuery = new LambdaQueryWrapper<>();
		attachmentQuery.in(CourseAttachment::getSectionId, sectionIds);
		List<CourseAttachment> attachments = courseAttachmentMapper.selectList(attachmentQuery);

		// 将附件按小节ID分组
		List<CourseSectionDTO> result = sections.stream().map(section -> {
			CourseSectionDTO sectionDTO = new CourseSectionDTO();
			BeanUtils.copyProperties(section, sectionDTO);

			// 过滤出当前小节的附件
			List<CourseAttachmentDTO> sectionAttachments = attachments.stream()
				.filter(attachment -> section.getId().equals(attachment.getSectionId()))
				.map(attachment -> {
					CourseAttachmentDTO attachmentDTO = new CourseAttachmentDTO();
					BeanUtils.copyProperties(attachment, attachmentDTO);
					return attachmentDTO;
				})
				.collect(Collectors.toList());

			sectionDTO.setAttachments(sectionAttachments);
			return sectionDTO;
		}).collect(Collectors.toList());

		return result;
	}

	@Override
	public CourseSectionDTO getSectionById(Long sectionId) {
		CourseSection section = getById(sectionId);
		if (section == null) {
			return null;
		}

		CourseSectionDTO sectionDTO = new CourseSectionDTO();
		BeanUtils.copyProperties(section, sectionDTO);

		// 获取小节附件
		LambdaQueryWrapper<CourseAttachment> attachmentQuery = new LambdaQueryWrapper<>();
		attachmentQuery.eq(CourseAttachment::getSectionId, sectionId);
		List<CourseAttachment> attachments = courseAttachmentMapper.selectList(attachmentQuery);

		List<CourseAttachmentDTO> attachmentDTOs = attachments.stream().map(attachment -> {
			CourseAttachmentDTO attachmentDTO = new CourseAttachmentDTO();
			BeanUtils.copyProperties(attachment, attachmentDTO);
			return attachmentDTO;
		}).collect(Collectors.toList());

		sectionDTO.setAttachments(attachmentDTOs);

		return sectionDTO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean sortSection(Long sectionId, Integer sort) {
		CourseSection dbSection = getById(sectionId);
		if (dbSection == null) {
			log.error("小节不存在, id: {}", sectionId);
			return false;
		}

		CourseSection section = new CourseSection();
		section.setId(sectionId);
		section.setSort(sort);
		section.setUpdateTime(LocalDateTime.now());

		return updateById(section);
	}

	@Override
	public Boolean delSectionVideo(Long sectionId, Long userId) {
		CourseSection dbSection = getById(sectionId);
		if (dbSection == null) {
			throw new BusinessException("没有该小节");
		}

		Course course = courseMapper.selectById(dbSection.getCourseId());
		System.out.println("section:" + dbSection);
		System.out.println("course: "+course);
		if (course == null) {
			throw new BusinessException("该课程没有该小节");
		}

		if (!course.getTeacherId().equals(userId)) {
			throw new BusinessException("不是该课程的教师");
		}

        return this.update(new UpdateWrapper<CourseSection>()
				.set("url", null)
				.set("update_time", LocalDateTime.now())
				.eq("id", sectionId)
		);
	}

}