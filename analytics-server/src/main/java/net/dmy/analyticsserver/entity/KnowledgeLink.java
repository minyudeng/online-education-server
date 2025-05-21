package net.dmy.analyticsserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识点关系实体
 */
@Data
@TableName("knowledge_link")
public class KnowledgeLink {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 起始知识点ID
     */
    private Long sourceId;
    
    /**
     * 目标知识点ID
     */
    private Long targetId;
    
    /**
     * 关系类型
     */
    private String relationType;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
} 