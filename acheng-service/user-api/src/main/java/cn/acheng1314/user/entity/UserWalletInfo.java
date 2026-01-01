package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包记录
 */
@Data
@TableName("t_user_wallet_info")
public class UserWalletInfo extends Model<UserWalletInfo> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private String userId;

    @TableField("balance")
    private BigDecimal balance;

    @TableField("freeze_balance")
    private BigDecimal freezeBalance;

    @TableField("status")
    private Integer status;

    @TableField("history_pay")
    private BigDecimal historyPay;

    @TableField("target")
    private Long target;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
