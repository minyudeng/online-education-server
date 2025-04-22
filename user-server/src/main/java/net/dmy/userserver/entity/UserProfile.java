package net.dmy.userserver.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 用户个人资料实体类
 * 存储用户的详细个人信息
 * 
 * @author dmy
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Tag(name = "userProfile", description = "用户个人资料实体")
public class UserProfile implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "资料ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "性别(M-男,F-女)")
    private String gender;

    @JsonFormat(pattern="yyyy-MM-dd")
    @Schema(description = "出生日期")
    private Date birthday;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "电话")
    private String phonenumber;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "学历")
    private String education;

    @Schema(description = "个人简介")
    private String introduction;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private java.sql.Timestamp createTime;

    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private java.sql.Timestamp updateTime;
}