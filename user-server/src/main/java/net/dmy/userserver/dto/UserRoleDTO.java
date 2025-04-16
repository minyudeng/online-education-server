package net.dmy.userserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 用户角色DTO
 *
 * @author dmy
 * @date 2025-04-01
 */
@Data
@Schema(description = "用户角色数据传输对象")
public class UserRoleDTO {
    
    /**
     * 角色ID列表
     */
    @Schema(description = "角色ID列表")
    private List<Long> roleIds;
} 