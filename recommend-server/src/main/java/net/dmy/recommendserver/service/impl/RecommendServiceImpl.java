package net.dmy.recommendserver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.pojo.dto.RecommendCourseDTO;
import net.dmy.recommendserver.entity.Course;
import net.dmy.recommendserver.repository.CourseRepository;
import net.dmy.recommendserver.service.RecommendService;
import net.dmy.recommendserver.utils.TextProcessingUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 课程推荐服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    private final CourseRepository courseRepository;
    private final TextProcessingUtil textProcessingUtil;
    
    /**
     * 根据课程ID获取相似课程推荐
     */
    @Override
    public List<RecommendCourseDTO> getSimilarCourses(Long courseId, int limit) {
        log.info("开始计算与课程ID={}相似的{}门课程", courseId, limit);
        
        // 查询目标课程
        Course targetCourse = courseRepository.findById(courseId);
        if (targetCourse == null) {
            log.warn("未找到ID={}的课程", courseId);
            return Collections.emptyList();
        }
        log.info("目标课程: ID={}, 标题={}", targetCourse.getId(), targetCourse.getTitle());
        
        // 获取所有已发布课程
        List<Course> allCourses = courseRepository.findAllPublishedCourses();
        log.info("获取到{}门已发布课程用于比较", allCourses.size());
        
        // 生成文档频率统计
        log.info("开始计算文档频率...");
        Map<String, Integer> documentFrequency = calculateDocumentFrequency(allCourses);
        int totalDocuments = allCourses.size();
        log.debug("文档频率统计结果: {}", documentFrequency);
        
        // 计算目标课程的TF-IDF向量
        String targetContent = targetCourse.getTitle() + " " + (targetCourse.getDescription() != null ? targetCourse.getDescription() : "");
        log.info("目标课程内容: {}", targetContent);
        
        List<String> targetTokens = textProcessingUtil.tokenize(targetContent);
        log.info("目标课程分词结果(使用jieba分词): {}", targetTokens);
        
        Map<String, Double> targetVector = textProcessingUtil.calculateTfIdf(targetContent, documentFrequency, totalDocuments);
        log.debug("目标课程TF-IDF向量: {}", targetVector);
        
        // 计算每个课程与目标课程的相似度
        log.info("开始计算课程相似度...");
        List<RecommendCourseDTO> recommendations = new ArrayList<>();
        for (Course course : allCourses) {
            // 排除自身
            if (course.getId().equals(courseId)) {
                continue;
            }
            
            // 计算相似度
            String courseContent = course.getTitle() + " " + (course.getDescription() != null ? course.getDescription() : "");
            Map<String, Double> courseVector = textProcessingUtil.calculateTfIdf(courseContent, documentFrequency, totalDocuments);
            double similarity = textProcessingUtil.cosineSimilarity(targetVector, courseVector);
            
            log.debug("课程ID={}, 标题={}, 相似度={}", course.getId(), course.getTitle(), similarity);
            
            // 创建推荐DTO
            RecommendCourseDTO recommendCourseDTO = convertToDTO(course);
            recommendCourseDTO.setSimilarity(similarity);
            recommendations.add(recommendCourseDTO);
        }
        
        // 根据相似度排序并限制数量
        List<RecommendCourseDTO> result = recommendations.stream()
                .sorted(Comparator.comparing(RecommendCourseDTO::getSimilarity).reversed())
                .limit(limit)
                .collect(Collectors.toList());
        
        // 输出结果日志
        log.info("相似课程推荐结果:");
        for (int i = 0; i < result.size(); i++) {
            RecommendCourseDTO dto = result.get(i);
            log.info("推荐[{}]: ID={}, 标题={}, 相似度={}", i+1, dto.getId(), dto.getTitle(), dto.getSimilarity());
        }
        
        return result;
    }
    
    /**
     * 根据关键词获取相关课程推荐
     */
    @Override
    public List<RecommendCourseDTO> getRecommendationsByKeyword(String keyword, int limit) {
        log.info("开始根据关键词「{}」推荐{}门课程", keyword, limit);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            log.warn("关键词为空，无法推荐");
            return Collections.emptyList();
        }
        
        // 获取所有已发布课程
        List<Course> allCourses = courseRepository.findAllPublishedCourses();
        log.info("获取到{}门已发布课程用于比较", allCourses.size());
        
        // 生成文档频率统计
        log.info("开始计算文档频率...");
        Map<String, Integer> documentFrequency = calculateDocumentFrequency(allCourses);
        int totalDocuments = allCourses.size();
        
        // 分词关键词
        List<String> keywordTokens = textProcessingUtil.tokenize(keyword);
        log.info("关键词分词结果(使用jieba分词): {}", keywordTokens);
        
        // 计算关键词的TF-IDF向量
        Map<String, Double> keywordVector = textProcessingUtil.calculateTfIdf(keyword, documentFrequency, totalDocuments);
        log.debug("关键词TF-IDF向量: {}", keywordVector);
        
        // 计算每个课程与关键词的相似度
        log.info("开始计算课程与关键词的相似度...");
        List<RecommendCourseDTO> recommendations = new ArrayList<>();
        for (Course course : allCourses) {
            // 计算相似度
            String courseContent = course.getTitle() + " " + (course.getDescription() != null ? course.getDescription() : "");
            Map<String, Double> courseVector = textProcessingUtil.calculateTfIdf(courseContent, documentFrequency, totalDocuments);
            double similarity = textProcessingUtil.cosineSimilarity(keywordVector, courseVector);
            
            log.debug("课程ID={}, 标题={}, 与关键词相似度={}", course.getId(), course.getTitle(), similarity);
            
            // 创建推荐DTO
            RecommendCourseDTO recommendCourseDTO = convertToDTO(course);
            recommendCourseDTO.setSimilarity(similarity);
            recommendations.add(recommendCourseDTO);
        }
        
        // 根据相似度排序并限制数量
        List<RecommendCourseDTO> result = recommendations.stream()
                .sorted(Comparator.comparing(RecommendCourseDTO::getSimilarity).reversed())
                .limit(limit)
                .collect(Collectors.toList());
        
        // 输出结果日志
        log.info("关键词「{}」推荐结果:", keyword);
        for (int i = 0; i < result.size(); i++) {
            RecommendCourseDTO dto = result.get(i);
            log.info("推荐[{}]: ID={}, 标题={}, 相似度={}", i+1, dto.getId(), dto.getTitle(), dto.getSimilarity());
        }
        
        return result;
    }
    
    /**
     * 根据用户兴趣获取个性化推荐
     */
    @Override
    public List<RecommendCourseDTO> getPersonalizedRecommendations(Long userId, int limit) {
        log.info("开始为用户ID={}生成个性化推荐，数量={}", userId, limit);
        
        // 获取用户已选修的课程
        List<Course> enrolledCourses = courseRepository.findEnrolledCoursesByUserId(userId);
        log.info("用户已选修{}门课程", enrolledCourses.size());
        
        // 如果用户没有选修任何课程，则推荐热门课程
        if (enrolledCourses.isEmpty()) {
            log.info("用户未选修任何课程，推荐热门课程");
            List<Course> allCourses = courseRepository.findAllPublishedCourses();
            
            List<RecommendCourseDTO> popularResults = allCourses.stream()
                    .sorted(Comparator.comparing(Course::getLearningCount, Comparator.reverseOrder()))
                    .limit(limit)
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            log.info("为用户推荐{}门热门课程", popularResults.size());
            return popularResults;
        }
        
        // 获取所有已发布课程用于比较
        List<Course> allCourses = courseRepository.findAllPublishedCourses();
        log.info("获取到{}门已发布课程用于相似度计算", allCourses.size());
        
        // 计算文档频率
        Map<String, Integer> documentFrequency = calculateDocumentFrequency(allCourses);
        int totalDocuments = allCourses.size();
        
        // 已选修课程的ID集合，用于过滤推荐结果
        Set<Long> enrolledCourseIds = enrolledCourses.stream()
                .map(Course::getId)
                .collect(Collectors.toSet());
        
        // 为用户的每门已选课程计算TF-IDF向量
        Map<Long, Map<String, Double>> enrolledCourseVectors = new HashMap<>();
        for (Course course : enrolledCourses) {
            String content = course.getTitle() + " " + (course.getDescription() != null ? course.getDescription() : "");
            Map<String, Double> vector = textProcessingUtil.calculateTfIdf(content, documentFrequency, totalDocuments);
            enrolledCourseVectors.put(course.getId(), vector);
        }
        
        // 计算所有未选修课程与已选修课程的相似度
        Map<Long, Double> courseSimilarityScores = new HashMap<>();
        
        for (Course candidate : allCourses) {
            // 跳过已选修的课程
            if (enrolledCourseIds.contains(candidate.getId())) {
                continue;
            }
            
            // 计算候选课程的TF-IDF向量
            String candidateContent = candidate.getTitle() + " " + (candidate.getDescription() != null ? candidate.getDescription() : "");
            Map<String, Double> candidateVector = textProcessingUtil.calculateTfIdf(candidateContent, documentFrequency, totalDocuments);
            
            // 计算与每门已选修课程的相似度，取最高值作为最终相似度
            double maxSimilarity = 0.0;
            for (Map.Entry<Long, Map<String, Double>> entry : enrolledCourseVectors.entrySet()) {
                double similarity = textProcessingUtil.cosineSimilarity(candidateVector, entry.getValue());
                maxSimilarity = Math.max(maxSimilarity, similarity);
                log.debug("课程ID={} 与用户已选课程ID={} 的相似度: {}", candidate.getId(), entry.getKey(), similarity);
            }
            
            courseSimilarityScores.put(candidate.getId(), maxSimilarity);
        }
        
        // 根据相似度排序并限制数量
        List<RecommendCourseDTO> result = allCourses.stream()
                .filter(course -> !enrolledCourseIds.contains(course.getId())) // 过滤已选修课程
                .filter(course -> courseSimilarityScores.containsKey(course.getId())) // 确保有相似度分数
                .sorted((c1, c2) -> Double.compare(
                        courseSimilarityScores.getOrDefault(c2.getId(), 0.0),
                        courseSimilarityScores.getOrDefault(c1.getId(), 0.0)
                ))
                .limit(limit)
                .map(course -> {
                    RecommendCourseDTO dto = convertToDTO(course);
                    dto.setSimilarity(courseSimilarityScores.getOrDefault(course.getId(), 0.0));
                    return dto;
                })
                .collect(Collectors.toList());
        
        // 输出结果日志
        log.info("用户ID={}的个性化推荐结果:", userId);
        for (int i = 0; i < result.size(); i++) {
            RecommendCourseDTO dto = result.get(i);
            log.info("推荐[{}]: ID={}, 标题={}, 相似度={}", i+1, dto.getId(), dto.getTitle(), dto.getSimilarity());
        }
        
        return result;
    }
    
    /**
     * 计算所有课程的文档频率
     */
    private Map<String, Integer> calculateDocumentFrequency(List<Course> courses) {
        log.debug("开始计算{}门课程的文档频率", courses.size());
        Map<String, Integer> documentFrequency = new HashMap<>();
        
        for (Course course : courses) {
            // 合并标题和描述
            String content = course.getTitle() + " " + (course.getDescription() != null ? course.getDescription() : "");
            
            // 提取关键词
            List<String> tokens = textProcessingUtil.tokenize(content);
            log.trace("课程ID={}, 标题={}, jieba分词结果: {}", course.getId(), course.getTitle(), tokens);
            
            // 统计文档频率（每个词在不同文档中出现的次数）
            Set<String> uniqueTokens = new HashSet<>(tokens);
            for (String token : uniqueTokens) {
                documentFrequency.put(token, documentFrequency.getOrDefault(token, 0) + 1);
            }
        }
        
        // 输出频率较高的词汇
        log.debug("文档频率计算完成，共有{}个唯一词汇", documentFrequency.size());
        documentFrequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(20)
                .forEach(entry -> log.debug("词汇: {}, 出现在{}个文档中", entry.getKey(), entry.getValue()));
        
        return documentFrequency;
    }
    
    /**
     * 将Course实体转换为CourseDTO
     */
    private RecommendCourseDTO convertToDTO(Course course) {
        RecommendCourseDTO dto = new RecommendCourseDTO();
        BeanUtils.copyProperties(course, dto);
        return dto;
    }
} 