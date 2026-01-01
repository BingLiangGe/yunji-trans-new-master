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
 * 语音包购买记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_voice_buy_info")
public class VoiceBuyInfo extends Model<VoiceBuyInfo> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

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
     * 语音包套餐id
     */
    @TableField(value = "voice_meal_id")
    private Long voiceMealId;

    /**
     * 活动ids
     */
    @TableField(value = "activity_ids")
    private String activityIds;

    /**
     * 实际金额
     */
    @TableField(value = "actual_price")
    private BigDecimal actualPrice;

    /**
     * 支付渠道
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
