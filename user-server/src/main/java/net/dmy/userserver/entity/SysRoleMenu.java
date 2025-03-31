package net.dmy.userserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色权限关联实体 RBAC模型中角色与权限的多对多关系映射表
 *
 * @author dmy &#064;date 2025-03-29
 */
@Data
public class SysRoleMenu {

	/**
	 * 主键ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "主键ID")
	private long id;

	/**
	 * 角色ID
	 */
	@Schema(description = "角色ID")
	private long rid;

	/**
	 * 权限ID
	 */
	@Schema(description = "权限ID")
	private long mid;

}
