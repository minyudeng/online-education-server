package net.dmy.userserver.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 系统角色实体
 *
 * @author dmy &#064;date 2025-03-29
 */
@Data
@Schema(description = "系统角色实体")
public class SysRole {

	/**
	 * 角色ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "角色ID")
	private long id;

	/**
	 * 角色名称
	 */
	@Schema(description = "角色名称")
	private String name;

	/**
	 * 角色编码，用于权限校验
	 */
	@Schema(description = "角色编码")
	private String roleKey;

	/**
	 * 状态：0-正常，1-禁用
	 */
	@Schema(description = "状态：0-正常，1-禁用")
	private long status;

	/**
	 * 创建时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "创建时间")
	private java.sql.Timestamp createTime;

	/**
	 * 创建者
	 */
	@Schema(description = "创建者")
	private long createBy;

	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间")
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private java.sql.Timestamp updateTime;

	/**
	 * 更新者
	 */
	@Schema(description = "更新者")
	private long updateBy;

}
