package com.foodorder.service;

import com.alibaba.fastjson2.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.foodorder.configuration.AlipayConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PayService {

    @Autowired
    private AlipayConfig config;
    public String createOrder(String outTradeNo, String totalAmount, String subject) throws AlipayApiException {
        // 1. 初始化支付宝客户端
        AlipayClient alipayClient = new DefaultAlipayClient(
                config.getGatewayUrl(),
                config.getAppId(),
                config.getPrivateKey(),
                "JSON", // 固定值
                config.getCharset(),
                config.getAlipayPublicKey(),
                config.getSignType()
        );

        // 2. 创建API请求对象
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();

        // 3. 设置异步通知和同步返回地址（从config读取）
        request.setNotifyUrl(config.getNotifyUrl());
        request.setReturnUrl(config.getReturnUrl());

        // 4. 构造最重要的业务参数
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", outTradeNo);   // 商户订单号（你系统内唯一）
        bizContent.put("total_amount", totalAmount);  // 金额（单位：元，支持两位小数）
        bizContent.put("subject", subject);           // 订单标题（显示给用户）
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY"); // 电脑网站支付，固定值
        bizContent.put("timeout_express", "30m");     // 订单超时时间（可选）

        // 5. 将业务参数设置到请求中
        request.setBizContent(bizContent.toJSONString());

        // 6. 调用SDK，生成支付表单
        String formHtml = alipayClient.pageExecute(request).getBody();

        return formHtml; // 返回给前端自动提交的表单HTML
    }
    public boolean verifyNotify(Map<String, String> params) throws AlipayApiException {
        return AlipaySignature.rsaCheckV1(params,
                config.getAlipayPublicKey(),
                config.getCharset(),
                config.getSignType());
    }


}
