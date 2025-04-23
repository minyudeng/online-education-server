package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.Result;
import net.dmy.userserver.dto.AvatarUpdateDTO;
import net.dmy.userserver.entity.UserProfile;
import net.dmy.userserver.feign.FileFeign;
import net.dmy.userserver.feign.dto.FileResponseDTO;
import net.dmy.userserver.mapper.UserProfileMapper;
import net.dmy.userserver.service.SysUserService;
import net.dmy.userserver.service.UserProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Timestamp;

/**
 * 用户个人资料服务实现类
 *
 * @author dmy
 * @date 2025-04-19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl extends ServiceImpl<UserProfileMapper, UserProfile> implements UserProfileService {

    private final UserProfileMapper userProfileMapper;

    private final FileFeign fileFeign;

    private final SysUserService sysUserService;

    @Override
    public UserProfile getProfileByUserId(Long userId) {
        return userProfileMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createProfile(UserProfile userProfile) {
        try {
            // 检查用户ID是否为空
            if (userProfile.getUserId() == null) {
                throw new BusinessException("用户ID不能为空");
            }
            
            // 检查是否已存在该用户的资料
            UserProfile existingProfile = getProfileByUserId(userProfile.getUserId());
            if (existingProfile != null) {
                throw new BusinessException("该用户已有个人资料");
            }
            
            // 设置创建时间
            userProfile.setCreateTime(new Timestamp(System.currentTimeMillis()));
            
            // 插入数据
            return userProfileMapper.insert(userProfile) > 0;
        } catch (Exception e) {
            log.error("创建用户资料失败: {}", e.getMessage(), e);
            throw new BusinessException("创建用户资料失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProfile(UserProfile userProfile) {
        try {
            // 检查用户ID是否为空
            if (userProfile.getUserId() == null) {
                throw new BusinessException("用户ID不能为空");
            }
            
            // 查询是否存在该用户的资料
            UserProfile existingProfile = getProfileByUserId(userProfile.getUserId());
            if (existingProfile == null) {
                throw new BusinessException("该用户资料不存在");
            }
            
            // 设置更新ID
            userProfile.setId(existingProfile.getId());
            
            // 执行更新操作
            return userProfileMapper.updateById(userProfile) > 0;
        } catch (Exception e) {
            log.error("更新用户资料失败: {}", e.getMessage(), e);
            throw new BusinessException("更新用户资料失败: " + e.getMessage());
        }
    }

    @Override
    public AvatarUpdateDTO updateUserAvatar(MultipartFile avatarFile, HttpServletRequest request) {
        // 获取当前用户ID
        UserDTO userDTO = sysUserService.getCurrentUser(request);
        Long userId = userDTO.getId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }

        try {
            // 调用文件服务上传头像
            Result<FileResponseDTO> response = fileFeign.uploadAvatar(avatarFile);

            if (response.getCode() != 200 || response.getData() == null) {
                throw new RuntimeException("头像上传失败");
            }

            FileResponseDTO fileInfo = response.getData();

            // 更新用户头像信息
            userProfileMapper.updateAvatar(userId, fileInfo.getUrl());

            // 返回头像信息
            return new AvatarUpdateDTO(fileInfo.getUrl(), fileInfo.getId());
        } catch (Exception e) {
            log.error("头像更新失败", e);
            throw new RuntimeException("头像更新失败: " + e.getMessage());
        }
    }
}