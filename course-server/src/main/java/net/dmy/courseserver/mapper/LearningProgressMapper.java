package net.dmy.courseserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.dmy.courseserver.model.entity.LearningProgress;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * 学习进度数据访问层
 *
 * @author dmy
 */
@Repository
public interface LearningProgressMapper extends BaseMapper<LearningProgress> {

	/**
	 * 查询用户的课程学习进度
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @param sectionId 小节ID
	 * @return 学习进度
	 */
	LearningProgress getProgress(@Param("userId") Long userId, @Param("courseId") Long courseId,
			@Param("sectionId") Long sectionId);

	/**
	 * 获取用户在课程中已完成的小节数量
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @return 已完成小节数量
	 */
	Integer getCompletedSectionCount(@Param("userId") Long userId, @Param("courseId") Long courseId);

	/**
	 * 批量获取用户对课程小节的学习进度
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @return 学习进度列表
	 */
	LearningProgress[] getProgressListByCourse(@Param("userId") Long userId, @Param("courseId") Long courseId);
	
	/**
	 * 获取用户最近的学习记录
	 * @param userId 用户ID
	 * @return 最近的学习进度记录，如果没有则返回null
	 */
	LearningProgress getLatestProgressByUser(@Param("userId") Long userId);
	
	/**
	 * 获取用户所有的学习记录，用于分页查询
	 * @param userId 用户ID
	 * @return 学习进度记录列表
	 */
	List<LearningProgress> getProgressListByUserWithPaging(@Param("userId") Long userId);
	
	/**
	 * 获取用户的学习记录和选课记录（包括已选课但没有学习记录的课程）
	 * @param userId 用户ID
	 * @return 课程信息映射列表，每个映射包含课程ID、是否有学习记录和学习进度信息
	 */
	List<Map<String, Object>> getEnrollmentAndProgressList(@Param("userId") Long userId);

}