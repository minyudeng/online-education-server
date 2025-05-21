package net.dmy.analyticsserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.analyticsserver.entity.CourseKnowledge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程知识点关联Mapper
 */
@Mapper
public interface CourseKnowledgeMapper extends BaseMapper<CourseKnowledge> {
} 