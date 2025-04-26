package net.dmy.userserver.controller;

import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.response.Result;
import net.dmy.common.utils.JwtUtil;
import net.dmy.userserver.dto.AvatarUpdateDTO;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.entity.UserProfile;
import net.dmy.userserver.service.SysUserService;
import net.dmy.userserver.service.UserProfileService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Timestamp;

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
    private final SysUserService sysUserService;
    private final JwtUtil jwtUtil;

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
    @Transactional
    public Result<UserProfile> getCurrentProfile(HttpServletRequest request) {
        try {
            // 获取Authorization头
            String authHeader = request.getHeader("Authorization");
            
            // 从Authorization头获取Token
            String token = jwtUtil.getToken(authHeader);
            
            if (token == null) {
                log.error("未提供有效的认证令牌");
                return Result.fail(401, "用户未认证");
            }
            
            // 从token中获取用户名
            String username = jwtUtil.extractUsername(token);
            
            if (username != null) {
                // 查询用户ID
                SysUser user = sysUserService.getByUserName(username);
                if (user == null) {
                    log.error("用户名对应的用户不存在: {}", username);
                    return Result.fail(404, "用户不存在");
                }
                
                // 根据用户ID获取用户资料
                UserProfile profile = userProfileService.getProfileByUserId(user.getId());
                // 不存在则创建用户资料
                if (profile == null) {
                    UserProfile newProfile = UserProfile
                            .builder()
                            .userId(user.getId())
                            .nickName(username)
                            .createTime(new Timestamp(System.currentTimeMillis()))
                            .build();
                    userProfileService.createProfile(newProfile);
                    // 获取用户资料
                    profile = userProfileService.getProfileByUserId(user.getId());
                }

                return Result.success(profile);
            } else {
                log.error("从令牌中无法提取用户名");
                return Result.fail(401, "无效的认证令牌");
            }
        } catch (Exception e) {
            log.error("获取当前用户资料失败: {}", e.getMessage(), e);
            return Result.fail(500, "获取当前用户资料失败: " + e.getMessage());
        }
    }

    @GlobalTransactional
    @PostMapping("/avatar")
    @Operation(summary = "更新用户头像", description = "上传并更新用户头像")
    public Result<AvatarUpdateDTO> updateAvatar(@RequestPart("avatar") MultipartFile avatar, HttpServletRequest request) {
        AvatarUpdateDTO result = userProfileService.updateUserAvatar(avatar, request);
        return Result.success(result);
    }
}