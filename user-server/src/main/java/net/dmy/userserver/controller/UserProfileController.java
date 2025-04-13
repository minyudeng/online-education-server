package net.dmy.userserver.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.dmy.common.response.Result;
import net.dmy.userserver.dto.UserProfileDTO;
import net.dmy.userserver.dto.UserProfileUpdateDTO;
import net.dmy.userserver.service.UserProfileService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

/**
 * 用户个人资料控制器
 *
 * @author dmy
 * @date 2025-03-29
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户个人资料", description = "用户个人资料相关接口")
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * 获取当前用户个人资料
     *
     * @return 用户资料
     */
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取个人资料", description = "获取当前登录用户的个人资料")
    public Result<UserProfileDTO> getUserProfile() {
        UserProfileDTO profile = userProfileService.getCurrentUserProfile();
        return Result.success(profile);
    }

    /**
     * 更新用户个人资料
     *
     * @param profileUpdate 个人资料更新信息
     * @return 更新结果
     */
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "更新个人资料", description = "更新当前登录用户的个人资料")
    public Result<String> updateUserProfile(@Valid @RequestBody UserProfileUpdateDTO profileUpdate) {
        userProfileService.updateUserProfile(profileUpdate);
        return Result.success("更新成功");
    }

    /**
     * 上传用户头像
     *
     * @param avatar 头像文件
     * @return 头像URL
     */
    @PostMapping("/avatar")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "上传头像", description = "上传用户头像")
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile avatar) {
        String avatarUrl = userProfileService.uploadAvatar(avatar);
        return Result.success(avatarUrl);
    }

    /**
     * 修改用户密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @PutMapping("/password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "修改密码", description = "修改当前登录用户的密码")
    public Result<String> updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        userProfileService.updatePassword(oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    /**
     * 更新用户通知设置
     *
     * @param notificationSettings 通知设置
     * @return 更新结果
     */
    @PutMapping("/notifications")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "更新通知设置", description = "更新当前登录用户的通知设置")
    public Result<String> updateNotificationSettings(@RequestBody Object notificationSettings) {
        // TODO: 实现通知设置更新
        return Result.success("通知设置更新成功");
    }
}