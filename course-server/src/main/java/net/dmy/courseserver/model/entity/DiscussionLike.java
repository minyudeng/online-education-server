package net.dmy.courseserver.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dmy
 */
@Data
public class DiscussionLike {

	@TableId(type = IdType.AUTO)
	private long id;

	private long discussionId;

	private long userId;

	private LocalDateTime likeTime;

}
