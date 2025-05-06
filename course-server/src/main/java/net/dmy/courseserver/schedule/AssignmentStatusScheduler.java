package net.dmy.courseserver.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.courseserver.mapper.CourseAssignmentMapper;
import net.dmy.courseserver.model.entity.CourseAssignment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 作业状态定时更新任务
 * 定时检查作业状态，更新为当前应有状态
 *
 * @author dmy
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AssignmentStatusScheduler {

    private final CourseAssignmentMapper courseAssignmentMapper;

    /**
     * 每5分钟执行一次状态更新
     * 检查并自动更新作业状态：
     * 1. 将已超过开始时间但状态仍为"待开始"的作业更新为"进行中"
     * 2. 将已超过截止时间但状态仍为"进行中"的作业更新为"已截止"
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void updateAssignmentStatus() {
        LocalDateTime now = LocalDateTime.now();
        log.info("开始执行作业状态自动更新任务：{}", now);
        
        try {
            // 更新待开始->进行中状态
            LambdaUpdateWrapper<CourseAssignment> updateToPendingWrapper = new LambdaUpdateWrapper<>();
            updateToPendingWrapper.eq(CourseAssignment::getStatus, 0) // 当前状态为待开始
                    .le(CourseAssignment::getStartTime, now) // 开始时间已过
                    .gt(CourseAssignment::getDeadline, now) // 截止时间未到
                    .set(CourseAssignment::getStatus, 1) // 设置为进行中
                    .set(CourseAssignment::getUpdateTime, now);
            
            int pendingCount = courseAssignmentMapper.update(null, updateToPendingWrapper);
            
            // 更新进行中->已截止状态
            LambdaUpdateWrapper<CourseAssignment> updateToEndedWrapper = new LambdaUpdateWrapper<>();
            updateToEndedWrapper.eq(CourseAssignment::getStatus, 1) // 当前状态为进行中
                    .le(CourseAssignment::getDeadline, now) // 截止时间已过
                    .set(CourseAssignment::getStatus, 2) // 设置为已截止
                    .set(CourseAssignment::getUpdateTime, now);
            
            int endedCount = courseAssignmentMapper.update(null, updateToEndedWrapper);
            
            log.info("作业状态自动更新完成：待开始->进行中: {} 个, 进行中->已截止: {} 个", pendingCount, endedCount);
        } catch (Exception e) {
            log.error("作业状态自动更新任务执行失败", e);
        }
    }
} 