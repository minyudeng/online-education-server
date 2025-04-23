package net.dmy.fileserver.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import net.dmy.fileserver.model.dto.FileResponseDTO;
import net.dmy.fileserver.model.entity.FileInfo;
import net.dmy.fileserver.model.enums.FileBizTypeEnum;
import net.dmy.fileserver.service.FileService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 文件控制器
 * @author dmy
 */
@RestController
@RequestMapping("/file")
@Tag(name = "文件服务接口", description = "提供文件上传、下载、管理等功能")
@Slf4j
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    /**
     * 上传单个文件
     */
    @PostMapping("/upload")
    @Operation(summary = "上传单个文件", description = "上传单个文件到指定业务类型目录")
    public Result<FileResponseDTO> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "bizType", defaultValue = "common") String bizType,
            HttpServletRequest request) {

        // 参数校验
        if (file.isEmpty()) {
            return  Result.fail("上传文件不能为空");
        }
        
        // 业务类型校验
        try {
            FileBizTypeEnum.valueOf(bizType.toUpperCase());
        } catch (IllegalArgumentException e) {
            bizType = FileBizTypeEnum.COMMON.getCode();
        }
        
        // 调用文件服务上传
        FileInfo fileInfo = fileService.uploadFile(file, bizType, request);
        return  Result.success(convertToResponseDTO(fileInfo));
    }
    
    /**
     * 批量上传文件
     */
    @PostMapping("/batch-upload")
    @Operation(summary = "批量上传文件", description = "批量上传多个文件到指定业务类型目录")
    public  Result<List<FileResponseDTO>> batchUploadFiles(
            @RequestPart("files") List<MultipartFile> files,
            @RequestParam(value = "bizType", defaultValue = "common") String bizType,
            HttpServletRequest request) {
        
        if (files == null || files.isEmpty()) {
            return  Result.fail("上传文件不能为空");
        }
        
        List<FileInfo> fileInfos = fileService.batchUploadFiles(files, bizType, request);
        List<FileResponseDTO> result = fileInfos.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
                
        return  Result.success(result);
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    @Operation(summary = "删除文件", description = "根据文件ID删除文件")
    public  Result<Boolean> deleteFile(@PathVariable Long fileId) {
        boolean result = fileService.deleteFile(fileId);
        return  Result.success(result);
    }
    
    /**
     * 获取文件信息
     */
    @GetMapping("/{fileId}")
    @Operation(summary = "获取文件信息", description = "根据文件ID获取文件详细信息")
    public  Result<FileResponseDTO> getFileInfo(@PathVariable Long fileId) {
        FileInfo fileInfo = fileService.getFileInfo(fileId);
        if (fileInfo == null) {
            return  Result.fail("文件不存在");
        }
        return  Result.success(convertToResponseDTO(fileInfo));
    }
    
    /**
     * 获取文件访问链接
     */
    @GetMapping("/url/{fileId}")
    @Operation(summary = "获取文件访问链接", description = "获取文件的访问URL，可设置过期时间")
    public  Result<String> getFileUrl(
            @PathVariable Long fileId,
            @RequestParam(value = "expiration", required = false) Long expiration) {
        
        String url = fileService.getFileUrl(fileId, expiration);
        if (url == null) {
            return  Result.fail("获取文件URL失败");
        }
        return  Result.success(url);
    }
    
    /**
     * 获取文件预签名上传URL
     */
    @GetMapping("/presigned-upload-url")
    @Operation(summary = "获取文件预签名上传URL", description = "获取文件预签名上传URL，用于前端直传")
    public  Result<Map<String, String>> getPresignedUploadUrl(
            @RequestParam String fileName,
            @RequestParam String contentType,
            @RequestParam(defaultValue = "common") String bizType) {
        
        Map<String, String> result = fileService.generatePresignedUploadUrl(fileName, contentType, bizType);
        return  Result.success(result);
    }
    
    /**
     * 分页查询文件列表
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询文件列表", description = "分页查询文件列表，可按业务类型筛选")
    public  Result<IPage<FileResponseDTO>> listFiles(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String bizType) {
        
        Page<FileInfo> page = new Page<>(current, size);
        IPage<FileInfo> pageResult = fileService.listFilesByPage(page, bizType);
        
        // 转换结果
        IPage<FileResponseDTO> responsePageResult = pageResult.convert(this::convertToResponseDTO);
        return  Result.success(responsePageResult);
    }
    
    /**
     * 下载文件
     */
    @GetMapping("/download/{fileId}")
    @Operation(summary = "下载文件", description = "根据文件ID下载文件")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long fileId) {
        FileInfo fileInfo = fileService.getFileInfo(fileId);
        if (fileInfo == null) {
            return ResponseEntity.notFound().build();
        }
        
        byte[] fileContent = fileService.downloadFile(fileInfo.getObjectKey());
        
        // 设置响应头
        String encodedFileName = URLEncoder.encode(fileInfo.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fileInfo.getContentType()));
        headers.setContentDispositionFormData("attachment", encodedFileName);
        headers.setContentLength(fileContent.length);
        
        return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
    }
    
    /**
     * 转换为响应DTO
     */
    private FileResponseDTO convertToResponseDTO(FileInfo fileInfo) {
        if (fileInfo == null) {
            return null;
        }
        
        FileResponseDTO dto = new FileResponseDTO();
        BeanUtils.copyProperties(fileInfo, dto);
        return dto;
    }

    @PostMapping("/avatar/upload")
    @Operation(summary = "上传用户头像", description = "上传用户头像并返回访问URL")
    public Result<FileResponseDTO> uploadAvatar(@RequestPart("avatar") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.fail("上传文件不能为空");
        }

        FileInfo fileInfo = fileService.uploadFile(file, "user_avatar", request);
        return Result.success(convertToResponseDTO(fileInfo));
    }
} 