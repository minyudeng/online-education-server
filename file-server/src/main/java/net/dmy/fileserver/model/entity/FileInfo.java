package net.dmy.fileserver.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息实体类
 * @author dmy
 */
@Data
@TableName("file_info")
public class FileInfo {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 原始文件名
     */
    private String originalFileName;
    
    /**
     * S3对象键
     */
    private String objectKey;
    
    /**
     * 业务类型
     */
    private String bizType;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 访问URL
     */
    private String url;
    
    /**
     * 文件MD5值
     */
    private String md5;
    
    /**
     * 创建者ID
     */
    private Long creatorId;
    
    /**
     * 创建者名称
     */
    private String creatorName;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 状态（0:删除，1:正常）
     */
    private Integer status;
} 