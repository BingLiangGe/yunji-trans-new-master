package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: 支付记录表
 * @Author: X-TAN
 * @Date: 2020/6/18 15:05
 */
@Data
@TableName("t_pay_info")
public class PayInfo extends Model<PayInfo> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备编号
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * 订单号
     */
    @TableField(value = "order_no")
    private String orderNo;

    /**
     * 交易订单号
     */
    @TableField(value = "pay_order_no")
    private String payOrderNo;

    /**
     * 支付类型（VOICE:语音包，LOCAL:归属地网盘,INTER:国际网盘）
     */
    @TableField(value = "pay_type")
    private String payType;

    /**
     * 套餐id
     */
    @TableField(value = "meal_id")
    private Integer mealId;

    @TableField(value = "meal_detail")
    private String mealDetail;

    /**
     * 原价（元）
     */
    @TableField(value = "original_amt")
    private BigDecimal originalAmt;

    /**
     * 实际支付金额（元）
     */
    @TableField(value = "pay_amt")
    private BigDecimal payAmt;

    /**
     * 支付渠道(支付宝：ALIPAY，微信：WX，银联：UNIONPAY)
     */
    @TableField(value = "pay_channel")
    private String payChannel;

    /**
     * 支付状态(0：待支付，1：支付中，2：支付成功，3：支付失败)
     *
     * @see cn.acheng1314.device.constant.PayStatusEnum
     */
    @TableField(value = "pay_status")
    private Integer payStatus;

    /**
     * 支付时间
     */
    @TableField(value = "pay_time")
    private LocalDateTime payTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
