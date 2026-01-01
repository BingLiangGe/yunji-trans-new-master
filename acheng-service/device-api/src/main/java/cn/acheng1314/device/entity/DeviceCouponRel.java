package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备优惠劵关联表
 */
@Data
@TableName("t_device_coupon_rel")
public class DeviceCouponRel extends Model<DeviceCouponRel> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一标识符
     */
    @TableField(value = "device_tag")
    private String deviceTag;

    /**
     * 优惠劵id
     */
    @TableField(value = "coupon_id")
    private Long couponId;

    /**
     * 使用标识（false:未使用，true：已使用）
     */
    @TableField(value = "is_used")
    private Boolean isUsed;

    /**
     * 优惠劵类型
     *
     * @see cn.acheng1314.operator.constant.DeviceResourcesEnum
     *     VOICE("VOICE", "语音包"),
     *     LOCAL("LOCAL", "归属地网盘"),
     *     INTER("INTER", "国际网盘"),
     *     VIP("VIP","开通会员");
     */
    @TableField(value = "coupon_type")
    private String couponType;

    /**
     * 使用时间
     */
    @TableField(value = "used_time")
    private LocalDateTime usedTime;

    /**
     * 开始时间
     */
    @TableField(value = "begin_time")
    private LocalDateTime beginTime;

    /**
     * 结束时间
     */
    @TableField(value = "end_time")
    private LocalDateTime endTime;

    /**
     * 是否过期（true：是，false：否）
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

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
