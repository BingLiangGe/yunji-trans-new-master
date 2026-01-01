package cn.acheng1314.pay.enums;

import lombok.Getter;

import java.util.stream.Stream;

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