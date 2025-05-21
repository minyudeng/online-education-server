package net.dmy.analyticsserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识点实体
 */
@Data
@TableName("knowledge_node")
public class KnowledgeNode {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 知识点名称
     */
    private String name;
    
    /**
     * 知识点描述
     */
    private String description;
    
    /**
     * 层级深度
     */
    private Integer depth;
    
    /**
     * 节点大小
     */
    private Integer symbolSize;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 