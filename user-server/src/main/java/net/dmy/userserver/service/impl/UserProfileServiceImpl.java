package net.dmy.userserver.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.userserver.dto.UserProfileDTO;
import net.dmy.userserver.dto.UserProfileUpdateDTO;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.mapper.SysRoleMapper;
import net.dmy.userserver.mapper.SysUserMapper;
import net.dmy.userserver.service.UserProfileService;
import org.springframework.beans.BeanUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户个人资料服务实现类
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 文件上传根目录
     */
    private static final String UPLOAD_DIR = "uploads";

    /**
     * 头像存储路径
     */
    private static final String AVATAR_DIR = UPLOAD_DIR + "/avatars";

    @Override
    public UserProfileDTO getCurrentUserProfile() {
        // 获取当前用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 转换为DTO
        UserProfileDTO profileDTO = new UserProfileDTO();
        BeanUtils.copyProperties(user, profileDTO);
        
        // 获取用户角色
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(user.getId());
        List<String> roleList = roles.stream()
                .map(SysRole::getRoleKey)
                .collect(Collectors.toList());
        profileDTO.setRoles(roleList);
        
        return profileDTO;
    }

    @Override
    public void updateUserProfile(UserProfileUpdateDTO profileUpdate) {
        // 获取当前用户
        Long userId = getCurrentUserId();
        
        // 更新用户信息
        SysUser user = new SysUser();
        user.setId(userId);
        
        // 拷贝需要更新的字段
        BeanUtils.copyProperties(profileUpdate, user);
        
        // 更新用户
        sysUserMapper.updateById(user);
        
        log.info("用户个人资料更新成功，用户ID: {}", userId);
    }

    @Override
    public String uploadAvatar(MultipartFile avatar) {
        if (avatar.isEmpty()) {
            throw new RuntimeException("请选择要上传的文件");
        }
        
        // 获取文件后缀
        String originalFilename = avatar.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        
        // 生成新文件名
        String fileName = UUID.randomUUID() + suffix;
        
        // 确保目录存在
        File uploadDir = new File(AVATAR_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 保存文件
        try {
            Path filePath = Paths.get(AVATAR_DIR, fileName);
            Files.write(filePath, avatar.getBytes());
            
            // 更新用户头像
            String avatarUrl = "/api/uploads/avatars/" + fileName;
            SysUser user = new SysUser();
            user.setId(getCurrentUserId());
            user.setAvatar(avatarUrl);
            sysUserMapper.updateById(user);
            
            return avatarUrl;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败");
        }
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        // 获取当前用户
        Long userId = getCurrentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码不正确");
        }
        
        // 验证新密码强度
        if (newPassword.length() < 8) {
            throw new RuntimeException("密码长度不能少于8位");
        }
        
        // 更新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(updateUser);
        
        log.info("用户密码更新成功，用户ID: {}", userId);
    }
    
    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        return user.getId();
    }
}