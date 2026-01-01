package cn.acheng1314.pay.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.stream.Stream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/17 21:11
 */
@Getter
@Builder
public class AliPayCallBackParams {

    /**
     * 支付宝订单号
     */
    private final String tradeNo;

    /**
     * 商户订单号
     */
    private final String outTradeNo;

    /**
     * 支付人支付宝id
     */
    private final String buyerId;

    /**
     * 支付金额
     */
    private final BigDecimal amount;

    /**
     * 状态
     */
    private final AliPayStatusEnum status;

    /**
     * 额外信息
     */
    private final String ext;


    @Getter
    public enum AliPayStatusEnum {
        /**
         * 订单完成
         */
        TRADE_FINISHED,
        /**
         * 订单成功
         */
        TRADE_SUCCESS,
        /**
         * 交易创建
         */
        WAIT_BUYER_PAY,
        /**
         * 交易关闭
         */
        TRADE_CLOSED;

        /**
         * 获取支付状态
         *
         * @return
         */
        public static AliPayStatusEnum getStatus(String status) {
            return Stream.of(AliPayStatusEnum.values()).filter(item -> item.name().equals(status)).findFirst().orElse(null);
        }
    }

}
