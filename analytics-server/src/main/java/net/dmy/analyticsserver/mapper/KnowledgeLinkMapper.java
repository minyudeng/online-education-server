package net.dmy.analyticsserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.analyticsserver.entity.KnowledgeLink;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识关系Mapper
 */
@Mapper
public interface KnowledgeLinkMapper extends BaseMapper<KnowledgeLink> {
} 