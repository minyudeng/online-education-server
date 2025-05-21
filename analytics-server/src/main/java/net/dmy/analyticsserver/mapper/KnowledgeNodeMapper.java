package net.dmy.analyticsserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.analyticsserver.entity.KnowledgeNode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识点Mapper
 */
@Mapper
public interface KnowledgeNodeMapper extends BaseMapper<KnowledgeNode> {
} 