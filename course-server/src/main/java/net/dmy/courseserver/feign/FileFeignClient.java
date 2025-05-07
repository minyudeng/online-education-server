package net.dmy.courseserver.feign;

import io.swagger.v3.oas.annotations.Parameter;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 文件服务Feign客户端
 *
 * @author dmy
 */
@FeignClient(name = "file-server")
public interface FileFeignClient {

	@DeleteMapping("/file/{id}")
	Result<Boolean> deleteAttachment(@Parameter(description = "附件ID") @PathVariable Long id);

}