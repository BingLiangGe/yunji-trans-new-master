package cn.acheng1314.trans.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransVipPayRecordAddDTO {

    private Long payOrderId;

    private String userId;

    private String deviceTag;

    private Integer regionId;

    private Integer deviceTypeId;

    private Integer vipId;

    private BigDecimal payAmt;

    //原价
    private BigDecimal originalAmt;

    //优惠金额
    private BigDecimal discountAmt;

    //支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY
    private String payType;

    //支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)
    private int status;

    private String activityIds;

}
