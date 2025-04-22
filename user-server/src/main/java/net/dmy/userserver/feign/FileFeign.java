package net.dmy.userserver.feign;

import net.dmy.common.response.Result;
import net.dmy.userserver.feign.dto.FileResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author dmy
 * &#064;date  2025−04−22
 */
@FeignClient(name = "file-server")
public interface FileFeign {

    @PostMapping(value = "/file/avatar/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileResponseDTO> uploadAvatar(@RequestPart("avatar") MultipartFile file);

}