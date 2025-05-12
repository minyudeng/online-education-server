package net.dmy.recommendserver.service;

import net.dmy.common.pojo.dto.RecommendCourseDTO;
import net.dmy.recommendserver.entity.Course;
import net.dmy.recommendserver.repository.CourseRepository;
import net.dmy.recommendserver.service.impl.RecommendServiceImpl;
import net.dmy.recommendserver.utils.TextProcessingUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RecommendServiceTest {

    @Mock
    private CourseRepository courseRepository;
    
    @Spy
    private TextProcessingUtil textProcessingUtil = new TextProcessingUtil();
    
    @InjectMocks
    private RecommendServiceImpl recommendService;
    
    private Course javaCourse;
    private Course pythonCourse;
    private Course aiCourse;
    private Course mathCourse;
    
    @BeforeEach
    void setUp() {
        // 准备测试数据
        javaCourse = new Course();
        javaCourse.setId(1L);
        javaCourse.setTitle("Java编程入门到精通");
        javaCourse.setDescription("全面讲解Java编程基础、面向对象、集合框架、多线程和设计模式等核心内容");
        javaCourse.setPrice(new BigDecimal("99.00"));
        javaCourse.setStatus(2);
        javaCourse.setLearningCount(100);
        javaCourse.setLevel(2);
        javaCourse.setCreateTime(LocalDateTime.now());
        
        pythonCourse = new Course();
        pythonCourse.setId(2L);
        pythonCourse.setTitle("Python数据分析与可视化");
        pythonCourse.setDescription("使用Python进行数据处理、分析和可视化，包含NumPy、Pandas和Matplotlib等库的使用");
        pythonCourse.setPrice(new BigDecimal("88.00"));
        pythonCourse.setStatus(2);
        pythonCourse.setLearningCount(80);
        pythonCourse.setLevel(2);
        pythonCourse.setCreateTime(LocalDateTime.now());
        
        aiCourse = new Course();
        aiCourse.setId(3L);
        aiCourse.setTitle("人工智能与机器学习基础");
        aiCourse.setDescription("介绍人工智能和机器学习的基本概念、算法和应用，使用Python实现各种机器学习模型");
        aiCourse.setPrice(new BigDecimal("128.00"));
        aiCourse.setStatus(2);
        aiCourse.setLearningCount(120);
        aiCourse.setLevel(3);
        aiCourse.setCreateTime(LocalDateTime.now());
        
        mathCourse = new Course();
        mathCourse.setId(4L);
        mathCourse.setTitle("高等数学导论");
        mathCourse.setDescription("涵盖微积分、线性代数和概率统计等数学基础知识，为工程和科学研究打下基础");
        mathCourse.setPrice(new BigDecimal("68.00"));
        mathCourse.setStatus(2);
        mathCourse.setLearningCount(60);
        mathCourse.setLevel(1);
        mathCourse.setCreateTime(LocalDateTime.now());
    }
    
    @Test
    void testGetSimilarCourses() {
        // 模拟数据库查询
        when(courseRepository.findById(1L)).thenReturn(javaCourse);
        when(courseRepository.findAllPublishedCourses()).thenReturn(Arrays.asList(javaCourse, pythonCourse, aiCourse, mathCourse));
        
        // 调用被测方法
        List<RecommendCourseDTO> similarCourses = recommendService.getSimilarCourses(1L, 3);
        
        // 验证结果
        assertNotNull(similarCourses);
        assertEquals(3, similarCourses.size());
        // 验证Python课程应该比数学课程更相似
        assertEquals(2L, similarCourses.get(0).getId()); // Python应该排第一
    }
    
    @Test
    void testGetRecommendationsByKeyword() {
        // 模拟数据库查询
        when(courseRepository.findAllPublishedCourses()).thenReturn(Arrays.asList(javaCourse, pythonCourse, aiCourse, mathCourse));
        
        // 调用被测方法
        List<RecommendCourseDTO> recommendations = recommendService.getRecommendationsByKeyword("机器学习 人工智能", 3);
        
        // 验证结果
        assertNotNull(recommendations);
        assertEquals(3, recommendations.size());
        assertEquals(3L, recommendations.get(0).getId()); // AI课程应该排第一
    }
    
    @Test
    void testGetPersonalizedRecommendations() {
        // 模拟数据库查询
        when(courseRepository.findAllPublishedCourses()).thenReturn(Arrays.asList(javaCourse, pythonCourse, aiCourse, mathCourse));
        
        // 调用被测方法
        List<RecommendCourseDTO> recommendations = recommendService.getPersonalizedRecommendations(1L, 3);
        
        // 验证结果
        assertNotNull(recommendations);
        assertEquals(3, recommendations.size());
        assertEquals(3L, recommendations.get(0).getId()); // 学习人数最多的AI课程应该排第一
        assertEquals(1L, recommendations.get(1).getId()); // Java课程排第二
    }
} 