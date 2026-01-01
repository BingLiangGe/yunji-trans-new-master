package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_trans_vip_pay_record")
public class TransVipPayRecord {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("user_id")
    private String userId;

    @TableField("pay_order_id")
    private Long payOrderId;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_id")
    private Integer deviceTypeId;

    @TableField("vip_id")
    private Integer vipId;

    //支付金额
    @TableField("pay_amt")
    private BigDecimal payAmt;

    //原价
    @TableField("original_amt")
    private BigDecimal originalAmt;

    //优惠金额
    @TableField("discount_amt")
    private BigDecimal discountAmt;

    //支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY
    @TableField("pay_type")
    private String payType;

    //支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)
    @TableField("status")
    private int status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
