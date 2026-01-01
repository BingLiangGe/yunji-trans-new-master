package cn.acheng1314.pay.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 支付渠道
 */
@Getter
@AllArgsConstructor
public enum PayChannelEnum {

    ALIPAY("ALIPAY", "支付宝"),
    WEIXIN("WECHAT", "微信"),
    PAYPAL("PAYPAL", "payapl海外支付");
    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    public static PayChannelEnum getEnumByCode(String code) {
        PayChannelEnum payChannelEnum = Arrays.stream(PayChannelEnum.values())
                .filter(channelEnum -> channelEnum.getCode().equals(code))
                .findFirst().orElse(null);
        return payChannelEnum;
    }
}
