package net.dmy.userserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author dmy
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Schema(description = "角色信息实体")
@Builder
public class UserInfo {

	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "角色ID")
	private long uid;

	@Schema(description = "介绍")
	private String introduction;

	@Schema(description = "最后登录时间")
	private java.sql.Timestamp loginTime;

	@Schema(description = "最后登录IP")
	private String loginIp;

}
