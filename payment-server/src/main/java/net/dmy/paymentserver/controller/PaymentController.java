package net.dmy.paymentserver.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.Result;
import net.dmy.paymentserver.config.AlipayConfig;
import net.dmy.paymentserver.dto.CoursePayDTO;
import net.dmy.paymentserver.dto.PaymentDTO;
import net.dmy.paymentserver.entity.PaymentRecord;
import net.dmy.paymentserver.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author dmy
 */
@Slf4j
@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final AlipayConfig alipayConfig;

    /**
     * 创建支付
     */
    @PostMapping("/create")
    public Result<PaymentDTO> createPayment(@RequestBody CoursePayDTO coursePayDTO) {
        PaymentDTO paymentDTO = paymentService.createPayment(coursePayDTO);
        return Result.success(paymentDTO);
    }

    /**
     * 支付宝支付回调
     */
    @PostMapping("/alipay/notify")
    public String alipayNotify(HttpServletRequest request) throws UnsupportedEncodingException, AlipayApiException {
        Map<String, String> params = convertRequestParams(request);
        
        // 验证签名
        boolean signVerified = AlipaySignature.rsaCheckV1(
                params, 
                alipayConfig.getAlipayPublicKey(), 
                "UTF-8", 
                "RSA2");
        
        if (signVerified) {
            // 验签成功，处理业务逻辑
            boolean result = paymentService.handleAlipayCallback(params);
            return result ? "success" : "fail";
        } else {
            // 验签失败
            log.error("支付宝回调验签失败");
            return "fail";
        }
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status/{orderNo}")
    public Result<Map<String, Object>> getPaymentStatus(@PathVariable String orderNo) {
        PaymentRecord paymentRecord = paymentService.queryPaymentStatus(orderNo);
        Map<String, Object> result = new HashMap<>();
        if (paymentRecord != null) {
            result.put("status", paymentRecord.getStatus());
            result.put("courseId", paymentRecord.getCourseId());
            result.put("orderNo", paymentRecord.getOrderNo());
            log.info("返回支付状态：orderNo={}, status={}, courseId={}", 
                    orderNo, paymentRecord.getStatus(), paymentRecord.getCourseId());
        } else {
            log.warn("未找到订单: {}", orderNo);
            result.put("status", -1); // 未找到订单
        }
        return Result.success(result);
    }
    
    /**
     * 将request中的参数转换为Map
     */
    private Map<String, String> convertRequestParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            String[] values = requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            params.put(name, valueStr);
        }
        return params;
    }
} 