package net.dmy.userserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 用户状态DTO
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "用户状态数据传输对象")
public class UserStatusDTO {

    /**
     * 状态：0-正常，1-禁用
     */
    @NotBlank(message = "状态不能为空")
    @Schema(description = "状态：0-正常，1-禁用")
    private String status;
}