package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 网盘购买记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_skydrive_buy_info")
public class SkydriveBuyInfo extends Model<SkydriveBuyInfo> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @TableField(value = "type")
    private String type;

    /**
     * 设备唯一标识
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 渠道（区域id）
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 网盘套餐id
     */
    @TableField(value = "skydrive_meal_id")
    private Long skydriveMealId;

    /**
     * 活动id
     */
    @TableField(value = "activity_ids")
    private String activityIds;

    /**
     * 实际支付金额
     */
    @TableField(value = "actual_price")
    private BigDecimal actualPrice;

    /**
     * 支付渠道
     *
     * @see cn.acheng1314.pay.constant.PayChannelEnum
     */
    @TableField(value = "pay_channel")
    private String payChannel;

    /**
     * 支付订单id
     */
    @TableField(value = "pay_order_id")
    private Long payOrderId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;


}
