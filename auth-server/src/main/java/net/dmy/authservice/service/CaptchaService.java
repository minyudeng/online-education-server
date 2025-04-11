package net.dmy.authservice.service;

/**
 * 验证码服务接口
 * 定义验证码生成、验证等功能
 *
 * @author dmy
 * @date 2023-06-03
 */
public interface CaptchaService {

    /**
     * 生成验证码并发送到指定邮箱
     *
     * @param email 邮箱地址
     * @param operation 操作类型，如"注册"、"重置密码"等
     * @return 处理结果，通常返回true表示发送成功
     */
    boolean sendEmailCaptcha(String email, String operation);

    /**
     * 验证邮箱验证码是否正确
     *
     * @param email 邮箱地址
     * @param captcha 用户输入的验证码
     * @return 验证结果
     */
    boolean verifyEmailCaptcha(String email, String captcha);
} 