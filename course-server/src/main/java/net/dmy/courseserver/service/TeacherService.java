package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.entity.Teacher;

/**
 * 教师服务接口
 * 
 * @author dmy
 */
public interface TeacherService extends IService<Teacher> {

    /**
     * 根据用户ID获取教师信息
     *
     * @param userId 用户ID
     * @return 教师信息
     */
    Teacher getTeacherByUserId(Long userId);
    
    /**
     * 创建教师信息
     *
     * @param teacher 教师信息
     * @return 教师ID
     */
    Long createTeacher(Teacher teacher);
    
    /**
     * 更新教师信息
     *
     * @param teacher 教师信息
     * @return 是否成功
     */
    boolean updateTeacher(Teacher teacher);
    
    /**
     * 删除教师信息
     *
     * @param id 教师ID
     * @return 是否成功
     */
    boolean removeTeacherById(Long id);
    
    /**
     * 根据ID获取教师详情
     *
     * @param id 教师ID
     * @return 教师详情
     */
    Teacher getTeacherDetail(Long id);
    
    /**
     * 分页查询教师列表
     *
     * @param page 分页参数
     * @param name 教师姓名（模糊查询）
     * @param title 职称
     * @param expertise 专业领域（模糊查询）
     * @return 教师分页列表
     */
    IPage<Teacher> pageTeachers(Page<Teacher> page, String name, Integer title, String expertise);
} 