package net.dmy.paymentserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long courseId;
    
    private String orderNo;
    
    private BigDecimal amount;
    
    private String paymentMethod; // ALIPAY, WECHAT, etc.
    
    private String tradeNo; // 第三方支付平台交易号
    
    private Integer status; // 0-待支付，1-支付成功，2-支付失败
    
    private LocalDateTime createTime;
    
    private LocalDateTime payTime;
    
    private LocalDateTime completeTime;
    
    private String callbackContent; // 回调内容
} 