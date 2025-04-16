package net.dmy.authservice.service;

/**
 * 登录日志服务接口
 *
 * @author dmy
 * @date 2025-04-16
 */
public interface LoginLogService {

    /**
     * 保存用户登录日志
     * @param userId 用户ID
     */
    void saveLoginLog(Long userId);
}