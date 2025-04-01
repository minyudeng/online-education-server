package net.dmy.userserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * 用户角色关联实体 RBAC模型中用户与角色的多对多关系映射表
 *
 * @author dmy &#064;date 2025-03-29
 */
@Data
@AllArgsConstructor
@Builder
public class SysUserRole {

	/**
	 * 主键ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "主键ID")
	private long id;

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID")
	private long uid;

	/**
	 * 角色ID
	 */
	@Schema(description = "角色ID")
	private long rid;

}
