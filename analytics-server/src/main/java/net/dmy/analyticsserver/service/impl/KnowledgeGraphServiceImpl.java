package net.dmy.analyticsserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.analyticsserver.dto.KnowledgeGraphDTO;
import net.dmy.analyticsserver.entity.CourseKnowledge;
import net.dmy.analyticsserver.entity.KnowledgeLink;
import net.dmy.analyticsserver.entity.KnowledgeNode;
import net.dmy.analyticsserver.mapper.CourseKnowledgeMapper;
import net.dmy.analyticsserver.mapper.KnowledgeLinkMapper;
import net.dmy.analyticsserver.mapper.KnowledgeNodeMapper;
import net.dmy.analyticsserver.service.KnowledgeGraphService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识图谱服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeGraphServiceImpl implements KnowledgeGraphService {

    private final KnowledgeNodeMapper knowledgeNodeMapper;
    private final KnowledgeLinkMapper knowledgeLinkMapper;
    private final CourseKnowledgeMapper courseKnowledgeMapper;

    @Override
    public KnowledgeGraphDTO getKnowledgeGraphByCourseId(Long courseId) {
        // 1. 查询课程关联的知识点
        List<KnowledgeNode> knowledgeNodes = getKnowledgeNodesByCourseId(courseId);
        if (knowledgeNodes.isEmpty()) {
            return new KnowledgeGraphDTO();
        }

        // 2. 获取知识点ID列表
        List<Long> nodeIds = knowledgeNodes.stream()
                .map(KnowledgeNode::getId)
                .collect(Collectors.toList());

        // 3. 查询这些知识点之间的连接关系
        LambdaQueryWrapper<KnowledgeLink> linkWrapper = new LambdaQueryWrapper<>();
        linkWrapper.in(KnowledgeLink::getSourceId, nodeIds)
                .in(KnowledgeLink::getTargetId, nodeIds);
        List<KnowledgeLink> knowledgeLinks = knowledgeLinkMapper.selectList(linkWrapper);

        // 4. 构建返回DTO
        KnowledgeGraphDTO graphDTO = new KnowledgeGraphDTO();
        graphDTO.setCourseId(courseId);

        // 4.1 组装节点
        List<KnowledgeGraphDTO.NodeDTO> nodeDTOs = knowledgeNodes.stream()
                .map(node -> {
                    KnowledgeGraphDTO.NodeDTO nodeDTO = new KnowledgeGraphDTO.NodeDTO();
                    nodeDTO.setId(node.getId().toString());
                    nodeDTO.setName(node.getName());
                    nodeDTO.setDescription(node.getDescription());
                    nodeDTO.setSymbolSize(node.getSymbolSize());
                    nodeDTO.setDepth(node.getDepth());
                    return nodeDTO;
                }).collect(Collectors.toList());
        graphDTO.setNodes(nodeDTOs);

        // 4.2 组装连接
        List<KnowledgeGraphDTO.LinkDTO> linkDTOs = knowledgeLinks.stream()
                .map(link -> {
                    KnowledgeGraphDTO.LinkDTO linkDTO = new KnowledgeGraphDTO.LinkDTO();
                    linkDTO.setSource(link.getSourceId().toString());
                    linkDTO.setTarget(link.getTargetId().toString());
                    linkDTO.setRelationType(link.getRelationType());
                    return linkDTO;
                }).collect(Collectors.toList());
        graphDTO.setLinks(linkDTOs);

        return graphDTO;
    }

    @Override
    public List<KnowledgeNode> getKnowledgeNodesByCourseId(Long courseId) {
        // 通过课程知识关联表查询
        LambdaQueryWrapper<CourseKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseKnowledge::getCourseId, courseId);
        List<CourseKnowledge> courseKnowledges = courseKnowledgeMapper.selectList(wrapper);
        
        if (courseKnowledges.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取知识点ID列表
        List<Long> knowledgeIds = courseKnowledges.stream()
                .map(CourseKnowledge::getKnowledgeId)
                .collect(Collectors.toList());
        
        // 查询知识点详情
        LambdaQueryWrapper<KnowledgeNode> nodeWrapper = new LambdaQueryWrapper<>();
        nodeWrapper.in(KnowledgeNode::getId, knowledgeIds);
        return knowledgeNodeMapper.selectList(nodeWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrGetKnowledgeNode(KnowledgeNode knowledgeNode) {
        // 先检查知识点是否已存在
        LambdaQueryWrapper<KnowledgeNode> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeNode::getName, knowledgeNode.getName());
        KnowledgeNode existingNode = knowledgeNodeMapper.selectOne(wrapper);
        
        Long knowledgeId;
        
        if (existingNode == null) {
            // 如果知识点不存在，创建新知识点
            LocalDateTime now = LocalDateTime.now();
            knowledgeNode.setCreatedAt(now);
            knowledgeNode.setUpdatedAt(now);
            knowledgeNodeMapper.insert(knowledgeNode);
            knowledgeId = knowledgeNode.getId();
        } else {
            // 如果知识点已存在，使用已有知识点
            knowledgeId = existingNode.getId();
        }
        
        return knowledgeId;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean associateKnowledgeNodeToCourse(Long courseId, Long knowledgeId) {
        // 检查课程与知识点的关联是否已存在
        LambdaQueryWrapper<CourseKnowledge> ckWrapper = new LambdaQueryWrapper<>();
        ckWrapper.eq(CourseKnowledge::getCourseId, courseId)
                .eq(CourseKnowledge::getKnowledgeId, knowledgeId);
        CourseKnowledge existingRelation = courseKnowledgeMapper.selectOne(ckWrapper);
        
        if (existingRelation == null) {
            // 创建课程与知识点的关联
            CourseKnowledge courseKnowledge = new CourseKnowledge();
            courseKnowledge.setCourseId(courseId);
            courseKnowledge.setKnowledgeId(knowledgeId);
            courseKnowledge.setCreatedAt(LocalDateTime.now());
            courseKnowledgeMapper.insert(courseKnowledge);
            return true;
        }
        
        // 关联已存在
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addKnowledgeNodeToCourse(Long courseId, KnowledgeNode knowledgeNode) {
        // 1. 创建或获取知识点
        Long knowledgeId = createOrGetKnowledgeNode(knowledgeNode);
        
        // 2. 关联知识点到课程
        associateKnowledgeNodeToCourse(courseId, knowledgeId);
        
        return knowledgeId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeKnowledgeNodeFromCourse(Long courseId, Long knowledgeId) {
        // 只删除关联关系，不删除知识点本身
        LambdaQueryWrapper<CourseKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CourseKnowledge::getCourseId, courseId)
                .eq(CourseKnowledge::getKnowledgeId, knowledgeId);
        
        int deleted = courseKnowledgeMapper.delete(wrapper);
        return deleted > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addKnowledgeNodeRelation(Long parentId, Long childId) {
        // 避免添加自身作为自己的父节点
        if (parentId.equals(childId)) {
            return false;
        }
        
        // 检查父子关系是否已存在
        LambdaQueryWrapper<KnowledgeLink> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeLink::getSourceId, parentId)
                .eq(KnowledgeLink::getTargetId, childId)
                .eq(KnowledgeLink::getRelationType, "PARENT_CHILD");
        
        KnowledgeLink existingLink = knowledgeLinkMapper.selectOne(wrapper);
        
        if (existingLink == null) {
            // 创建父子关系
            KnowledgeLink link = new KnowledgeLink();
            link.setSourceId(parentId);
            link.setTargetId(childId);
            link.setRelationType("PARENT_CHILD");
            link.setCreatedAt(LocalDateTime.now());
            knowledgeLinkMapper.insert(link);
            
            // 更新子节点的深度
            KnowledgeNode parentNode = knowledgeNodeMapper.selectById(parentId);
            KnowledgeNode childNode = knowledgeNodeMapper.selectById(childId);
            
            if (parentNode != null && childNode != null) {
                childNode.setDepth(parentNode.getDepth() + 1);
                knowledgeNodeMapper.updateById(childNode);
            }
            
            return true;
        }
        
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeKnowledgeNodeRelation(Long parentId, Long childId) {
        // 删除父子关系
        LambdaQueryWrapper<KnowledgeLink> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeLink::getSourceId, parentId)
                .eq(KnowledgeLink::getTargetId, childId)
                .eq(KnowledgeLink::getRelationType, "PARENT_CHILD");
        
        int deleted = knowledgeLinkMapper.delete(wrapper);
        return deleted > 0;
    }

    @Override
    public List<KnowledgeNode> getAllKnowledgeNodes() {
        return knowledgeNodeMapper.selectList(null);
    }
} 