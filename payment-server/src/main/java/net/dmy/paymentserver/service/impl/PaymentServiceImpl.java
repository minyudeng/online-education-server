package net.dmy.paymentserver.service.impl;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.payment.page.models.AlipayTradePagePayResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import net.dmy.paymentserver.client.CourseClient;
import net.dmy.paymentserver.config.AlipayConfig;
import net.dmy.paymentserver.dto.CoursePayDTO;
import net.dmy.paymentserver.dto.PaymentDTO;
import net.dmy.paymentserver.entity.PaymentRecord;
import net.dmy.paymentserver.mapper.PaymentRecordMapper;
import net.dmy.paymentserver.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentService {

    private final AlipayConfig alipayConfig;
    private final CourseClient courseClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PaymentDTO createPayment(CoursePayDTO coursePayDTO) {
        // 先检查是否存在未支付的订单
        PaymentRecord existingRecord = getOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getUserId, coursePayDTO.getUserId())
                .eq(PaymentRecord::getCourseId, coursePayDTO.getCourseId())
                .eq(PaymentRecord::getStatus, 0) // 未支付状态
                .orderByDesc(PaymentRecord::getCreateTime)
                .last("LIMIT 1"));
        
        // 如果存在未支付订单，直接返回该订单
        if (existingRecord != null) {
            log.info("用户 {} 已有未支付的课程 {} 订单，重用订单号: {}", 
                    coursePayDTO.getUserId(), coursePayDTO.getCourseId(), existingRecord.getOrderNo());
            
            // 根据支付方式生成支付链接
            if ("ALIPAY".equals(coursePayDTO.getPaymentMethod())) {
                return createAlipayOrder(existingRecord, coursePayDTO.getCourseTitle());
            } else {
                throw new RuntimeException("不支持的支付方式: " + coursePayDTO.getPaymentMethod());
            }
        }
        
        // 不存在未支付订单，创建新订单
        // 生成订单号
        String orderNo = generateOrderNo();
        
        // 创建支付记录
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setUserId(coursePayDTO.getUserId());
        paymentRecord.setCourseId(coursePayDTO.getCourseId());
        paymentRecord.setOrderNo(orderNo);
        paymentRecord.setAmount(coursePayDTO.getAmount());
        paymentRecord.setPaymentMethod(coursePayDTO.getPaymentMethod());
        paymentRecord.setStatus(0); // 待支付
        paymentRecord.setCreateTime(LocalDateTime.now());
        
        // 保存支付记录
        save(paymentRecord);
        
        // 根据支付方式生成支付链接
        if ("ALIPAY".equals(coursePayDTO.getPaymentMethod())) {
            return createAlipayOrder(paymentRecord, coursePayDTO.getCourseTitle());
        } else {
            throw new RuntimeException("不支持的支付方式: " + coursePayDTO.getPaymentMethod());
        }
    }

    private PaymentDTO createAlipayOrder(PaymentRecord paymentRecord, String courseTitle) {
        try {
            AlipayTradePagePayResponse response = Factory.Payment.Page()
                    .pay(courseTitle, paymentRecord.getOrderNo(), paymentRecord.getAmount().toString(), alipayConfig.getReturnUrl());
            
            log.info("支付宝支付链接生成: {}", response.body);
            return PaymentDTO.builder()
                    .orderNo(paymentRecord.getOrderNo())
                    .payUrl(response.body)
                    .build();
        } catch (Exception e) {
            log.error("支付宝支付链接生成失败", e);
            throw new RuntimeException("支付链接生成失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlipayCallback(Map<String, String> params) {
        String orderNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String tradeStatus = params.get("trade_status");
        
        log.info("收到支付宝回调: orderNo={}, tradeNo={}, tradeStatus={}", orderNo, tradeNo, tradeStatus);
        
        // 查询订单
        PaymentRecord paymentRecord = getOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderNo, orderNo));
        
        if (paymentRecord == null) {
            log.error("未找到对应的支付记录: {}", orderNo);
            return false;
        }
        
        // 更新支付记录
        paymentRecord.setTradeNo(tradeNo);
        paymentRecord.setCallbackContent(params.toString());
        
        // 根据支付状态更新
        if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
            paymentRecord.setStatus(1); // 支付成功
            paymentRecord.setPayTime(LocalDateTime.now());
            paymentRecord.setCompleteTime(LocalDateTime.now());
            
            // 调用课程服务，更新选课记录状态
            try {
                Result<Boolean> enrollResult = courseClient.enrollCourse(
                        paymentRecord.getCourseId(),
                        paymentRecord.getUserId(),
                        paymentRecord.getId()
                );
                
                if (enrollResult != null && enrollResult.getData()) {
                    log.info("用户 {} 成功选修课程 {}", paymentRecord.getUserId(), paymentRecord.getCourseId());
                } else {
                    log.error("用户 {} 选修课程 {} 失败", paymentRecord.getUserId(), paymentRecord.getCourseId());
                }
            } catch (Exception e) {
                log.error("调用选课服务失败", e);
                // 不影响支付状态更新，记录异常信息
                paymentRecord.setCallbackContent(paymentRecord.getCallbackContent() + 
                        "\n选课异常: " + e.getMessage());
            }
        } else {
            paymentRecord.setStatus(2); // 支付失败
        }
        
        return updateById(paymentRecord);
    }

    @Override
    public PaymentRecord queryPaymentStatus(String orderNo) {
        return getOne(new LambdaQueryWrapper<PaymentRecord>()
                .eq(PaymentRecord::getOrderNo, orderNo));
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8);
    }
} 