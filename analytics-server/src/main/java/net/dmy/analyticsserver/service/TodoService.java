package net.dmy.analyticsserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import net.dmy.common.pojo.entity.Todo;

/**
 * @author dmy
 * @date 2025−05−21
 */
public interface TodoService {

    PageInfo<Todo> page(int pageNo, int pageSize, String keyword, Integer status);

}