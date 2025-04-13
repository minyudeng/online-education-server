package net.dmy.userserver.service;

import net.dmy.userserver.dto.UserProfileDTO;
import net.dmy.userserver.dto.UserProfileUpdateDTO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户个人资料服务接口
 *
 * @author dmy
 * @date 2025-03-29
 */
public interface UserProfileService {

    /**
     * 获取当前登录用户的个人资料
     *
     * @return 用户个人资料
     */
    UserProfileDTO getCurrentUserProfile();

    /**
     * 更新用户个人资料
     *
     * @param profileUpdate 个人资料更新信息
     */
    void updateUserProfile(UserProfileUpdateDTO profileUpdate);

    /**
     * 上传用户头像
     *
     * @param avatar 头像文件
     * @return 头像URL
     */
    String uploadAvatar(MultipartFile avatar);

    /**
     * 修改用户密码
     *
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void updatePassword(String oldPassword, String newPassword);
}