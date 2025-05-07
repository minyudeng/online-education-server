package net.dmy.courseserver.feign;

import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author dmy
 * @date 2025−05−07
 */
@FeignClient(name = "user-server", path = "/user/internal")
public interface UserFeignClient {
    @GetMapping("/{id}")
    Result<UserDTO> getUserById(@PathVariable Long id);
}