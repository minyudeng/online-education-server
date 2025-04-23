package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.dto.CourseSectionDTO;
import net.dmy.courseserver.model.entity.CourseSection;

import java.util.List;

/**
 * 课程小节服务接口
 * 
 * @author dmy
 */
public interface CourseSectionService extends IService<CourseSection> {

    /**
     * 创建小节
     *
     * @param sectionDTO 小节DTO
     * @return 小节ID
     */
    Long createSection(CourseSectionDTO sectionDTO);
    
    /**
     * 更新小节
     *
     * @param sectionDTO 小节DTO
     * @return 是否成功
     */
    boolean updateSection(CourseSectionDTO sectionDTO);
    
    /**
     * 删除小节
     *
     * @param sectionId 小节ID
     * @return 是否成功
     */
    boolean removeSectionById(Long sectionId);
    
    /**
     * 根据章节ID获取小节列表
     *
     * @param chapterId 章节ID
     * @return 小节列表
     */
    List<CourseSectionDTO> getSectionsByChapterId(Long chapterId);
    
    /**
     * 获取小节详情
     *
     * @param sectionId 小节ID
     * @return 小节详情
     */
    CourseSectionDTO getSectionById(Long sectionId);
    
    /**
     * 排序小节
     *
     * @param sectionId 小节ID
     * @param sort 排序值
     * @return 是否成功
     */
    boolean sortSection(Long sectionId, Integer sort);
    
    /**
     * 设置小节免费状态
     *
     * @param sectionId 小节ID
     * @param isFree 是否免费
     * @return 是否成功
     */
    boolean setFreeStatus(Long sectionId, Integer isFree);
} 