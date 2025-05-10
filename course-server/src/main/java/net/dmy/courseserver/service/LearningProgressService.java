package net.dmy.courseserver.service;

import com.github.pagehelper.PageInfo;
import net.dmy.courseserver.model.entity.LearningProgress;
import net.dmy.courseserver.model.vo.LearningVO;

/**
 * 学习进度服务接口
 *
 * @author dmy
 */
public interface LearningProgressService {

	/**
	 * 获取学习进度
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @param sectionId 小节ID
	 * @return 学习进度
	 */
	LearningProgress getProgress(Long userId, Long courseId, Long sectionId);

	/**
	 * 保存学习进度
	 * @param learningProgress 学习进度对象
	 * @return 是否成功
	 */
	boolean saveProgress(LearningProgress learningProgress);

	/**
	 * 获取用户在课程中的学习进度列表
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @return 学习进度列表
	 */
	LearningProgress[] getProgressByCourse(Long userId, Long courseId);

	/**
	 * 计算用户在课程中的总体进度百分比
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @return 进度百分比(0-100)
	 */
	int calculateCourseProgress(Long userId, Long courseId);

	/**
	 * 标记小节为已完成
	 * @param userId 用户ID
	 * @param courseId 课程ID
	 * @param sectionId 小节ID
	 * @return 是否成功
	 */
	boolean markSectionCompleted(Long userId, Long courseId, Long sectionId);

	
	/**
	 * 获取用户学习记录列表
	 * @param userId 用户ID
	 * @param pageNum 页码
	 * @param pageSize 每页大小
	 * @return 分页的学习记录列表
	 */
	PageInfo<LearningVO> getLearningVOList(Long userId, int pageNum, int pageSize);

}