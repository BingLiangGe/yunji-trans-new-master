package cn.acheng1314.operator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_pay_coin_meal")
public class PayCoinMeal extends Model<PayCoinMeal> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("coin_num")
    private BigDecimal coinNum;

    //原价
    @TableField("original_price")
    private BigDecimal originalPrice;

    //实付金额
    @TableField("actual_price")
    private BigDecimal actualPrice;

    @TableField("discount_type")
    private String discountType;

    //优惠金额
    @TableField("discount_detail")
    private BigDecimal discountDetail;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("times")
    private Integer times;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
