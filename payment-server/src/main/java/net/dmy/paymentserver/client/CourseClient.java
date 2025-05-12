package net.dmy.paymentserver.client;

import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 课程服务客户端
 */
@FeignClient(name = "course-server")
public interface CourseClient {

    /**
     * 调用选课接口
     *
     * @param courseId  课程ID
     * @param userId    用户ID
     * @param paymentId 支付ID
     * @return 选课结果
     */
    @PostMapping("/course/internal/enrollment/{courseId}")
    Result<Boolean> enrollCourse(@PathVariable Long courseId,
                                @RequestParam Long userId,
                                @RequestParam Long paymentId);
} 