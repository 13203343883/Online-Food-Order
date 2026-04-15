package com.foodorder.controller;

import com.foodorder.service.PayService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/pay/alipay")
public class PayController {
    @Autowired
    private PayService alipayService;

    // 1. 创建支付
    @PostMapping("/create")
    public String create(@RequestParam String orderNo,
                         @RequestParam String amount,
                         @RequestParam String subject) throws Exception {
        return alipayService.createOrder(orderNo, amount, subject);
    }

    // 2. 异步回调（支付宝调用）
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) throws Exception {
        Map<String, String> params = convertParams(request);
        boolean verified = alipayService.verifyNotify(params);
        if (verified && "TRADE_SUCCESS".equals(params.get("trade_status"))) {
            // 更新订单状态
            System.out.println("订单支付成功：" + params.get("out_trade_no"));
            return "success";
        }
        return "failure";
    }

    // 3. 同步返回（用户看到）
    @GetMapping("/return")
    @ResponseBody
    public String returnUrl() {
        return "支付已完成，请等待系统确认";
    }

    // 参数转换方法
    private Map<String, String> convertParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        for (String name : request.getParameterMap().keySet()) {
            params.put(name, request.getParameter(name));
        }
        return params;
    }
}