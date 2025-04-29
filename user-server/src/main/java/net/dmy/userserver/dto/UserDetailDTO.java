package net.dmy.userserver.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 用户详情DTO
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户详情数据传输对象")
public class UserDetailDTO {

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID")
	private Long id;

	/**
	 * 用户名
	 */
	@Schema(description = "用户名")
	private String userName;

	/**
	 * 昵称
	 */
	@Schema(description = "昵称")
	private String nickName;

	/**
	 * 头像
	 */
	@Schema(description = "头像地址")
	private String avatar;

	/**
	 * 邮箱
	 */
	@Schema(description = "邮箱")
	private String email;

	/**
	 * 手机号
	 */
	@Schema(description = "手机号")
	private String phonenumber;

	@Schema(description = "真实姓名")
	private String realName;

	@Schema(description = "性别")
	private String gender;

	@Schema(description = "生日")
	private Date birthday;

	@Schema(description = "地址")
	private String address;

	@Schema(description = "教育背景")
	private String education;

	@Schema(description = "个人介绍")
	private String introduction;

	/**
	 * 状态：0-正常，1-禁用
	 */
	@Schema(description = "状态：0-正常，1-禁用")
	private String status;

	/**
	 * 用户角色列表
	 */
	@Schema(description = "用户角色列表")
	private List<String> roles;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private java.sql.Timestamp createTime;

	/**
	 * 最后登录时间
	 */
	@Schema(description = "最后登录时间")
	@JSONField(format = "yyyy-MM-dd HH:mm:ss")
	private java.sql.Timestamp loginTime;

	/**
	 * 最后登录IP
	 */
	@Schema(description = "最后登录IP")
	private String loginIp;

}