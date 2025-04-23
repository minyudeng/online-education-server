package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.dmy.courseserver.mapper.CourseChapterMapper;
import net.dmy.courseserver.mapper.CourseSectionMapper;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.CourseChapter;
import net.dmy.courseserver.model.entity.CourseSection;
import net.dmy.courseserver.service.CourseChapterService;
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
 * 课程章节服务实现类
 * 
 * @author dmy
 */
@Service
@Slf4j
public class CourseChapterServiceImpl extends ServiceImpl<CourseChapterMapper, CourseChapter> implements CourseChapterService {

    @Autowired
    private CourseSectionService courseSectionService;
    
    @Autowired
    private CourseSectionMapper courseSectionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createChapter(CourseChapterDTO chapterDTO) {
        CourseChapter chapter = new CourseChapter();
        BeanUtils.copyProperties(chapterDTO, chapter);
        
        // 设置默认值
        chapter.setCreateTime(LocalDateTime.now());
        chapter.setUpdateTime(LocalDateTime.now());
        chapter.setIsDeleted(0);
        
        // 如果没有设置排序，则自动设置为当前最大排序+1
        if (chapter.getSort() == null) {
            LambdaQueryWrapper<CourseChapter> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CourseChapter::getCourseId, chapterDTO.getCourseId());
            wrapper.orderByDesc(CourseChapter::getSort);
            wrapper.last("LIMIT 1");
            CourseChapter maxSortChapter = getOne(wrapper);
            
            if (maxSortChapter != null) {
                chapter.setSort(maxSortChapter.getSort() + 1);
            } else {
                chapter.setSort(1);
            }
        }
        
        // 保存章节
        save(chapter);
        
        return chapter.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateChapter(CourseChapterDTO chapterDTO) {
        CourseChapter dbChapter = getById(chapterDTO.getId());
        if (dbChapter == null) {
            log.error("章节不存在, id: {}", chapterDTO.getId());
            return false;
        }
        
        CourseChapter chapter = new CourseChapter();
        BeanUtils.copyProperties(chapterDTO, chapter);
        chapter.setUpdateTime(LocalDateTime.now());
        
        return updateById(chapter);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeChapterById(Long chapterId) {
        CourseChapter dbChapter = getById(chapterId);
        if (dbChapter == null) {
            log.error("章节不存在, id: {}", chapterId);
            return false;
        }
        
        // 删除章节下的所有小节
        LambdaQueryWrapper<CourseSection> sectionQuery = new LambdaQueryWrapper<>();
        sectionQuery.eq(CourseSection::getChapterId, chapterId);
        courseSectionMapper.delete(sectionQuery);
        
        // 删除章节
        return removeById(chapterId);
    }

    @Override
    public List<CourseChapterDTO> getChaptersByCourseId(Long courseId) {
        // 查询课程所有章节
        LambdaQueryWrapper<CourseChapter> chapterQuery = new LambdaQueryWrapper<>();
        chapterQuery.eq(CourseChapter::getCourseId, courseId);
        chapterQuery.orderByAsc(CourseChapter::getSort);
        List<CourseChapter> chapters = list(chapterQuery);
        
        if (chapters.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取章节ID列表
        List<Long> chapterIds = chapters.stream()
                .map(CourseChapter::getId)
                .collect(Collectors.toList());
        
        // 查询所有小节
        LambdaQueryWrapper<CourseSection> sectionQuery = new LambdaQueryWrapper<>();
        sectionQuery.in(CourseSection::getChapterId, chapterIds);
        sectionQuery.orderByAsc(CourseSection::getSort);
        List<CourseSection> sections = courseSectionMapper.selectList(sectionQuery);
        
        // 将小节按章节ID分组
        List<CourseChapterDTO> result = chapters.stream().map(chapter -> {
            CourseChapterDTO chapterDTO = new CourseChapterDTO();
            BeanUtils.copyProperties(chapter, chapterDTO);
            
            // 过滤出当前章节的小节
            List<CourseSectionDTO> chapterSections = sections.stream()
                    .filter(section -> chapter.getId().equals(section.getChapterId()))
                    .map(section -> {
                        CourseSectionDTO sectionDTO = new CourseSectionDTO();
                        BeanUtils.copyProperties(section, sectionDTO);
                        return sectionDTO;
                    })
                    .sorted(Comparator.comparing(CourseSectionDTO::getSort))
                    .collect(Collectors.toList());
            
            chapterDTO.setSections(chapterSections);
            return chapterDTO;
        }).collect(Collectors.toList());
        
        return result;
    }

    @Override
    public CourseChapterDTO getChapterById(Long chapterId) {
        CourseChapter chapter = getById(chapterId);
        if (chapter == null) {
            return null;
        }
        
        CourseChapterDTO chapterDTO = new CourseChapterDTO();
        BeanUtils.copyProperties(chapter, chapterDTO);
        
        // 获取章节下的小节列表
        List<CourseSectionDTO> sections = courseSectionService.getSectionsByChapterId(chapterId);
        chapterDTO.setSections(sections);
        
        return chapterDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sortChapter(Long chapterId, Integer sort) {
        CourseChapter dbChapter = getById(chapterId);
        if (dbChapter == null) {
            log.error("章节不存在, id: {}", chapterId);
            return false;
        }
        
        CourseChapter chapter = new CourseChapter();
        chapter.setId(chapterId);
        chapter.setSort(sort);
        chapter.setUpdateTime(LocalDateTime.now());
        
        return updateById(chapter);
    }
}