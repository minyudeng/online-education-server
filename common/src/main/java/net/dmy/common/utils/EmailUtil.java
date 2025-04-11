package net.dmy.common.utils;

import lombok.extern.slf4j.Slf4j;
import net.dmy.common.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * 邮件工具类
 * 提供静态方法方便其他模块调用邮件发送功能
 *
 * @author dmy
 * @date 2023-06-03
 */
@Component
@Slf4j
public class EmailUtil {

    @Autowired(required = false)
    private EmailService emailService;

    // 静态引用，用于在静态方法中调用
    private static EmailUtil emailUtil;

    @PostConstruct
    public void init() {
        emailUtil = this;
    }

    /**
     * 检查邮件服务是否可用
     * 
     * @return 邮件服务是否可用
     */
    private static boolean isEmailServiceAvailable() {
        if (emailUtil == null || emailUtil.emailService == null) {
            log.warn("邮件服务未配置或不可用");
            return false;
        }
        return true;
    }

    /**
     * 发送简单文本邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    public static void sendSimpleMail(String to, String subject, String content) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        try {
            emailUtil.emailService.sendSimpleMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送简单邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送HTML格式邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content HTML内容
     */
    public static void sendHtmlMail(String to, String subject, String content) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        try {
            emailUtil.emailService.sendHtmlMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送HTML邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送带附件的邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param filePath 附件路径
     */
    public static void sendAttachmentMail(String to, String subject, String content, String filePath) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        try {
            emailUtil.emailService.sendAttachmentMail(to, subject, content, filePath);
        } catch (Exception e) {
            log.error("发送带附件邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送带模板的邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param templateName 模板名称
     * @param variables 模板变量
     */
    public static void sendTemplateMail(String to, String subject, String templateName, Map<String, Object> variables) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        try {
            emailUtil.emailService.sendTemplateMail(to, subject, templateName, variables);
        } catch (Exception e) {
            log.error("发送模板邮件失败: {}", e.getMessage());
            // 尝试降级为简单邮件
            try {
                sendVerificationCode(to, (String) variables.get("code"));
            } catch (Exception ex) {
                log.error("降级发送邮件也失败: {}", ex.getMessage());
            }
        }
    }

    /**
     * 发送验证码邮件
     *
     * @param to 收件人邮箱
     * @param code 验证码
     */
    public static void sendVerificationCode(String to, String code) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        
        String subject = "在线教育平台 - 验证码";
        String content = "您好，您的验证码是：" + code + "，有效期10分钟，请勿泄露给他人。";
        try {
            sendSimpleMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送验证码邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 使用模板发送验证码邮件
     *
     * @param to 收件人邮箱
     * @param code 验证码
     * @param operation 操作类型，如"注册"、"找回密码"等
     * @param expireMinutes 验证码有效期（分钟）
     */
    public static void sendVerificationCodeTemplate(String to, String code, String operation, int expireMinutes) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        
        try {
            String subject = "在线教育平台 - 验证码";
            Map<String, Object> variables = new HashMap<>();
            variables.put("code", code);
            variables.put("operation", operation);
            variables.put("expireMinutes", expireMinutes);
            sendTemplateMail(to, subject, "verification-code", variables);
        } catch (Exception e) {
            log.error("使用模板发送验证码失败，降级为普通验证码邮件: {}", e.getMessage());
            // 如果模板邮件发送失败，降级为普通验证码邮件
            sendVerificationCode(to, code);
        }
    }

    /**
     * 发送欢迎邮件
     *
     * @param to 收件人邮箱
     * @param username 用户名
     */
    public static void sendWelcomeEmail(String to, String username) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        
        String subject = "欢迎加入在线教育平台";
        String content = "尊敬的 " + username + "，<br><br>"
                + "欢迎您加入在线教育平台！我们很高兴您成为我们平台的一员。<br>"
                + "在这里，您可以学习各种课程，提升自己的技能和知识。<br><br>"
                + "如有任何问题，请随时联系我们的客服团队。<br><br>"
                + "祝您学习愉快！<br><br>"
                + "在线教育平台团队";
        try {
            sendHtmlMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送欢迎邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送重置密码邮件
     *
     * @param to 收件人邮箱
     * @param resetLink 重置链接
     */
    public static void sendPasswordResetEmail(String to, String resetLink) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        
        String subject = "在线教育平台 - 密码重置";
        String content = "您好，<br><br>"
                + "您最近请求重置密码。请点击下面的链接来重置您的密码：<br><br>"
                + "<a href='" + resetLink + "'>点击此处重置密码</a><br><br>"
                + "如果您没有请求重置密码，请忽略此邮件。<br><br>"
                + "此链接有效期为24小时。<br><br>"
                + "在线教育平台团队";
        try {
            sendHtmlMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送密码重置邮件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送课程购买成功邮件
     *
     * @param to 收件人邮箱
     * @param courseName 课程名称
     * @param orderNumber 订单号
     */
    public static void sendCoursePaymentSuccessEmail(String to, String courseName, String orderNumber) {
        if (!isEmailServiceAvailable()) {
            return;
        }
        
        String subject = "在线教育平台 - 课程购买成功";
        String content = "您好，<br><br>"
                + "恭喜您成功购买课程：<strong>" + courseName + "</strong><br><br>"
                + "订单号：" + orderNumber + "<br><br>"
                + "您现在可以登录平台开始学习了。<br><br>"
                + "祝您学习愉快！<br><br>"
                + "在线教育平台团队";
        try {
            sendHtmlMail(to, subject, content);
        } catch (Exception e) {
            log.error("发送课程购买成功邮件失败: {}", e.getMessage());
        }
    }
}