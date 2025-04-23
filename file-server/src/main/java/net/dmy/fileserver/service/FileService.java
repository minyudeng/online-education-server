package net.dmy.fileserver.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.fileserver.model.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件服务接口
 */
public interface FileService {
    
    /**
     * 上传文件
     *
     * @param file    文件
     * @param bizType 业务类型
     * @return 文件信息
     */
    FileInfo uploadFile( MultipartFile file, String bizType, HttpServletRequest request);
    
    /**
     * 批量上传文件
     *
     * @param files   文件列表
     * @param bizType 业务类型
     * @return 文件信息列表
     */
    List<FileInfo> batchUploadFiles(List<MultipartFile> files, String bizType, HttpServletRequest request);
    
    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @return 是否成功
     */
    boolean deleteFile(Long fileId);
    
    /**
     * 根据对象键删除文件
     *
     * @param objectKey 对象键
     * @return 是否成功
     */
    boolean deleteByObjectKey(String objectKey);
    
    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    FileInfo getFileInfo(Long fileId);
    
    /**
     * 获取文件访问URL
     *
     * @param fileId     文件ID
     * @param expiration 过期时间(秒)，null表示永久
     * @return 访问URL
     */
    String getFileUrl(Long fileId, Long expiration);
    
    /**
     * 获取文件预签名上传URL
     *
     * @param fileName    文件名
     * @param contentType 内容类型
     * @param bizType     业务类型
     * @return 预签名URL及对象键
     */
    Map<String, String> generatePresignedUploadUrl(String fileName, String contentType, String bizType);
    
    /**
     * 分页查询文件列表
     *
     * @param page    分页参数
     * @param bizType 业务类型
     * @return 分页结果
     */
    IPage<FileInfo> listFilesByPage(Page<FileInfo> page, String bizType);
    
    /**
     * 下载文件
     *
     * @param objectKey 对象键
     * @return 字节数组
     */
    byte[] downloadFile(String objectKey);
} 