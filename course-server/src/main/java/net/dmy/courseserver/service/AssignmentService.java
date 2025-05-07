package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import net.dmy.courseserver.model.dto.AssignmentDTO;
import net.dmy.courseserver.model.dto.GradeSubmissionDTO;
import net.dmy.courseserver.model.dto.SubmitAssignmentDTO;
import net.dmy.courseserver.model.entity.AssignmentSubmission;
import net.dmy.courseserver.model.entity.CourseAssignment;
import net.dmy.courseserver.model.vo.AssignmentForStudentVO;
import net.dmy.courseserver.model.vo.AssignmentVO;
import net.dmy.courseserver.model.vo.SubmissionVO;

import java.util.List;

/**
 * 作业服务接口
 *
 * @author dmy
 */
public interface AssignmentService extends IService<CourseAssignment> {

    /**
     * 创建作业
     * @param assignmentDTO 作业DTO
     * @param teacherId 教师ID
     * @return 作业ID
     */
    Long createAssignment(AssignmentDTO assignmentDTO, Long teacherId);

    /**
     * 更新作业
     * @param assignmentDTO 作业DTO
     * @return 是否成功
     */
    boolean updateAssignment(AssignmentDTO assignmentDTO);

    /**
     * 删除作业
     * @param assignmentId 作业ID
     * @return 是否成功
     */
    boolean removeAssignment(Long assignmentId);

    /**
     * 获取作业详情
     * @param assignmentId 作业ID
     * @return 作业详情
     */
    AssignmentVO getAssignmentDetail(Long assignmentId);

    /**
     * 获取课程下的作业列表
     * @param courseId 课程ID
     * @return 作业列表
     */
    List<AssignmentVO> getAssignmentsByCourse(Long courseId);

    /**
     * 获取教师创建的所有作业
     * @param teacherId 教师ID
     * @param status 状态筛选
     * @param courseId 课程筛选
     * @param keyword 关键词
     * @return 作业列表
     */
    List<AssignmentVO> getAssignmentsByTeacher(Long teacherId, Integer status, Long courseId, String keyword);

    /**
     * 获取作业提交列表
     * @param assignmentId 作业ID
     * @param status 状态
     * @return 提交列表
     */
    List<SubmissionVO> getSubmissionsByAssignment(Long assignmentId, String status);
    
    /**
     * 分页获取教师的所有作业提交
     * @param teacherId 教师ID
     * @param current 当前页
     * @param size 每页大小
     * @param status 状态筛选
     * @param courseId 课程筛选
     * @param keyword 关键词
     * @return 分页提交列表
     */
    PageInfo<SubmissionVO> getTeacherSubmissions(Long teacherId, int current, int size, 
                                                 String status, Long courseId, String keyword);
    
    /**
     * 获取提交详情
     * @param submissionId 提交ID
     * @return 提交详情
     */
    SubmissionVO getSubmissionDetail(Long submissionId);

    
    /**
     * 批改作业
     * @param gradeDTO 批改信息
     * @return 是否成功
     */
    boolean gradeSubmission(GradeSubmissionDTO gradeDTO);

    List<AssignmentForStudentVO> getAssignmentsForStudent(Long courseId, Long studentId);
} 