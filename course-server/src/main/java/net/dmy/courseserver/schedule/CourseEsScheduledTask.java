package net.dmy.courseserver.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import net.dmy.courseserver.mapper.CourseMapper;
import net.dmy.courseserver.mapper.TeacherMapper;
import net.dmy.courseserver.model.document.CourseDocument;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.model.enums.CourseStatusEnum;
import net.dmy.courseserver.repository.CourseDocumentRepository;
import net.dmy.courseserver.service.CourseReviewService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 课程ES同步定时任务
 *
 * @author dmy
 */
@Component
@Slf4j
public class CourseEsScheduledTask {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private CourseReviewService courseReviewService;

    @Autowired
    private CourseDocumentRepository courseDocumentRepository;

    /**
     * 每5分钟执行一次同步
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void syncCoursesToElasticsearch() {
        log.info("开始执行课程ES同步定时任务");
        try {
            // 删除所有索引数据
            courseDocumentRepository.deleteAll();
            log.info("已清空Elasticsearch课程索引");
            
            // 查询所有已发布的课程
            List<Course> publishedCourses = courseMapper.selectList(
                    new LambdaQueryWrapper<Course>()
                            .eq(Course::getStatus, CourseStatusEnum.PUBLISHED.getCode())
                            .eq(Course::getIsDeleted, 0)
            );
            
            log.info("找到 {} 个已发布课程需要同步到Elasticsearch", publishedCourses.size());
            
            if (!publishedCourses.isEmpty()) {
                // 批量转换为DocumentCourse，并处理可能的异常
                List<CourseDocument> documents = new ArrayList<>();
                for (Course course : publishedCourses) {
                    try {
                        CourseDocument doc = convertToDocument(course);
                        documents.add(doc);
                    } catch (Exception e) {
                        log.error("转换课程到ES文档失败, id: {}, 错误: {}", course.getId(), e.getMessage());
                        // 继续处理下一个课程
                    }
                }
                
                if (!documents.isEmpty()) {
                    // 批量保存到Elasticsearch
                    courseDocumentRepository.saveAll(documents);
                    log.info("成功将 {} 个课程同步到Elasticsearch", documents.size());
                }
            }
        } catch (Exception e) {
            log.error("课程ES同步定时任务执行失败", e);
        }
    }

    /**
     * 将Course实体转换为CourseDocument
     */
    private CourseDocument convertToDocument(Course course) {
        CourseDocument document = new CourseDocument();
        BeanUtils.copyProperties(course, document, "createTime"); // 排除createTime属性，手动处理
        
        // 获取课程平均评分
        Double avgRating = courseReviewService.getAvgRatingByCourseId(course.getId());
        document.setAvgRating(avgRating != null ? avgRating : 0.0);
        
        // 获取教师名称
        Teacher teacher = teacherMapper.selectOne(
                new LambdaQueryWrapper<Teacher>().eq(Teacher::getUserId, course.getTeacherId())
        );
        if (teacher != null) {
            document.setTeacherName(teacher.getName());
        }
        
        // 明确设置createTime，确保格式正确
        if (course.getCreateTime() != null) {
            document.setCreateTime(course.getCreateTime());
        }
        
        return document;
    }
    
    /**
     * 手动触发同步
     */
    public boolean manualSyncCourses() {
        try {
            syncCoursesToElasticsearch();
            return true;
        } catch (Exception e) {
            log.error("手动同步课程到ES失败", e);
            return false;
        }
    }
} 