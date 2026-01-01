package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_trans_vip_price")
public class TransVipPrice extends Model<TransVipPrice> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("vip_id")
    private Integer vipId;

    @TableField("region_id")
    private Integer regionId;

    //设备类型集合 ","分割
    @TableField("device_type_ids")
    private String deviceTypeIds;

    //时长（月）
    @TableField("time")
    private Integer time;

    //原价
    @TableField("actual_amt")
    private BigDecimal actualAmt;

    //优惠金额
    @TableField("discount_amt")
    private BigDecimal discountAmt;

    //支付金额
    @TableField("pay_amt")
    private BigDecimal payAmt;

    //是否为默认
    @TableField("default_status")
    private int defaultStatus;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
