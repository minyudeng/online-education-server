package net.dmy.userserver.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 系统菜单权限实体
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "系统菜单实体")
public class SysMenu {

	/**
	 * 菜单ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@Schema(description = "权限ID")
	private long id;

	/**
	 * 父菜单ID
	 */
	@Schema(description = "父菜单ID")
	private long parentId;

	/**
	 * 菜单名称
	 */
	@Schema(description = "菜单名称")
	private String menuName;

	/**
	 * 菜单路径
	 */
	@Schema(description = "菜单路径")
	private String path;

	/**
	 * 可见：0-正常，1-禁用
	 */
	@Schema(description = "可见：0-正常，1-禁用")
	private long visible;

	/**
	 * 状态：0-正常，1-禁用
	 */
	@Schema(description = "状态：0-正常，1-禁用")
	private long status;

	/**
	 * 权限标识，用于权限校验，如user:read
	 */
	@Schema(description = "权限编码")
	private String perms;

	/**
	 * 显示顺序
	 */
	@Schema(description = "显示顺序")
	private long orderNum;

	/**
	 * 权限类型（1 菜单 2 按钮 3 API）
	 */
	@Schema(description = "权限类型（1菜单 2按钮 3API）")
	private String type;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private java.sql.Timestamp createTime;

	/**
	 * 创建者
	 */
	@Schema(description = "创建者")
	private long createBy;

	/**
	 * 更新时间
	 */
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "更新时间")
	private java.sql.Timestamp updateTime;

	/**
	 * 更新者
	 */
	@Schema(description = "更新者")
	private long updateBy;

	/**
	 * 子菜单列表
	 */
	@TableField(exist = false)
	@Schema(description = "子菜单列表")
	private List<SysMenu> children;

}
