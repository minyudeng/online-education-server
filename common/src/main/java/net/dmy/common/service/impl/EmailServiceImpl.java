package net.dmy.common.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.util.Map;

/**
 * 邮件服务实现
 * 实现邮件发送相关的方法
 *
 * @author dmy
 * @date 2023-06-03
 */
@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    // 使用@Autowired(required = false)表示JavaMailSender可选
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    // 使用@Autowired(required = false)表示TemplateEngine可选
    @Autowired(required = false)
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username:noreply@example.com}")
    private String from;

    @Override
    public void sendSimpleMail(String to, String subject, String content) {
        if (mailSender == null) {
            log.warn("邮件发送器未配置，无法发送邮件至: {}", to);
            return;
        }
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);

        try {
            mailSender.send(message);
            log.info("简单邮件已发送至: {}", to);
        } catch (Exception e) {
            log.error("发送简单邮件时发生错误", e);
            throw new RuntimeException("邮件发送失败", e);
        }
    }

    @Override
    public void sendHtmlMail(String to, String subject, String content) {
        if (mailSender == null) {
            log.warn("邮件发送器未配置，无法发送HTML邮件至: {}", to);
            return;
        }
        
        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("HTML邮件已发送至: {}", to);
        } catch (MessagingException e) {
            log.error("发送HTML邮件时发生错误", e);
            throw new RuntimeException("邮件发送失败", e);
        }
    }

    @Override
    public void sendAttachmentMail(String to, String subject, String content, String filePath) {
        if (mailSender == null) {
            log.warn("邮件发送器未配置，无法发送带附件邮件至: {}", to);
            return;
        }
        
        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            FileSystemResource file = new FileSystemResource(new File(filePath));
            String fileName = file.getFilename();
            helper.addAttachment(fileName, file);

            mailSender.send(message);
            log.info("带附件的邮件已发送至: {}", to);
        } catch (MessagingException e) {
            log.error("发送带附件的邮件时发生错误", e);
            throw new RuntimeException("邮件发送失败", e);
        }
    }

    @Override
    public void sendTemplateMail(String to, String subject, String templateName, Map<String, Object> variables) {
        if (mailSender == null) {
            log.warn("邮件发送器未配置，无法发送模板邮件至: {}", to);
            return;
        }
        
        if (templateEngine == null) {
            log.warn("模板引擎未配置，降级为简单邮件发送至: {}", to);
            sendSimpleMailFromTemplate(to, subject, variables);
            return;
        }
        
        try {
            Context context = new Context();
            if (variables != null) {
                variables.forEach(context::setVariable);
            }
            String content = templateEngine.process(templateName, context);

            this.sendHtmlMail(to, subject, content);
            log.info("模板邮件已发送至: {}", to);
        } catch (Exception e) {
            log.error("处理模板邮件时发生错误", e);
            // 降级为简单邮件
            sendSimpleMailFromTemplate(to, subject, variables);
        }
    }
    
    /**
     * 从模板变量创建简单文本邮件
     * 
     * @param to 接收者
     * @param subject 主题
     * @param variables 变量
     */
    private void sendSimpleMailFromTemplate(String to, String subject, Map<String, Object> variables) {
        StringBuilder content = new StringBuilder();
        content.append("邮件内容：\n\n");
        
        if (variables != null && !variables.isEmpty()) {
            variables.forEach((key, value) -> 
                content.append(key).append(": ").append(value).append("\n")
            );
        }
        
        sendSimpleMail(to, subject, content.toString());
        log.info("已降级为简单文本邮件发送至: {}", to);
    }
}