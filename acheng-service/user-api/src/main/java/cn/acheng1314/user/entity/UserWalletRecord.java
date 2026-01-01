package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_user_wallet_record")
public class UserWalletRecord extends Model<UserWalletRecord> {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("user_id")
    private String userId;

    @TableField("order_no")
    private String orderNo;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("region_id")
    private Integer regionId;

    @TableField("order_id")
    private Long orderId;

    /**
     * @see cn.acheng1314.operator.constant.DeviceResourcesEnum
     */
    @TableField("business_type")
    private String businessType;


    @TableField("balance")
    private BigDecimal balance;

    @TableField("pay_coin")
    private BigDecimal payCoin;

    /**
     * @see cn.acheng1314.device.constant.PayStatusEnum
     */
    @TableField("status")
    private String status;

    /**
     * 操作类型（+：增加，-：减少）
     */
    @TableField("operation")
    private String operation;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
