package net.dmy.courseserver.feign;

import net.dmy.common.pojo.dto.RecommendCourseDTO;
import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author dmy
 * @date 2025−05−12
 */
@FeignClient(name = "recommend-server", path = "/recommend/internal")
public interface RecommendFeignClient {
    @GetMapping("/personalized/{userId}")
    public Result<List<RecommendCourseDTO>> getPersonalizedRecommendations(@RequestParam Long userId,  @RequestParam(defaultValue = "3") int limit);
}