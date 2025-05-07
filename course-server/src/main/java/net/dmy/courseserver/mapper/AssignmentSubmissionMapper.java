package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.AssignmentSubmission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 作业提交Mapper接口
 *
 * @author dmy
 */
@Mapper
public interface AssignmentSubmissionMapper extends BaseMapper<AssignmentSubmission> {

}