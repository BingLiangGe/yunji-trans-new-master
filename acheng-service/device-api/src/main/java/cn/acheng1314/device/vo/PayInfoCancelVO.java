package cn.acheng1314.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayInfoCancelVO {

    private String orderNo;     //订单号
    private String deviceTag;   //设备唯一标识
    private String deviceTypeId;  //设备类型id
    private String deviceTypeName;  //设备类型
    private Integer regionId;     //渠道Id
    private String regionName;     //渠道
    private BigDecimal originalAmt;//原价（元）
    private BigDecimal payAmt;//实际支付金额（元）
    private String payChannel;  //支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY)
    private Integer payStatus;  //支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)
    private LocalDateTime payTime;  //支付时间
    private BigDecimal wallet;      //账户余额
    private String createTime;   //

}
