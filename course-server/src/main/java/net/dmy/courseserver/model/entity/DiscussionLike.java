package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dmy
 */
@Data
@Builder
public class DiscussionLike {

	@TableId(type = IdType.AUTO)
	private long id;

	private long discussionId;

	private long userId;

	private LocalDateTime likeTime;

	@TableLogic
	private Integer isDelete;

}
