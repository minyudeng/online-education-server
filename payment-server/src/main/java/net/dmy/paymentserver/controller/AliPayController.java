package net.dmy.paymentserver.controller;

import jakarta.annotation.Resource;
import net.dmy.paymentserver.config.AliPayConfig;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dmy
 */
@RestController
@RequestMapping("/pay")
@Transactional(rollbackFor = Exception.class)
public class AliPayController {

    @Resource
    private AliPayConfig aliPayConfig;

}
