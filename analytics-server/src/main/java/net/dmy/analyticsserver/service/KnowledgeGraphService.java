package net.dmy.analyticsserver.service;

import net.dmy.analyticsserver.dto.KnowledgeGraphDTO;
import net.dmy.analyticsserver.entity.KnowledgeNode;

import java.util.List;

/**
 * 知识图谱服务接口
 */
public interface KnowledgeGraphService {

    /**
     * 根据课程ID获取知识图谱
     * @param courseId 课程ID
     * @return 知识图谱DTO
     */
    KnowledgeGraphDTO getKnowledgeGraphByCourseId(Long courseId);

    /**
     * 根据课程ID获取所有知识点
     * @param courseId 课程ID
     * @return 知识点列表
     */
    List<KnowledgeNode> getKnowledgeNodesByCourseId(Long courseId);
    
    /**
     * 创建或获取知识点
     * @param knowledgeNode 知识点信息
     * @return 知识点ID
     */
    Long createOrGetKnowledgeNode(KnowledgeNode knowledgeNode);
    
    /**
     * 关联知识点到课程
     * @param courseId 课程ID
     * @param knowledgeId 知识点ID
     * @return 是否关联成功
     */
    boolean associateKnowledgeNodeToCourse(Long courseId, Long knowledgeId);
    
    /**
     * 添加知识点到课程（同时创建知识点并关联到课程，为兼容现有前端）
     * @param courseId 课程ID
     * @param knowledgeNode 知识点信息
     * @return 添加后的知识点ID
     * @deprecated 使用createOrGetKnowledgeNode和associateKnowledgeNodeToCourse替代
     */
    Long addKnowledgeNodeToCourse(Long courseId, KnowledgeNode knowledgeNode);
    
    /**
     * 删除课程与知识点的关联
     * @param courseId 课程ID
     * @param knowledgeId 知识点ID
     * @return 是否成功
     */
    boolean removeKnowledgeNodeFromCourse(Long courseId, Long knowledgeId);
    
    /**
     * 添加知识点的父子关系
     * @param parentId 父知识点ID
     * @param childId 子知识点ID
     * @return 是否成功
     */
    boolean addKnowledgeNodeRelation(Long parentId, Long childId);
    
    /**
     * 移除知识点的父子关系
     * @param parentId 父知识点ID
     * @param childId 子知识点ID
     * @return 是否成功
     */
    boolean removeKnowledgeNodeRelation(Long parentId, Long childId);
    
    /**
     * 获取所有知识点
     * @return 知识点列表
     */
    List<KnowledgeNode> getAllKnowledgeNodes();
} 