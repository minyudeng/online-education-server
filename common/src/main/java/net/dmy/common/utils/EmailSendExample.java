package net.dmy.common.utils;

/**
 * 邮件发送示例类
 * 展示如何在其他微服务中使用EmailUtil工具类
 * 
 * 注意：此类仅作为示例，不参与实际运行
 * 
 * @author dmy
 * @date 2023-06-03
 */
public class EmailSendExample {
    
    /**
     * 示例：发送简单验证码
     * 
     * @param email 用户邮箱
     * @param code 验证码
     */
    public void sendVerificationCodeExample(String email, String code) {
        // 直接调用工具类的静态方法即可
        EmailUtil.sendVerificationCode(email, code);
    }
    
    /**
     * 示例：使用模板发送验证码
     * 
     * @param email 用户邮箱
     * @param code 验证码
     */
    public void sendVerificationCodeWithTemplateExample(String email, String code) {
        // 使用模板发送验证码，更加美观
        EmailUtil.sendVerificationCodeTemplate(email, code, "注册账号", 10);
    }
    
    /**
     * 示例：用户注册成功发送欢迎邮件
     * 
     * @param email 用户邮箱
     * @param username 用户名
     */
    public void sendWelcomeEmailExample(String email, String username) {
        // 发送欢迎邮件
        EmailUtil.sendWelcomeEmail(email, username);
    }
    
    /**
     * 示例：发送密码重置邮件
     * 
     * @param email 用户邮箱
     * @param resetToken 重置令牌
     */
    public void sendPasswordResetEmailExample(String email, String resetToken) {
        // 构建重置链接
        String resetLink = "https://youreducationplatform.com/reset-password?token=" + resetToken;
        
        // 发送密码重置邮件
        EmailUtil.sendPasswordResetEmail(email, resetLink);
    }
    
    /**
     * 示例：课程购买成功通知
     * 
     * @param email 用户邮箱
     * @param courseName 课程名称
     * @param orderNumber 订单号
     */
    public void sendCoursePaymentSuccessEmailExample(String email, String courseName, String orderNumber) {
        // 发送课程购买成功通知
        EmailUtil.sendCoursePaymentSuccessEmail(email, courseName, orderNumber);
    }
    
    /**
     * 示例：发送HTML格式的自定义邮件
     * 
     * @param email 用户邮箱
     */
    public void sendCustomHtmlEmailExample(String email) {
        String subject = "课程推荐";
        String content = "<h2>为您推荐的热门课程</h2>"
                + "<ul>"
                + "<li><strong>Java高级编程</strong> - 深入学习Java核心技术</li>"
                + "<li><strong>Spring Boot实战</strong> - 快速构建微服务应用</li>"
                + "<li><strong>Web全栈开发</strong> - 前后端一体化开发实践</li>"
                + "</ul>"
                + "<p>点击<a href='https://youreducationplatform.com/courses'>这里</a>查看更多课程</p>";
        
        // 发送HTML格式邮件
        EmailUtil.sendHtmlMail(email, subject, content);
    }
}