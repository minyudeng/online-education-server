package net.dmy.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.userserver.dto.AvatarUpdateDTO;
import net.dmy.userserver.entity.UserProfile;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户个人资料服务接口
 * 提供用户个人资料的增删改查等功能
 *
 * @author dmy
 * @date 2025-04-19
 */
public interface UserProfileService extends IService<UserProfile> {

    /**
     * 根据用户ID获取用户资料
     * 
     * @param userId 用户ID
     * @return 用户资料，如果不存在则返回null
     */
    UserProfile getProfileByUserId(Long userId);
    
    /**
     * 创建用户资料
     * 
     * @param userProfile 用户资料
     * @return 是否创建成功
     */
    boolean createProfile(UserProfile userProfile);
    
    /**
     * 更新用户资料
     * 
     * @param userProfile 用户资料
     * @return 是否更新成功
     */
    boolean updateProfile(UserProfile userProfile);

    /**
     * 上传头像
     * @param avatarFile
     * @param request
     * @return
     */
    AvatarUpdateDTO updateUserAvatar(MultipartFile avatarFile, HttpServletRequest request);
}