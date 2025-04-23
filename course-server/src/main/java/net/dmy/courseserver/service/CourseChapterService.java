package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.dto.CourseChapterDTO;
import net.dmy.courseserver.model.entity.CourseChapter;

import java.util.List;

/**
 * 课程章节服务接口
 * 
 * @author dmy
 */
public interface CourseChapterService extends IService<CourseChapter> {

    /**
     * 创建章节
     *
     * @param chapterDTO 章节DTO
     * @return 章节ID
     */
    Long createChapter(CourseChapterDTO chapterDTO);
    
    /**
     * 更新章节
     *
     * @param chapterDTO 章节DTO
     * @return 是否成功
     */
    boolean updateChapter(CourseChapterDTO chapterDTO);
    
    /**
     * 删除章节
     *
     * @param chapterId 章节ID
     * @return 是否成功
     */
    boolean removeChapterById(Long chapterId);
    
    /**
     * 根据课程ID获取章节列表
     *
     * @param courseId 课程ID
     * @return 章节列表
     */
    List<CourseChapterDTO> getChaptersByCourseId(Long courseId);
    
    /**
     * 获取章节详情
     *
     * @param chapterId 章节ID
     * @return 章节详情
     */
    CourseChapterDTO getChapterById(Long chapterId);
    
    /**
     * 排序章节
     *
     * @param chapterId 章节ID
     * @param sort 排序值
     * @return 是否成功
     */
    boolean sortChapter(Long chapterId, Integer sort);
} 