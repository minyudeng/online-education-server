package net.dmy.authservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author dmy
 * @date 2025−03−28
 */
@FeignClient(name = "user-server", path = "/user")
public interface UserFeign {
    @GetMapping("/test")
    String test();
}