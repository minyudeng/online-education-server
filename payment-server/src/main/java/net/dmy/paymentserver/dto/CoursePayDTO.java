package net.dmy.paymentserver.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CoursePayDTO {
    private Long userId;
    private Long courseId;
    private String courseTitle;
    private BigDecimal amount;
    private String paymentMethod; // ALIPAY, WECHAT
} 