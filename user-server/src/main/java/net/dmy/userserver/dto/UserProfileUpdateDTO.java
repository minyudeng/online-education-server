package net.dmy.userserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 用户个人资料更新DTO
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "用户资料更新参数")
public class UserProfileUpdateDTO {

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    @Size(min = 2, max = 20, message = "昵称长度必须在2-20个字符之间")
    private String nickName;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 个人简介
     */
    @Schema(description = "个人简介")
    @Size(max = 500, message = "个人简介长度不能超过500个字符")
    private String introduction;
}