package net.dmy.courseserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.courseserver.model.entity.CourseCategory;
import java.util.List;

/**
 * 课程分类服务接口
 * @author dmy
 */
public interface CourseCategoryService extends IService<CourseCategory> {
    
    /**
     * 获取所有课程分类并转为树形结构
     * @return 树形结构的课程分类列表
     */
    List<CourseCategory> getTreeList();
    
    /**
     * 获取指定父分类下的子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<CourseCategory> getChildCategories(Long parentId);
    
    /**
     * 添加课程分类
     * @param category 课程分类信息
     * @return 是否添加成功
     */
    boolean addCategory(CourseCategory category);
    
    /**
     * 更新课程分类
     * @param category 课程分类信息
     * @return 是否更新成功
     */
    boolean updateCategory(CourseCategory category);
    
    /**
     * 删除课程分类
     * @param id 课程分类ID
     * @return 是否删除成功
     */
    boolean deleteCategory(Long id);
    
    /**
     * 检查分类下是否有子分类
     * @param id 分类ID
     * @return 是否有子分类
     */
    boolean hasChildren(Long id);
} 