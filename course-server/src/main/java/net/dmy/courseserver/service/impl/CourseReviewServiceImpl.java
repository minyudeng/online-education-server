package net.dmy.courseserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.courseserver.feign.UserFeignClient;
import net.dmy.courseserver.mapper.CourseReviewMapper;
import net.dmy.courseserver.model.dto.CourseReviewDTO;
import net.dmy.courseserver.model.entity.CourseReview;
import net.dmy.courseserver.model.enums.ReviewStatusEnum;
import net.dmy.courseserver.service.CourseReviewService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 课程评价服务实现类
 *
 * @author dmy
 */
@Service
@Slf4j
public class CourseReviewServiceImpl extends ServiceImpl<CourseReviewMapper, CourseReview>
		implements CourseReviewService {

	private final UserFeignClient userFeignClient;

	public CourseReviewServiceImpl(UserFeignClient userFeignClient) {
		this.userFeignClient = userFeignClient;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Long createReview(CourseReviewDTO reviewDTO) {
		// 检查用户是否已评价
		if (checkUserReviewed(reviewDTO.getCourseId(), reviewDTO.getUserId())) {
			log.error("用户已评价该课程, courseId: {}, userId: {}", reviewDTO.getCourseId(), reviewDTO.getUserId());
			return null;
		}

		UserDTO userDTO = userFeignClient.getUserById(reviewDTO.getUserId()).getData();
		if (userDTO == null) {
			log.error("没有该用户, userId: {}", reviewDTO.getUserId());
			throw new BusinessException("没有该用户");
		}
		else {
			reviewDTO.setUserName(userDTO.getNickName());
			reviewDTO.setUserAvatar(userDTO.getAvatar());
		}

		CourseReview review = new CourseReview();
		BeanUtils.copyProperties(reviewDTO, review);

		// 设置默认值
		review.setStatus(ReviewStatusEnum.PUBLISHED.getCode()); // 默认已发布状态
		review.setCreateTime(LocalDateTime.now());
		review.setUpdateTime(LocalDateTime.now());
		review.setIsDeleted(0);

		// 保存评价
		save(review);

		return review.getId();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean removeReviewById(Long reviewId, Long userId) {
		CourseReview dbReview = getById(reviewId);
		if (dbReview == null) {
			log.error("评价不存在, id: {}", reviewId);
			return false;
		}

		// 检查是否是自己的评价
		if (!dbReview.getUserId().equals(userId)) {
			log.error("无权删除他人评价, reviewId: {}, userId: {}", reviewId, userId);
			return false;
		}

		return removeById(reviewId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateReviewStatus(Long reviewId, Integer status) {
		CourseReview dbReview = getById(reviewId);
		if (dbReview == null) {
			log.error("评价不存在, id: {}", reviewId);
			return false;
		}

		CourseReview review = new CourseReview();
		review.setId(reviewId);
		review.setStatus(status);
		review.setUpdateTime(LocalDateTime.now());

		return updateById(review);
	}

	@Override
	public IPage<CourseReview> pageReviewsByCourseId(Page<CourseReview> page, Long courseId) {
		return baseMapper.selectReviewsByCourseId(page, courseId);
	}

	@Override
	public Double getAvgRatingByCourseId(Long courseId) {
		return baseMapper.calculateAvgRating(courseId);
	}

	@Override
	public boolean checkUserReviewed(Long courseId, Long userId) {
		LambdaQueryWrapper<CourseReview> wrapper = new LambdaQueryWrapper<>();
		wrapper.eq(CourseReview::getCourseId, courseId);
		wrapper.eq(CourseReview::getUserId, userId);

		return count(wrapper) > 0;
	}

}