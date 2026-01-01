package cn.acheng1314.pay.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 支付订单模型
 */
@Data
public class PayOrderModel implements Serializable {

    /**
     * 订单号 必填
     */
    private String outTradeNo;

    /**
     * 交易金额，单位：分 必填
     */
    private BigDecimal tradeAmt;

    /**
     * 商品详情 必填
     */
    private String body;

    /**
     * IP地址 微信支付：必填
     */
    private String ip;

    /**
     * 扩展信息 以json保存
     * 微信支付可选填，支付宝app支付选填
     */
    private String ext;

    /**
     * 最晚付款时间 5m:5分钟
     * 支付宝支付选填
     */
    private String timeoutExpress;

}
