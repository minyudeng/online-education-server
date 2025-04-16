package net.dmy.userserver.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author dmy
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Tag(name = "user", description = "用户实体")
public class SysUser implements Serializable {

	@Serial
	private static final long serialVersionUID = 4317337818874663187L;

	@Schema(description = "用户id")
	@TableId(value = "id", type = IdType.AUTO)
	private long id;

	@Schema(description = "用户名")
	private String userName;

	@Schema(description = "昵称")
	private String nickName;

	@Schema(description = "openId")
	private String openId;

	@Schema(description = "邮箱")
	private String email;

	@Schema(description = "电话")
	private String phonenumber;

	@Schema(description = "头像")
	private String avatar;

	@Schema(description = "介绍")
	private String introduction;

	@JSONField(serialize = false)
	@Schema(description = "密码")
	private String password;

	@Schema(description = "状态:0-正常, 1-禁用")
	private String status;

	@Schema(description = "删除标志:0-正常, 1-删除")
	private String delFlag;

	@Schema(description = "创建者")
	private String createBy;

	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "创建时间")
	private java.sql.Timestamp createTime;

	@Schema(description = "更新者")
	private String updateBy;

	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	@Schema(description = "更新时间")
	private java.sql.Timestamp updateTime;

}
