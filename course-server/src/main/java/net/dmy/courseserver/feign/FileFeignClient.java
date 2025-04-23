package net.dmy.courseserver.feign;

import net.dmy.common.response.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件服务Feign客户端
 * 
 * @author dmy
 */
@FeignClient(name = "file-server")
public interface FileFeignClient {

    /**
     * 获取文件访问链接
     *
     * @param fileId 文件ID
     * @param expiration 过期时间（秒）
     * @return 文件URL
     */
    @GetMapping("/file/url/{fileId}")
    Result<String> getFileUrl(@PathVariable("fileId") Long fileId,
                              @RequestParam(value = "expiration", required = false) Long expiration);
    
    /**
     * 获取文件预签名上传URL
     *
     * @param fileName 文件名
     * @param contentType 内容类型
     * @param bizType 业务类型
     * @return 预签名上传URL及相关信息
     */
    @GetMapping("/file/presigned-upload-url")
    Result<Map<String, String>> getPresignedUploadUrl(
            @RequestParam("fileName") String fileName,
            @RequestParam("contentType") String contentType,
            @RequestParam(value = "bizType", defaultValue = "common") String bizType);
    
    /**
     * 上传课程封面
     *
     * @param file 文件
     * @return 文件信息
     */
    @PostMapping(value = "/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<?> uploadFile(@RequestPart("file") MultipartFile file,
                             @RequestParam(value = "bizType", defaultValue = "course_cover") String bizType);
    
    /**
     * 上传课程视频
     *
     * @param file 文件
     * @return 文件信息
     */
    @PostMapping(value = "/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<?> uploadCourseVideo(@RequestPart("file") MultipartFile file);
    
    /**
     * 上传教学资料
     *
     * @param file 文件
     * @return 文件信息
     */
    @PostMapping(value = "/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<?> uploadTeachingMaterial(@RequestPart("file") MultipartFile file);
} 