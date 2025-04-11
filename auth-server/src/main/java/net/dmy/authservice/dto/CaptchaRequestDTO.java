package net.dmy.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 验证码请求DTO
 * 用于接收前端发送验证码的请求
 *
 * @author dmy
 * @date 2023-06-03
 */
@Data
@Schema(description = "验证码请求数据")
public class CaptchaRequestDTO {

    /**
     * 邮箱
     */
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱地址")
    private String email;

    /**
     * 操作类型
     */
    @NotBlank(message = "操作类型不能为空")
    @Schema(description = "操作类型，如：注册、找回密码等")
    private String operation;
} 