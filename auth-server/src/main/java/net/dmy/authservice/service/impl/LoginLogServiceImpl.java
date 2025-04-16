package net.dmy.authservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.authservice.entity.LoginLog;
import net.dmy.authservice.mapper.LoginLogMapper;
import net.dmy.authservice.service.LoginLogService;
import net.dmy.authservice.utils.IpUtil;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 登录日志服务实现类
 *
 * @author dmy
 * @date 2025-04-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginLogServiceImpl implements LoginLogService {

    private final LoginLogMapper loginLogMapper;
    private final Searcher ip2regionSearcher;

    @Override
    public void saveLoginLog(Long userId) {
        try {
            // 获取请求上下文
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                log.warn("无法获取请求上下文，跳过保存登录日志");
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            
            // 获取IP地址
            String ipAddress = IpUtil.getIpAddress(request);
            
            // 获取User-Agent
            String userAgent = request.getHeader("User-Agent");
            
            // 获取IP归属地
            String location = "未知";
            try {
                String region = ip2regionSearcher.search(ipAddress);
                if (region != null && !region.isEmpty()) {
                    location = region;
                }
            } catch (Exception e) {
                log.error("获取IP归属地失败: {}", e.getMessage());
            }

            // 构建登录日志对象
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(userId);
            loginLog.setLoginTime(LocalDateTime.now());
            loginLog.setIpAddress(ipAddress);
            loginLog.setLocation(location);
            loginLog.setUserAgent(userAgent);

            // 保存登录日志
            loginLogMapper.insert(loginLog);
            log.info("用户[{}]登录日志保存成功", userId);
        } catch (Exception e) {
            log.error("保存登录日志失败: {}", e.getMessage());
        }
    }
}