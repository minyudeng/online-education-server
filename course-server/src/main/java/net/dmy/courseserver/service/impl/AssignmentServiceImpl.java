package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.courseserver.feign.FileFeignClient;
import net.dmy.courseserver.feign.UserFeignClient;
import net.dmy.courseserver.mapper.AssignmentSubmissionMapper;
import net.dmy.courseserver.mapper.CourseAssignmentMapper;
import net.dmy.courseserver.mapper.CourseMapper;
import net.dmy.courseserver.model.dto.AssignmentDTO;
import net.dmy.courseserver.model.dto.GradeSubmissionDTO;
import net.dmy.courseserver.model.entity.AssignmentSubmission;
import net.dmy.courseserver.model.entity.Course;
import net.dmy.courseserver.model.entity.CourseAssignment;
import net.dmy.courseserver.model.vo.AssignmentForStudentVO;
import net.dmy.courseserver.model.vo.AssignmentVO;
import net.dmy.courseserver.model.vo.SubmissionVO;
import net.dmy.courseserver.service.AssignmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 作业服务实现类
 *
 * @author dmy
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentServiceImpl extends ServiceImpl<CourseAssignmentMapper, CourseAssignment> implements AssignmentService {

    private final CourseMapper courseMapper;
    private final AssignmentSubmissionMapper submissionMapper;
    private final UserFeignClient userFeignClient;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAssignment(AssignmentDTO assignmentDTO, Long teacherId) {
        // 验证课程所有权
        Course course = courseMapper.selectById(assignmentDTO.getCourseId());
        if (course == null || !course.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("无权限创建该课程的作业");
        }

        // 创建作业
        CourseAssignment assignment = new CourseAssignment();
        BeanUtils.copyProperties(assignmentDTO, assignment);

        // 设置作业状态
        LocalDateTime now = LocalDateTime.now();
        
        // 处理前端传来的日期字符串
        if (StringUtils.hasText(assignmentDTO.getStartTime())) {
            try {
                assignment.setStartTime(LocalDateTime.parse(assignmentDTO.getStartTime().replace(" ", "T")));
            } catch (Exception e) {
                log.warn("解析开始时间失败: {}", assignmentDTO.getStartTime(), e);
                assignment.setStartTime(now);
            }
        } else {
            assignment.setStartTime(now);
        }
        
        if (StringUtils.hasText(assignmentDTO.getDeadline())) {
            try {
                assignment.setDeadline(LocalDateTime.parse(assignmentDTO.getDeadline().replace(" ", "T")));
            } catch (Exception e) {
                log.warn("解析截止时间失败: {}", assignmentDTO.getDeadline(), e);
                // 截止时间设置为一周后
                assignment.setDeadline(now.plusDays(7));
            }
        }
        
        // 根据开始时间和截止时间确定状态
        if (now.isBefore(assignment.getStartTime())) {
            assignment.setStatus(0); // 待开始
        } else if (assignment.getDeadline() != null && now.isAfter(assignment.getDeadline())) {
            assignment.setStatus(2); // 已截止
        } else {
            assignment.setStatus(1); // 进行中
        }

        assignment.setCreateTime(now);
        assignment.setUpdateTime(now);
        assignment.setIsDeleted(0);

        save(assignment);
        return assignment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAssignment(AssignmentDTO assignmentDTO) {
        CourseAssignment assignment = getById(assignmentDTO.getId());
        if (assignment == null) {
            return false;
        }

        // 保留原始日期，以免被覆盖
        LocalDateTime originalStartTime = assignment.getStartTime();
        LocalDateTime originalDeadline = assignment.getDeadline();
        
        BeanUtils.copyProperties(assignmentDTO, assignment);
        
        // 处理前端传来的日期字符串
        if (StringUtils.hasText(assignmentDTO.getStartTime())) {
            try {
                assignment.setStartTime(LocalDateTime.parse(assignmentDTO.getStartTime().replace(" ", "T")));
            } catch (Exception e) {
                log.warn("解析开始时间失败: {}", assignmentDTO.getStartTime(), e);
                assignment.setStartTime(originalStartTime);
            }
        }
        
        if (StringUtils.hasText(assignmentDTO.getDeadline())) {
            try {
                assignment.setDeadline(LocalDateTime.parse(assignmentDTO.getDeadline().replace(" ", "T")));
            } catch (Exception e) {
                log.warn("解析截止时间失败: {}", assignmentDTO.getDeadline(), e);
                assignment.setDeadline(originalDeadline);
            }
        }
        
        // 更新状态
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(assignment.getStartTime())) {
            assignment.setStatus(0); // 待开始
        } else if (assignment.getDeadline() != null && now.isAfter(assignment.getDeadline())) {
            assignment.setStatus(2); // 已截止
        } else {
            assignment.setStatus(1); // 进行中
        }
        
        assignment.setUpdateTime(now);
        return updateById(assignment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeAssignment(Long assignmentId) {
        // 逻辑删除作业
        return removeById(assignmentId);
    }

    @Override
    public AssignmentVO getAssignmentDetail(Long assignmentId) {
        CourseAssignment assignment = getById(assignmentId);
        if (assignment == null) {
            return null;
        }
        
        // 检查和更新作业状态
        LocalDateTime now = LocalDateTime.now();
        boolean needUpdate = false;
        
        // 如果当前是待开始状态，但开始时间已过，更新为进行中
        if (assignment.getStatus() == 0 && now.isAfter(assignment.getStartTime())
            && assignment.getDeadline() != null && now.isBefore(assignment.getDeadline())) {
            assignment.setStatus(1);
            needUpdate = true;
        }
        // 如果当前是进行中状态，但截止时间已过，更新为已截止
        else if (assignment.getStatus() == 1 && assignment.getDeadline() != null 
                && now.isAfter(assignment.getDeadline())) {
            assignment.setStatus(2);
            needUpdate = true;
        }
        
        if (needUpdate) {
            assignment.setUpdateTime(now);
            updateById(assignment);
            log.info("更新作业状态: ID={}, 新状态={}", assignmentId, assignment.getStatus());
        }
        
        return convertToAssignmentVO(assignment);
    }

    @Override
    public List<AssignmentVO> getAssignmentsByCourse(Long courseId) {
        // 查询前先更新所有作业的状态
        updateAssignmentStatusBeforeQuery();
        
        LambdaQueryWrapper<CourseAssignment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseAssignment::getCourseId, courseId)
               .orderByDesc(CourseAssignment::getCreateTime);
        
        List<CourseAssignment> assignments = list(wrapper);
        return assignments.stream().map(this::convertToAssignmentVO).collect(Collectors.toList());
    }

    @Override
    public List<AssignmentVO> getAssignmentsByTeacher(Long teacherId, Integer status, Long courseId, String keyword) {
        // 查询前先更新所有作业的状态
        updateAssignmentStatusBeforeQuery();
        
        // 先查询教师的所有课程
        LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
        courseWrapper.eq(Course::getTeacherId, teacherId);
        List<Course> courses = courseMapper.selectList(courseWrapper);
        
        if (courses.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 课程ID到名称的映射
        Map<Long, String> courseMap = courses.stream()
            .collect(Collectors.toMap(Course::getId, Course::getTitle));
        
        // 构建作业查询条件
        LambdaQueryWrapper<CourseAssignment> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CourseAssignment::getCourseId, courses.stream().map(Course::getId).collect(Collectors.toList()));
        
        // 添加筛选条件
        if (status != null) {
            wrapper.eq(CourseAssignment::getStatus, status);
        }
        
        if (courseId != null) {
            wrapper.eq(CourseAssignment::getCourseId, courseId);
        }
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(CourseAssignment::getTitle, keyword);
        }
        
        wrapper.orderByDesc(CourseAssignment::getCreateTime);
        
        // 查询作业并转换为VO
        List<CourseAssignment> assignments = list(wrapper);
        return assignments.stream().map(assignment -> {
            AssignmentVO vo = convertToAssignmentVO(assignment);
            vo.setCourseName(courseMap.get(assignment.getCourseId()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SubmissionVO> getSubmissionsByAssignment(Long assignmentId, String status) {
        LambdaQueryWrapper<AssignmentSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssignmentSubmission::getAssignmentId, assignmentId);
        
        if ("pending".equals(status)) {
            wrapper.eq(AssignmentSubmission::getStatus, 0);
        } else if ("graded".equals(status)) {
            wrapper.eq(AssignmentSubmission::getStatus, 1);
        }
        
        wrapper.orderByDesc(AssignmentSubmission::getSubmitTime);
        
        List<AssignmentSubmission> submissions = submissionMapper.selectList(wrapper);
        // 获取所有用户ID
        List<Long> userIds = submissions.stream()
            .map(AssignmentSubmission::getUserId)
            .distinct()
            .collect(Collectors.toList());
            
        // 构建用户ID到用户信息的映射
        Map<Long, UserDTO> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            try {
                // 批量获取用户信息
                for (Long userId : userIds) {
                    UserDTO userDTO = userFeignClient.getUserById(userId).getData();
                    if (userDTO != null) {
                        userMap.put(userId, userDTO);
                    }
                }
            } catch (Exception e) {
                log.error("获取用户信息失败", e);
            }
        }
        
        // 将用户映射传递给转换方法
        return submissions.stream()
            .map(submission -> convertToSubmissionVO(submission, userMap))
            .collect(Collectors.toList());
    }

    @Override
    public PageInfo<SubmissionVO> getTeacherSubmissions(Long teacherId, int current, int size,
                                                      String status, Long courseId, String keyword) {
        // 查询教师的所有课程
        LambdaQueryWrapper<Course> courseWrapper = new LambdaQueryWrapper<>();
        courseWrapper.eq(Course::getTeacherId, teacherId);
        List<Course> courses = courseMapper.selectList(courseWrapper);
        
        if (courses.isEmpty()) {
            return new PageInfo<>(new ArrayList<>());
        }
        
        List<Long> courseIds = courses.stream().map(Course::getId).collect(Collectors.toList());
        
        // 查询课程下的所有作业
        LambdaQueryWrapper<CourseAssignment> assignmentWrapper = new LambdaQueryWrapper<>();
        assignmentWrapper.in(CourseAssignment::getCourseId, courseIds);
        if (courseId != null) {
            assignmentWrapper.eq(CourseAssignment::getCourseId, courseId);
        }
        List<CourseAssignment> assignments = list(assignmentWrapper);
        
        if (assignments.isEmpty()) {
            return new PageInfo<>(new ArrayList<>());
        }
        
        List<Long> assignmentIds = assignments.stream().map(CourseAssignment::getId).collect(Collectors.toList());
        
        // 创建映射关系
        Map<Long, Course> courseMap = courses.stream().collect(Collectors.toMap(Course::getId, Function.identity()));
        Map<Long, CourseAssignment> assignmentMap = assignments.stream().collect(Collectors.toMap(CourseAssignment::getId, Function.identity()));
        
        // 分页查询提交记录
        PageHelper.startPage(current, size);
        LambdaQueryWrapper<AssignmentSubmission> submissionWrapper = new LambdaQueryWrapper<>();
        submissionWrapper.in(AssignmentSubmission::getAssignmentId, assignmentIds);
        
        if ("pending".equals(status)) {
            submissionWrapper.eq(AssignmentSubmission::getStatus, 0);
        } else if ("graded".equals(status)) {
            submissionWrapper.eq(AssignmentSubmission::getStatus, 1);
        }
        
        submissionWrapper.orderByDesc(AssignmentSubmission::getSubmitTime);
        List<AssignmentSubmission> submissions = submissionMapper.selectList(submissionWrapper);
        
        // 获取用户信息
        List<Long> userIds = submissions.stream()
            .map(AssignmentSubmission::getUserId)
            .distinct()
            .collect(Collectors.toList());
        
        Map<Long, UserDTO> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            try {
                // 批量获取用户信息
                for (Long userId : userIds) {
                    UserDTO userDTO = userFeignClient.getUserById(userId).getData();
                    if (userDTO != null) {
                        userMap.put(userId, userDTO);
                    }
                }
            } catch (Exception e) {
                log.error("获取用户信息失败", e);
            }
        }
        
        // 转换为VO并填充相关信息
        List<SubmissionVO> submissionVOs = submissions.stream().map(submission -> {
            SubmissionVO vo = convertToSubmissionVO(submission, userMap);
            CourseAssignment assignment = assignmentMap.get(submission.getAssignmentId());
            if (assignment != null) {
                vo.setAssignment(assignment.getTitle());
                Course course = courseMap.get(assignment.getCourseId());
                if (course != null) {
                    vo.setCourse(course.getTitle());
                }
            }
            return vo;
        }).collect(Collectors.toList());
        
        // 过滤关键词（如果有的话）
        if (StringUtils.hasText(keyword)) {
            submissionVOs = submissionVOs.stream()
                .filter(vo -> vo.getAssignment().contains(keyword) || 
                             vo.getCourse().contains(keyword) || 
                             vo.getStudent().contains(keyword))
                .collect(Collectors.toList());
        }
        
        return new PageInfo<>(submissionVOs);
    }

    @Override
    public SubmissionVO getSubmissionDetail(Long submissionId) {
        AssignmentSubmission submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            return null;
        }
        
        Map<Long, UserDTO> userMap = new HashMap<>();
        try {
            // 获取学生信息
            UserDTO userDTO = userFeignClient.getUserById(submission.getUserId()).getData();
            if (userDTO != null) {
                userMap.put(submission.getUserId(), userDTO);
            }
        } catch (Exception e) {
            log.error("获取用户信息失败: userId={}", submission.getUserId(), e);
        }
        
        SubmissionVO vo = convertToSubmissionVO(submission, userMap);
        
        // 获取作业信息，丰富VO的数据
        CourseAssignment assignment = getById(submission.getAssignmentId());
        if (assignment != null) {
            vo.setAssignment(assignment.getTitle());
            
            // 获取课程信息
            Course course = courseMapper.selectById(assignment.getCourseId());
            if (course != null) {
                vo.setCourse(course.getTitle());
            }
        }
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean gradeSubmission(GradeSubmissionDTO gradeDTO) {
        AssignmentSubmission submission = submissionMapper.selectById(gradeDTO.getId());
        if (submission == null) {
            return false;
        }
        
        // 更新批改信息 
        submission.setScore(gradeDTO.getScore());
        submission.setFeedback(gradeDTO.getFeedback());
        submission.setStatus(1); // 设置为已批改
        submission.setGradeTime(LocalDateTime.now());
        
        return submissionMapper.updateById(submission) > 0;
    }

    @Override
    public List<AssignmentForStudentVO> getAssignmentsForStudent(Long courseId, Long studentId) {
        // 获取课程下的所有作业
        List<CourseAssignment> assignments = list(
                new LambdaQueryWrapper<CourseAssignment>()
                        .eq(CourseAssignment::getCourseId, courseId)
                        .orderByDesc(CourseAssignment::getCreateTime)
        );
        
        if (assignments.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取学生的所有提交记录
        List<AssignmentSubmission> submissions = submissionMapper.selectList(
                new LambdaQueryWrapper<AssignmentSubmission>()
                        .eq(AssignmentSubmission::getUserId, studentId)
        );
        
        // 将提交记录转换为Map，方便查找
        Map<Long, AssignmentSubmission> submissionMap = submissions.stream()
                .collect(Collectors.toMap(AssignmentSubmission::getAssignmentId, Function.identity()));

        // 转换作业列表为VO
        return assignments.stream().map(assignment -> {
            AssignmentForStudentVO vo = new AssignmentForStudentVO();
            vo.setAssignmentId(assignment.getId());
            vo.setTitle(assignment.getTitle());
            vo.setDescription(assignment.getDescription());
            
            // 设置截止时间
            if (assignment.getDeadline() != null) {
                vo.setDeadline(assignment.getDeadline().format(dateFormatter));
            }
            
            // 获取提交记录
            AssignmentSubmission submission = submissionMap.get(assignment.getId());
            if (submission != null) {
                vo.setSubmissionId(submission.getId());
                vo.setScore(submission.getScore());
                vo.setFeedback(submission.getFeedback());
                vo.setStatus(submission.getStatus() == 0 ? "pending" : "graded");
            } else {
                // 判断作业状态
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(assignment.getStartTime())) {
                    vo.setStatus("not_started");
                } else if (now.isAfter(assignment.getDeadline())) {
                    vo.setStatus("expired");
                } else {
                    vo.setStatus("not_submitted");
                }
            }

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 将作业实体转换为VO
     */
    private AssignmentVO convertToAssignmentVO(CourseAssignment assignment) {
        AssignmentVO vo = new AssignmentVO();
        BeanUtils.copyProperties(assignment, vo);
        
        // 格式化日期时间
        if (assignment.getStartTime() != null) {
            vo.setStartTime(assignment.getStartTime().format(dateFormatter));
        }
        
        if (assignment.getDeadline() != null) {
            vo.setDueDate(assignment.getDeadline().format(dateFormatter));
        }
        
        // 设置状态文本
        switch (assignment.getStatus()) {
            case 0:
                vo.setStatusText("待开始");
                break;
            case 1:
                vo.setStatusText("进行中");
                break;
            case 2:
                vo.setStatusText("已截止");
                break;
            default:
                vo.setStatusText("未知状态");
        }
        
        // 统计提交情况
        LambdaQueryWrapper<AssignmentSubmission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AssignmentSubmission::getAssignmentId, assignment.getId());
        long submissions = submissionMapper.selectCount(wrapper);
        vo.setSubmissions((int) submissions);
        
        // 统计待批改
        wrapper.clear();
        wrapper.eq(AssignmentSubmission::getAssignmentId, assignment.getId())
               .eq(AssignmentSubmission::getStatus, 0);
        long pending = submissionMapper.selectCount(wrapper);
        vo.setPending((int) pending);
        
        // 统计已批改
        vo.setGraded((int) (submissions - pending));
        
        return vo;
    }
    
    /**
     * 将提交实体转换为VO
     */
    private SubmissionVO convertToSubmissionVO(AssignmentSubmission submission, Map<Long, UserDTO> userMap) {
        SubmissionVO vo = new SubmissionVO();
        BeanUtils.copyProperties(submission, vo);
        
        // 设置状态
        vo.setStatus(submission.getStatus() == 0 ? "pending" : "graded");
        
        // 格式化日期时间
        if (submission.getSubmitTime() != null) {
            vo.setSubmittedAt(submission.getSubmitTime().format(dateFormatter));
        }
        
        if (submission.getGradeTime() != null) {
            vo.setGradedAt(submission.getGradeTime().format(dateFormatter));
        }
        
        // 设置学生信息
        Long userId = submission.getUserId();
        vo.setUserId(userId);
        
        // 从映射中获取用户信息
        UserDTO userDTO = userMap.get(userId);
        if (userDTO != null) {
            vo.setStudent(userDTO.getNickName() != null ? userDTO.getNickName() : userDTO.getUserName());
        } else {
            vo.setStudent("未知用户");
        }
        
        return vo;
    }

    /**
     * 查询前更新作业状态
     * 将已超过开始时间的"待开始"作业更新为"进行中"
     * 将已超过截止时间的"进行中"作业更新为"已截止"
     */
    private void updateAssignmentStatusBeforeQuery() {
        LocalDateTime now = LocalDateTime.now();
        
        try {
            // 更新待开始->进行中状态
            LambdaUpdateWrapper<CourseAssignment> updateToPendingWrapper = new LambdaUpdateWrapper<>();
            updateToPendingWrapper.eq(CourseAssignment::getStatus, 0) // 当前状态为待开始
                    .le(CourseAssignment::getStartTime, now) // 开始时间已过
                    .gt(CourseAssignment::getDeadline, now) // 截止时间未到
                    .set(CourseAssignment::getStatus, 1) // 设置为进行中
                    .set(CourseAssignment::getUpdateTime, now);
            
            int pendingCount = getBaseMapper().update(null, updateToPendingWrapper);
            
            // 更新进行中->已截止状态
            LambdaUpdateWrapper<CourseAssignment> updateToEndedWrapper = new LambdaUpdateWrapper<>();
            updateToEndedWrapper.eq(CourseAssignment::getStatus, 1) // 当前状态为进行中
                    .le(CourseAssignment::getDeadline, now) // 截止时间已过
                    .set(CourseAssignment::getStatus, 2) // 设置为已截止
                    .set(CourseAssignment::getUpdateTime, now);
            
            int endedCount = getBaseMapper().update(null, updateToEndedWrapper);
            
            if (pendingCount > 0 || endedCount > 0) {
                log.info("查询前更新作业状态：待开始->进行中: {} 个, 进行中->已截止: {} 个", pendingCount, endedCount);
            }
        } catch (Exception e) {
            log.error("查询前更新作业状态失败", e);
        }
    }

    // 添加原始convertToSubmissionVO方法
    private SubmissionVO convertToSubmissionVO(AssignmentSubmission submission) {
        // 针对单个提交记录获取用户信息
        Map<Long, UserDTO> userMap = new HashMap<>();
        try {
            UserDTO userDTO = userFeignClient.getUserById(submission.getUserId()).getData();
            if (userDTO != null) {
                userMap.put(submission.getUserId(), userDTO);
            }
        } catch (Exception e) {
            log.error("获取用户信息失败: userId={}", submission.getUserId(), e);
        }
        
        return convertToSubmissionVO(submission, userMap);
    }
} 