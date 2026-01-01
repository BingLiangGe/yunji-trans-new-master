package cn.acheng1314.operator.entity;

import cn.acheng1314.operator.constant.DiscountTypeEnum;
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
 * 网盘套餐表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_device_skydrive_meal")
public class SkydriveMeal extends Model<SkydriveMeal> {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 渠道（区域id）
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @TableField(value = "type")
    private String type;

    /**
     * 网盘容量(G)
     */
    @TableField(value = "size")
    private Integer size;

    /**
     * 原价
     */
    @TableField(value = "original_price")
    private BigDecimal originalPrice;

    /**
     * 实际金额
     */
    @TableField(value = "actual_price")
    private BigDecimal actualPrice;

    /**
     * 折扣类型（DISCOUNT:折扣,REDUCE:直减）
     *
     * @see DiscountTypeEnum
     */
    @TableField(value = "discount_type")
    private String discountType;

    /**
     * 优惠详情（折扣：折，直减：元）
     */
    @TableField(value = "discount_detail")
    private BigDecimal discountDetail;

    /**
     * 状态（true：可用，false：禁用）
     */
    @TableField(value = "status")
    private Boolean status;

    /**
     * 过期时长(月)
     */
    @TableField(value = "time_length")
    private Integer timeLength;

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
