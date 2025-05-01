package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.dto.CourseAttachmentDTO;
import net.dmy.courseserver.model.entity.CourseAttachment;

import java.util.List;

/**
 * @author dmy
 * @date 2025−05−01
 */
public interface CourseAttachmentService extends IService<CourseAttachment> {

    /**
     * 创建课程附件
     * @param attachmentDTO 附件DTO
     * @return 创建后的附件对象
     */
    CourseAttachment createAttachment(CourseAttachmentDTO attachmentDTO);

    /**
     * 根据小节ID获取附件列表
     * @param sectionId 小节ID
     * @return 附件列表
     */
    List<CourseAttachment> getAttachmentsBySectionId(Long sectionId);

    Boolean deleteAttachment(Long attachmentId);
}