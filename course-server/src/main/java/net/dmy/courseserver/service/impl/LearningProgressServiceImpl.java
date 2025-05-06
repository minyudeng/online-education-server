package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.dmy.courseserver.mapper.CourseSectionMapper;
import net.dmy.courseserver.mapper.LearningProgressMapper;
import net.dmy.courseserver.model.entity.CourseSection;
import net.dmy.courseserver.model.entity.LearningProgress;
import net.dmy.courseserver.service.LearningProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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

    @Override
    public LearningProgress getProgress(Long userId, Long courseId, Long sectionId) {
        return learningProgressMapper.getProgress(userId, courseId, sectionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveProgress(LearningProgress learningProgress) {
        // 检查记录是否已存在
        LearningProgress existProgress = getProgress(
                learningProgress.getUserId(),
                learningProgress.getCourseId(),
                learningProgress.getSectionId()
        );

        if (existProgress != null) {
            // 更新现有记录
            learningProgress.setId(existProgress.getId());
            learningProgress.setUpdateTime(LocalDateTime.now());
            return this.updateById(learningProgress);
        } else {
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
        sectionWrapper.eq(CourseSection::getCourseId, courseId)
                .eq(CourseSection::getIsDeleted, 0);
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
        } else {
            // 更新进度为已完成
            progress.setProgress(100);
            progress.setStatus(2); // 已完成
            progress.setUpdateTime(LocalDateTime.now());
            return this.updateById(progress);
        }
    }
} 