package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_trans_vip_config_details")
public class TransVipConfigDetails extends Model<TransVipConfigDetails> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("vip_config_id")
    private Integer vipConfigId;

    @TableField("service_code")
    private String serviceCode;

    //类型 VIP:会员 NORMAL:普通用户 TEMPORARY:临时
    @TableField("type")
    private String type;

    @TableField("times")
    private Integer times;

    @TableField("price")
    private BigDecimal price;

    //使用类型:VIP:会员 ALL:所有
    @TableField("use_type")
    private String useType;

    @TableField("default_status")
    private int defaultStatus;

    @TableField("infinite_status")
    private int infiniteStatus;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
