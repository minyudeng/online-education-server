package net.dmy.userserver.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 菜单DTO
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Schema(description = "菜单数据传输对象")
public class MenuDTO {

    /**
     * 菜单ID
     */
    @Schema(description = "菜单ID（新增时不需要传）")
    private Long id;

    /**
     * 父菜单ID
     */
    @Schema(description = "父菜单ID，顶级菜单为0")
    @NotNull(message = "父菜单ID不能为空")
    private Long parentId;

    /**
     * 菜单名称
     */
    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    @Size(min = 2, max = 50, message = "菜单名称长度必须在2-50个字符之间")
    private String menuName;

    /**
     * 菜单路径
     */
    @Schema(description = "菜单路径（仅菜单类型需要）")
    private String path;

    /**
     * 权限标识
     */
    @Schema(description = "权限标识，如user:read（非菜单类型需要）")
    private String perms;

    /**
     * 权限类型（1 菜单 2 按钮 3 API）
     */
    @Schema(description = "权限类型（1菜单 2按钮 3API）")
    @NotBlank(message = "权限类型不能为空")
    private String type;

    /**
     * 显示顺序
     */
    @Schema(description = "显示顺序")
    @NotNull(message = "显示顺序不能为空")
    @Min(value = 0, message = "显示顺序必须大于等于0")
    private Long orderNum;

    /**
     * 状态：0-正常，1-禁用
     */
    @Schema(description = "状态：0-正常，1-禁用")
    @NotNull(message = "状态不能为空")
    private Long status;
}