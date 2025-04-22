package net.dmy.userserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.response.Result;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.entity.UserProfile;
import net.dmy.userserver.feign.AuthServiceClient;
import net.dmy.userserver.service.SysUserService;
import net.dmy.userserver.service.UserProfileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户个人资料控制器
 * 提供用户个人资料的增删改查接口
 *
 * @author dmy
 * @date 2025-04-19
 */
@Slf4j
@RestController
@RequestMapping("/user/profile")
@RequiredArgsConstructor
@Tag(name = "用户个人资料", description = "用户个人资料接口")
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final AuthServiceClient authServiceClient;
    private final SysUserService sysUserService;

    /**
     * 获取用户个人资料
     *
     * @param userId 用户ID
     * @return 用户个人资料
     */
    @GetMapping("/{userId}")
    @Operation(summary = "获取用户个人资料", description = "根据用户ID获取用户个人资料")
    public Result<UserProfile> getProfile(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        try {
            UserProfile profile = userProfileService.getProfileByUserId(userId);
            if (profile == null) {
                return Result.fail(404, "用户资料不存在");
            }
            return Result.success(profile);
        } catch (Exception e) {
            log.error("获取用户资料失败: {}", e.getMessage(), e);
            return Result.fail(500, "获取用户资料失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户个人资料
     *
     * @param profile 用户个人资料
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新用户个人资料", description = "更新用户个人资料")
    public Result<Void> updateProfile(@RequestBody UserProfile profile) {
        try {
            boolean result = userProfileService.updateProfile(profile);
            if (!result) {
                return Result.fail(500, "更新用户资料失败");
            }
            return Result.success();
        } catch (BusinessException e) {
            log.error("更新用户资料失败: {}", e.getMessage());
            return Result.fail(400, e.getMessage());
        } catch (Exception e) {
            log.error("更新用户资料失败: {}", e.getMessage(), e);
            return Result.fail(500, "更新用户资料失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前用户个人资料
     *
     * @return 当前用户个人资料
     */
    @GetMapping("/current")
    @Operation(summary = "获取当前用户个人资料", description = "获取当前登录用户的个人资料")
    public Result<UserProfile> getCurrentProfile() {
        try {
            // 通过Feign客户端获取当前认证用户信息
            log.info("开始通过Feign调用auth-server获取用户信息");
            Result<Map<String, Object>> userInfoResult = authServiceClient.getCurrentUser();
            log.info("Feign调用auth-server返回结果: {}", userInfoResult);
            
            if (userInfoResult.getCode() != 200) {
                log.error("Feign调用失败: code={}, message={}", userInfoResult.getCode(), userInfoResult.getMessage());
                return Result.fail(userInfoResult.getCode(), userInfoResult.getMessage());
            }
            
            Map<String, Object> userInfo = userInfoResult.getData();
            String username = (String) userInfo.get("username");
            
            log.info("通过Feign获取到当前用户名: {}", username);
            
            if (username != null) {
                // 查询用户ID
                SysUser user = sysUserService.getByUserName(username);
                if (user == null) {
                    log.error("用户名对应的用户不存在: {}", username);
                    return Result.fail(404, "用户不存在");
                }
                
                log.info("找到用户: id={}, username={}", user.getId(), user.getUserName());
                
                // 根据用户ID获取用户资料
                UserProfile profile = userProfileService.getProfileByUserId(user.getId());
                if (profile == null) {
                    log.error("用户资料不存在: userId={}", user.getId());
                    return Result.fail(404, "用户资料不存在");
                }
                
                log.info("成功获取用户资料: userId={}", user.getId());
                return Result.success(profile);
            } else {
                log.error("Feign调用返回的用户名为null");
                return Result.fail(401, "用户未认证");
            }
        } catch (Exception e) {
            log.error("获取当前用户资料失败: {}", e.getMessage(), e);
            return Result.fail(500, "获取当前用户资料失败: " + e.getMessage());
        }
    }
}