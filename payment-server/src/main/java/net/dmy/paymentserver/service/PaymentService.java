package net.dmy.paymentserver.service;

import net.dmy.paymentserver.dto.CoursePayDTO;
import net.dmy.paymentserver.dto.PaymentDTO;
import net.dmy.paymentserver.entity.PaymentRecord;

import java.util.Map;

public interface PaymentService {
    
    /**
     * 创建支付订单
     * @param coursePayDTO 课程支付信息
     * @return 支付信息
     */
    PaymentDTO createPayment(CoursePayDTO coursePayDTO);
    
    /**
     * 处理支付宝回调
     * @param params 回调参数
     * @return 处理结果
     */
    boolean handleAlipayCallback(Map<String, String> params);
    
    /**
     * 查询支付状态
     * @param orderNo 订单号
     * @return 支付记录
     */
    PaymentRecord queryPaymentStatus(String orderNo);
} 