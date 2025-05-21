package net.dmy.analyticsserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import net.dmy.analyticsserver.mapper.TodoMapper;
import net.dmy.analyticsserver.service.TodoService;
import net.dmy.common.pojo.entity.Todo;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @author dmy
 */
@Service
@RequiredArgsConstructor
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo> implements TodoService {

    @Override
    public PageInfo<Todo> page(int pageNo, int pageSize, String keyword, Integer status) {
        PageHelper.startPage(pageNo, pageSize);
        LambdaQueryWrapper<Todo> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只有当status不为null时才添加状态条件
        if (status != null) {
            queryWrapper.eq(Todo::getStatus, status);
        }
        
        // 只有当keyword不为空时才添加标题模糊查询条件
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Todo::getTitle, keyword);
        }
        
        // 按创建时间降序排序，最新的在前面
        queryWrapper.orderByDesc(Todo::getCreateTime);
        
        List<Todo> list = this.list(queryWrapper);
        return new PageInfo<>(list);
    }
}