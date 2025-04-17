package net.dmy.userserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 角色菜单DTO
 *
 * @author dmy
 * @date 2025-04-15
 */
@Data
@Schema(description = "角色菜单数据传输对象")
public class RoleMenuDTO {
    
    /**
     * 菜单ID列表
     */
    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}