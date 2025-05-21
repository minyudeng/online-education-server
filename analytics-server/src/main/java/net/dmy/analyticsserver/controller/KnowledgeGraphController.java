package net.dmy.analyticsserver.controller;

import lombok.RequiredArgsConstructor;
import net.dmy.analyticsserver.dto.KnowledgeGraphDTO;
import net.dmy.analyticsserver.entity.KnowledgeNode;
import net.dmy.analyticsserver.service.KnowledgeGraphService;
import net.dmy.common.response.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识图谱控制器
 */
@RestController
@RequestMapping("/analytics/knowledge-graph")
@RequiredArgsConstructor
public class KnowledgeGraphController {

    private final KnowledgeGraphService knowledgeGraphService;

    /**
     * 根据课程ID获取知识图谱
     * @param courseId 课程ID
     * @return 知识图谱DTO
     */
    @GetMapping("/course/{courseId}")
    public Result<KnowledgeGraphDTO> getKnowledgeGraphByCourseId(@PathVariable Long courseId) {
        return Result.success(knowledgeGraphService.getKnowledgeGraphByCourseId(courseId));
    }

    /**
     * 根据课程ID获取所有知识点
     * @param courseId 课程ID
     * @return 知识点列表
     */
    @GetMapping("/nodes/course/{courseId}")
    public Result<List<KnowledgeNode>> getKnowledgeNodesByCourseId(@PathVariable Long courseId) {
        return Result.success(knowledgeGraphService.getKnowledgeNodesByCourseId(courseId));
    }
    
    /**
     * 获取所有知识点
     * @return 知识点列表
     */
    @GetMapping("/nodes/all")
    public Result<List<KnowledgeNode>> getAllKnowledgeNodes() {
        return Result.success(knowledgeGraphService.getAllKnowledgeNodes());
    }
    
    /**
     * 创建或获取知识点
     * @param knowledgeNode 知识点信息
     * @return 知识点ID
     */
    @PostMapping("/node")
    public Result<Long> createOrGetKnowledgeNode(@RequestBody KnowledgeNode knowledgeNode) {
        return Result.success(knowledgeGraphService.createOrGetKnowledgeNode(knowledgeNode));
    }
    
    /**
     * 关联知识点到课程
     * @param courseId 课程ID
     * @param knowledgeId 知识点ID
     * @return 是否关联成功
     */
    @PostMapping("/node/associate/{courseId}/{knowledgeId}")
    public Result<Boolean> associateKnowledgeNodeToCourse(@PathVariable Long courseId, @PathVariable Long knowledgeId) {
        return Result.success(knowledgeGraphService.associateKnowledgeNodeToCourse(courseId, knowledgeId));
    }
    
    /**
     * 添加知识点到课程
     * @param courseId 课程ID
     * @param knowledgeNode 知识点信息
     * @return 添加后的知识点ID
     * @deprecated 使用createOrGetKnowledgeNode和associateKnowledgeNodeToCourse替代
     */
    @PostMapping("/node/course/{courseId}")
    public Result<Long> addKnowledgeNodeToCourse(@PathVariable Long courseId, @RequestBody KnowledgeNode knowledgeNode) {
        return Result.success(knowledgeGraphService.addKnowledgeNodeToCourse(courseId, knowledgeNode));
    }
    
    /**
     * 删除课程与知识点的关联
     * @param courseId 课程ID
     * @param knowledgeId 知识点ID
     * @return 是否成功
     */
    @DeleteMapping("/node/course/{courseId}/{knowledgeId}")
    public Result<Boolean> removeKnowledgeNodeFromCourse(@PathVariable Long courseId, @PathVariable Long knowledgeId) {
        return Result.success(knowledgeGraphService.removeKnowledgeNodeFromCourse(courseId, knowledgeId));
    }
    
    /**
     * 添加知识点的父子关系
     * @param parentId 父知识点ID
     * @param childId 子知识点ID
     * @return 是否成功
     */
    @PostMapping("/relation/{parentId}/{childId}")
    public Result<Boolean> addKnowledgeNodeRelation(@PathVariable Long parentId, @PathVariable Long childId) {
        return Result.success(knowledgeGraphService.addKnowledgeNodeRelation(parentId, childId));
    }
    
    /**
     * 移除知识点的父子关系
     * @param parentId 父知识点ID
     * @param childId 子知识点ID
     * @return 是否成功
     */
    @DeleteMapping("/relation/{parentId}/{childId}")
    public Result<Boolean> removeKnowledgeNodeRelation(@PathVariable Long parentId, @PathVariable Long childId) {
        return Result.success(knowledgeGraphService.removeKnowledgeNodeRelation(parentId, childId));
    }
} 