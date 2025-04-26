package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.entity.Teacher;

/**
 * 教师Service接口
 *
 * @author dmy
 */
public interface TeacherService extends IService<Teacher> {
    
    /**
     * 分页查询教师列表
     *
     * @param page     分页参数
     * @param name     教师姓名(可选)
     * @param title    职称(可选)
     * @return 教师分页列表
     */
    Page<Teacher> pageTeachers(Page<Teacher> page, String name, Integer title);
    
    /**
     * 根据ID获取教师详情
     *
     * @param id 教师ID
     * @return 教师详情
     */
    Teacher getTeacherById(Long id);
    
    /**
     * 创建教师
     *
     * @param teacher 教师信息
     * @return 创建的教师ID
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
     * 删除教师
     *
     * @param id 教师ID
     * @return 是否成功
     */
    boolean deleteTeacher(Long id);
} 