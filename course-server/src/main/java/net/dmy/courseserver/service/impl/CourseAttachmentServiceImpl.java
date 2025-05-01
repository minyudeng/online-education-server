package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.courseserver.mapper.CourseAttachmentMapper;
import net.dmy.courseserver.model.dto.CourseAttachmentDTO;
import net.dmy.courseserver.model.entity.CourseAttachment;
import net.dmy.courseserver.service.CourseAttachmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author dmy
 * @date 2025−05−01
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CourseAttachmentServiceImpl extends ServiceImpl<CourseAttachmentMapper, CourseAttachment>
implements CourseAttachmentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CourseAttachment createAttachment(CourseAttachmentDTO attachmentDTO) {
        log.info("创建课程附件: {}", attachmentDTO);
        
        CourseAttachment attachment = new CourseAttachment();
        BeanUtils.copyProperties(attachmentDTO, attachment);
        
        // 设置创建时间
        attachment.setCreateTime(LocalDateTime.now());
        attachment.setIsDeleted(0);
        
        // 保存到数据库
        boolean saved = this.save(attachment);
        if (!saved) {
            log.error("课程附件保存失败: {}", attachmentDTO);
            throw new RuntimeException("课程附件保存失败");
        }
        
        return attachment;
    }

    @Override
    public List<CourseAttachment> getAttachmentsBySectionId(Long sectionId) {
        log.info("获取小节附件列表, sectionId: {}", sectionId);
        
        LambdaQueryWrapper<CourseAttachment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseAttachment::getSectionId, sectionId);
        
        return this.list(wrapper);
    }
}