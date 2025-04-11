package net.dmy.authservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.authservice.service.CaptchaService;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.utils.EmailUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类
 *
 * @author dmy
 * @date 2023-06-03
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CaptchaServiceImpl implements CaptchaService {

    private final StringRedisTemplate redisTemplate;
    
    // 验证码在Redis中的前缀
    private static final String CAPTCHA_PREFIX = "auth:captcha:email:";
    // 验证码长度
    private static final int CAPTCHA_LENGTH = 6;
    // 验证码有效期（分钟）
    private static final int CAPTCHA_EXPIRE_MINUTES = 10;
    // 同一邮箱发送间隔（秒）
    private static final int SEND_INTERVAL_SECONDS = 60;

    @Override
    public boolean sendEmailCaptcha(String email, String operation) {
        if (email == null || email.isEmpty()) {
            throw new BusinessException("邮箱不能为空");
        }
        
        // 检查是否频繁发送
        String intervalKey = CAPTCHA_PREFIX + "interval:" + email;
        Boolean hasInterval = redisTemplate.hasKey(intervalKey);
        if (Boolean.TRUE.equals(hasInterval)) {
            Long ttl = redisTemplate.getExpire(intervalKey, TimeUnit.SECONDS);
            throw new BusinessException("请求过于频繁，请" + ttl + "秒后再试");
        }
        
        // 生成随机验证码
        String captcha = generateCaptcha(CAPTCHA_LENGTH);
        
        // 将验证码保存到Redis
        String key = CAPTCHA_PREFIX + email;
        redisTemplate.opsForValue().set(key, captcha, CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        // 设置发送间隔
        redisTemplate.opsForValue().set(intervalKey, "1", SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        
        log.info("发送验证码到邮箱: {}, 验证码: {}, 操作: {}", email, captcha, operation);
        
        try {
            // 调用common模块的邮件服务发送验证码
            EmailUtil.sendVerificationCodeTemplate(email, captcha, operation, CAPTCHA_EXPIRE_MINUTES);
            log.info("调用common模块的邮件服务发送验证码成功");
            return true;
        } catch (Exception e) {
            log.error("发送验证码邮件失败: {}", e.getMessage(), e);
            // 发送失败时删除Redis中的验证码
            redisTemplate.delete(key);
            redisTemplate.delete(intervalKey);
            throw new BusinessException("验证码发送失败，请稍后重试");
        }
    }

    @Override
    public boolean verifyEmailCaptcha(String email, String captcha) {
        if (email == null || email.isEmpty() || captcha == null || captcha.isEmpty()) {
            return false;
        }
        
        String key = CAPTCHA_PREFIX + email;
        String storedCaptcha = redisTemplate.opsForValue().get(key);
        
        // 验证码正确，删除Redis中的验证码（一次性使用）
        if (captcha.equals(storedCaptcha)) {
            redisTemplate.delete(key);
            return true;
        }
        
        return false;
    }
    
    /**
     * 生成指定长度的随机数字验证码
     *
     * @param length 验证码长度
     * @return 随机验证码
     */
    private String generateCaptcha(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
} 