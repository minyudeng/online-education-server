package net.dmy.fileserver.api;

import net.dmy.common.response.Result;
import net.dmy.fileserver.model.dto.FileResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件服务Feign接口
 * 供其他微服务调用
 * @author dmy
 */
@FeignClient(name = "file-server")
public interface FileApi {
    
    /**
     * 上传文件
     *
     * @param file    文件
     * @param bizType 业务类型
     * @return 文件信息
     */
    @PostMapping(value = "/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileResponseDTO> uploadFile(@RequestPart("file") MultipartFile file,
                                       @RequestParam(value = "bizType", required = false) String bizType);
    
    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    @GetMapping("/file/{fileId}")
    Result<FileResponseDTO> getFileInfo(@PathVariable("fileId") Long fileId);
    
    /**
     * 获取文件访问URL
     *
     * @param fileId     文件ID
     * @param expiration 过期时间(秒)
     * @return 访问URL
     */
    @GetMapping("/file/url/{fileId}")
    Result<String> getFileUrl(@PathVariable("fileId") Long fileId,
                  @RequestParam(value = "expiration", required = false) Long expiration);
    
    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @return 是否成功
     */
    @DeleteMapping("/file/{fileId}")
    Result<Boolean> deleteFile(@PathVariable("fileId") Long fileId);
    
    /**
     * 获取文件预签名上传URL
     *
     * @param fileName    文件名
     * @param contentType 内容类型
     * @param bizType     业务类型
     * @return 预签名URL及对象键
     */
    @GetMapping("/file/presigned-upload-url")
    Result<Map<String, String>> getPresignedUploadUrl(@RequestParam("fileName") String fileName,
                                         @RequestParam("contentType") String contentType,
                                         @RequestParam(value = "bizType", required = false) String bizType);
} 