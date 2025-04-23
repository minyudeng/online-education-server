package net.dmy.fileserver.service.impl;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.util.DateUtils;
import com.amazonaws.util.IOUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.utils.JwtUtil;
import net.dmy.fileserver.config.S3Config;
import net.dmy.fileserver.mapper.FileInfoMapper;
import net.dmy.fileserver.model.entity.FileInfo;
import net.dmy.fileserver.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 文件服务实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final AmazonS3 s3Client;

    private final FileInfoMapper fileInfoMapper;

    private final S3Config s3Config;

    private final JwtUtil jwtUtil;

    @Override
    public FileInfo uploadFile(MultipartFile file, String bizType, HttpServletRequest request) {
        try {
            String originalFilename = file.getOriginalFilename();
            String contentType = file.getContentType();
            long fileSize = file.getSize();
            
            // 生成文件MD5
            String fileMd5 = DigestUtils.md5DigestAsHex(file.getInputStream());
            
            // 检查文件是否已存在(根据MD5)
            LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FileInfo::getMd5, fileMd5);
            FileInfo existFile = fileInfoMapper.selectOne(queryWrapper);
            if (existFile != null) {
                log.info("文件已存在，直接返回: {}", existFile.getObjectKey());
                return existFile;
            }
            
            // 构建对象键
            String objectKey = generateObjectKey(bizType, originalFilename);
            
            // 准备元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(fileSize);
            metadata.setContentType(contentType);
            
            // 上传到S3
            s3Client.putObject(new PutObjectRequest(
                s3Config.getBucketName(),
                objectKey,
                file.getInputStream(),
                metadata
            ));
            
            // 生成访问URL
            String fileUrl = generateFileUrl(objectKey);
            
            // 保存文件信息
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(getFilenameWithoutPath(originalFilename));
            fileInfo.setOriginalFileName(originalFilename);
            fileInfo.setObjectKey(objectKey);
            fileInfo.setBizType(bizType);
            fileInfo.setContentType(contentType);
            fileInfo.setFileSize(fileSize);
            fileInfo.setUrl(fileUrl);
            fileInfo.setMd5(fileMd5);
            fileInfo.setStatus(0);
            fileInfo.setCreateTime(LocalDateTime.now());

            // 获取当前登录用户
            // 获取Authorization头
            String authHeader = request.getHeader("Authorization");

            // 从Authorization头获取Token
            String token = jwtUtil.getToken(authHeader);
            String userId = jwtUtil.extractUserId(token);
            String userName = jwtUtil.extractUsername(token);
            fileInfo.setCreatorId(Long.valueOf(userId));
            fileInfo.setCreatorName(userName);
            
            fileInfoMapper.insert(fileInfo);
            return fileInfo;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<FileInfo> batchUploadFiles(List<MultipartFile> files, String bizType, HttpServletRequest request) {
        return files.stream()
                .map(file -> uploadFile(file, bizType, request))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteFile(Long fileId) {
        FileInfo fileInfo = fileInfoMapper.selectById(fileId);
        if (fileInfo == null) {
            return false;
        }
        
        try {
            // 从S3删除
            s3Client.deleteObject(s3Config.getBucketName(), fileInfo.getObjectKey());
            // 从数据库删除
            fileInfoMapper.deleteById(fileId);
            return true;
        } catch (Exception e) {
            log.error("删除文件失败: {}", fileId, e);
            return false;
        }
    }
    
    @Override
    public boolean deleteByObjectKey(String objectKey) {
        try {
            // 从S3删除
            s3Client.deleteObject(s3Config.getBucketName(), objectKey);
            
            // 从数据库删除
            LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FileInfo::getObjectKey, objectKey);
            fileInfoMapper.delete(queryWrapper);
            return true;
        } catch (Exception e) {
            log.error("删除文件失败: {}", objectKey, e);
            return false;
        }
    }
    
    @Override
    public FileInfo getFileInfo(Long fileId) {
        return fileInfoMapper.selectById(fileId);
    }
    
    @Override
    public String getFileUrl(Long fileId, Long expiration) {
        FileInfo fileInfo = fileInfoMapper.selectById(fileId);
        if (fileInfo == null) {
            return null;
        }
        
        // 如果没有指定过期时间或过期时间为0，返回固定URL
        if (expiration == null || expiration <= 0) {
            return fileInfo.getUrl();
        }
        
        // 生成带有效期的URL
        Date expirationDate = new Date();
        expirationDate.setTime(expirationDate.getTime() + expiration * 1000);
        
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                s3Config.getBucketName(), 
                fileInfo.getObjectKey())
                .withMethod(HttpMethod.GET)
                .withExpiration(expirationDate);
        
        URL url = s3Client.generatePresignedUrl(request);
        return url.toString();
    }
    
    @Override
    public Map<String, String> generatePresignedUploadUrl(String fileName, String contentType, String bizType) {
        String objectKey = generateObjectKey(bizType, fileName);
        
        // 设置元数据
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(contentType);
        
        // 计算1小时后的时间
        Date expirationDate = Date.from(Instant.now().plus(1, ChronoUnit.HOURS));
        
        // 设置请求参数
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(s3Config.getBucketName(), objectKey)
                .withMethod(HttpMethod.PUT)
                .withContentType(contentType)
                .withExpiration(expirationDate);
        
        // 生成预签名URL
        URL url = s3Client.generatePresignedUrl(request);
        
        Map<String, String> result = new HashMap<>();
        result.put("presignedUrl", url.toString());
        result.put("objectKey", objectKey);
        result.put("bucketName", s3Config.getBucketName());
        
        return result;
    }
    
    @Override
    public IPage<FileInfo> listFilesByPage(Page<FileInfo> page, String bizType) {
        LambdaQueryWrapper<FileInfo> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(bizType)) {
            queryWrapper.eq(FileInfo::getBizType, bizType);
        }
        queryWrapper.orderByDesc(FileInfo::getCreateTime);
        
        return fileInfoMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public byte[] downloadFile(String objectKey) {
        try {
            // 从S3获取对象
            S3Object s3Object = s3Client.getObject(s3Config.getBucketName(), objectKey);
            
            // 读取对象内容
            S3ObjectInputStream inputStream = s3Object.getObjectContent();
            byte[] content = IOUtils.toByteArray(inputStream);
            inputStream.close();
            
            return content;
        } catch (Exception e) {
            log.error("下载文件失败: {}", objectKey, e);
            throw new RuntimeException("下载文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成对象键
     */
    private String generateObjectKey(String bizType, String originalFilename) {
        String fileExtension = getFileExtension(originalFilename);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        
        return String.format("%s/%s/%s%s", 
                bizType, 
                datePath, 
                uuid, 
                fileExtension);
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
    
    /**
     * 获取不带路径的文件名
     */
    private String getFilenameWithoutPath(String filename) {
        if (filename == null) {
            return "";
        }
        int lastSlashIndex = Math.max(filename.lastIndexOf("/"), filename.lastIndexOf("\\"));
        if (lastSlashIndex == -1) {
            return filename;
        }
        return filename.substring(lastSlashIndex + 1);
    }
    
    /**
     * 生成文件URL
     */
    private String generateFileUrl(String objectKey) {
        // 根据配置选择生成方式
        if (StringUtils.hasText(s3Config.getEndpointUrl())) {
            return String.format("%s/%s/%s",
                    s3Config.getEndpointUrl(),
                    s3Config.getBucketName(),
                    objectKey);
        } else {
            return String.format("https://%s.s3.%s.amazonaws.com/%s", 
                    s3Config.getBucketName(), 
                    s3Config.getRegion(), 
                    objectKey);
        }
    }
} 