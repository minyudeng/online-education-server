package net.dmy.fileserver.feign;

import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 用户服务Feign客户端
 *
 * @author dmy
 * @date 2025−03−28
 */
@FeignClient(name = "user-server", path = "/user")
public interface UserFeign {

    @GetMapping("/info")
    Result<UserDTO> getUserInfo();
}