package net.dmy.analyticsserver.controller;

import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import net.dmy.analyticsserver.service.TodoService;
import net.dmy.common.pojo.entity.Todo;
import net.dmy.common.response.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dmy
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/analytics/todo")
public class TodoController {
    private final TodoService todoService;

    @GetMapping("/list")
    public Result<PageInfo<Todo>> listTodo(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "5") int size,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status) {
        return Result.success(todoService.page(page, size, keyword, status));
    }
}