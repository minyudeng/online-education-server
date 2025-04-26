package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.dmy.courseserver.mapper.TeacherMapper;
import net.dmy.courseserver.model.entity.Teacher;
import net.dmy.courseserver.service.TeacherService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 教师服务实现类
 * 
 * @author dmy
 */
@Service
@Slf4j
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {

    @Override
    public Teacher getTeacherByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUserId, userId);
        
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTeacher(Teacher teacher) {
        if (teacher == null) {
            throw new IllegalArgumentException("教师信息不能为空");
        }
        
        // 检查该用户是否已经是教师
        Teacher existTeacher = this.getTeacherByUserId(teacher.getUserId());
        if (existTeacher != null) {
            throw new IllegalArgumentException("该用户已经是教师，不能重复创建");
        }
        
        // 保存教师信息
        this.save(teacher);
        
        return teacher.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTeacher(Teacher teacher) {
        if (teacher == null || teacher.getId() == null) {
            return false;
        }
        
        return this.updateById(teacher);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeTeacherById(Long id) {
        if (id == null) {
            return false;
        }
        
        return this.removeById(id);
    }

    @Override
    public Teacher getTeacherDetail(Long id) {
        if (id == null) {
            return null;
        }
        
        return this.getById(id);
    }

    @Override
    public IPage<Teacher> pageTeachers(Page<Teacher> page, String name, Integer title, String expertise) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        wrapper.like(StringUtils.hasText(name), Teacher::getName, name)
               .eq(title != null, Teacher::getTitle, title)
               .like(StringUtils.hasText(expertise), Teacher::getExpertise, expertise);
        
        // 按评分降序，创建时间降序
        wrapper.orderByDesc(Teacher::getRating)
               .orderByDesc(Teacher::getCreateTime);
        
        return this.page(page, wrapper);
    }
} 