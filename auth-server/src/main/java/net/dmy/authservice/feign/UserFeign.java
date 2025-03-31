package net.dmy.authservice.feign;

import net.dmy.common.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author dmy
 * @date 2025−03−28
 */
@FeignClient(name = "user-server", path = "/user")
public interface UserFeign {

	@GetMapping("/userName")
	ApiResponse getUserByUserName(@RequestParam String username);

}