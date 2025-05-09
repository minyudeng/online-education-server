package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.dmy.courseserver.mapper.CourseCategoryMapper;
import net.dmy.courseserver.model.entity.CourseCategory;
import net.dmy.courseserver.service.CourseCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程分类服务实现类
 * @author dmy
 */
@Service
public class CourseCategoryServiceImpl extends ServiceImpl<CourseCategoryMapper, CourseCategory> implements CourseCategoryService {

    @Override
    public List<CourseCategory> getTreeList() {
        // 查询所有分类
        LambdaQueryWrapper<CourseCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(CourseCategory::getSort);
        List<CourseCategory> allCategories = this.list(queryWrapper);
        
        // 获取顶级分类
        List<CourseCategory> rootCategories = allCategories.stream()
                .filter(category -> category.getParentId() == 0)
                .collect(Collectors.toList());
        
        // 递归构建树结构
        return buildTreeList(rootCategories, allCategories);
    }
    
    @Override
    public List<CourseCategory> getChildCategories(Long parentId) {
        LambdaQueryWrapper<CourseCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseCategory::getParentId, parentId);
        queryWrapper.orderByAsc(CourseCategory::getSort);
        return this.list(queryWrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCategory(CourseCategory category) {
        // 设置创建时间和更新时间
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        category.setCreateTime(now);
        category.setUpdateTime(now);
        
        // 默认为显示状态
        if (category.getIsShow() != 0) {
            category.setIsShow(1);
        }
        
        return this.save(category);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(CourseCategory category) {
        // 设置更新时间
        category.setUpdateTime(Timestamp.valueOf(LocalDateTime.now()));
        return this.updateById(category);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        if (hasChildren(id)) {
            return false;
        }
        
        return this.removeById(id);
    }
    
    @Override
    public boolean hasChildren(Long id) {
        LambdaQueryWrapper<CourseCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourseCategory::getParentId, id);
        return this.count(queryWrapper) > 0;
    }
    
    /**
     * 递归构建树形结构
     * @param parentList 父级分类列表
     * @param allCategories 所有分类列表
     * @return 树形结构分类列表
     */
    private List<CourseCategory> buildTreeList(List<CourseCategory> parentList, List<CourseCategory> allCategories) {
        List<CourseCategory> result = new ArrayList<>();
        
        for (CourseCategory parent : parentList) {
            // 为每个父分类查找子分类
            List<CourseCategory> childList = allCategories.stream()
                    .filter(category -> category.getParentId() == parent.getId())
                    .sorted((a, b) -> Math.toIntExact(a.getSort() - b.getSort())) // 按sort字段排序
                    .collect(Collectors.toList());
            
            // 将父分类添加到结果列表
            CourseCategory parentNode = new CourseCategory();
            org.springframework.beans.BeanUtils.copyProperties(parent, parentNode);
            result.add(parentNode);
            
            // 如果有子分类，递归构建子树
            if (!childList.isEmpty()) {
                // 递归构建子树
                List<CourseCategory> children = buildTreeList(childList, allCategories);
                // 设置子分类列表
                parentNode.setChildren(children);
            }
        }
        
        return result;
    }
} 