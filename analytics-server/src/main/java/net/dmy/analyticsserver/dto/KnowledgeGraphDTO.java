package net.dmy.analyticsserver.dto;

import lombok.Data;
import java.util.List;

/**
 * 知识图谱DTO
 */
@Data
public class KnowledgeGraphDTO {
    
    /**
     * 课程ID
     */
    private Long courseId;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 节点列表
     */
    private List<NodeDTO> nodes;
    
    /**
     * 连接列表
     */
    private List<LinkDTO> links;
    
    /**
     * 节点DTO
     */
    @Data
    public static class NodeDTO {
        /**
         * 节点ID
         */
        private String id;
        
        /**
         * 节点名称
         */
        private String name;
        
        /**
         * 描述
         */
        private String description;
        
        /**
         * 节点大小
         */
        private Integer symbolSize;
        
        /**
         * 层级深度
         */
        private Integer depth;
        
        /**
         * 是否可拖拽
         */
        private Boolean draggable = true;
    }
    
    /**
     * 连接DTO
     */
    @Data
    public static class LinkDTO {
        /**
         * 源节点ID
         */
        private String source;
        
        /**
         * 目标节点ID
         */
        private String target;
        
        /**
         * 关系类型
         */
        private String relationType;
    }
} 